/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端认证服务实现（08 §2.1）。
 */
package com.itxinfei.onsite.modules.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.auth.dto.LoginReq;
import com.itxinfei.onsite.modules.auth.dto.LoginResp;
import com.itxinfei.onsite.modules.auth.dto.MobileLoginReq;
import com.itxinfei.onsite.modules.auth.dto.RealNameReq;
import com.itxinfei.onsite.modules.auth.dto.RealNameResp;
import com.itxinfei.onsite.modules.auth.dto.SmsSendReq;
import com.itxinfei.onsite.modules.auth.dto.WechatBindReq;
import com.itxinfei.onsite.modules.auth.error.UserAuthErrorCode;
import com.itxinfei.onsite.modules.auth.service.UserAuthService;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

/**
 * C 端认证服务实现（08 §2.1）。
 *
 * <p>M1 全 Mock 口径（05 §7 终裁、11 Week2）：微信登录 code 直接派生 openid 不调真实 API；
 * 短信验证码存 Redis、日志模拟不接真实通道。
 *
 * <p>用户数据经 {@link UserApi} 跨模块操作（Spring Modulith，User 实体归 itxinfei-onsite-user，13 §16.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
public class UserAuthServiceImpl implements UserAuthService {

    /** 短信验证码存储 key（10 §5：统一 itxinfei-onsite: 前缀）。 */
    private static final String SMS_CODE_KEY = "itxinfei-onsite:sms:code:";
    /** 短信重发冷却锁 key。 */
    private static final String SMS_LOCK_KEY = "itxinfei-onsite:sms:send:lock:";
    /** 短信验证码失败计数 key。 */
    private static final String SMS_FAIL_KEY = "itxinfei-onsite:sms:fail:";
    /** 验证码有效期 5 分钟。 */
    private static final long SMS_CODE_TTL = 5 * 60L;
    /** 重发冷却 60s（20003）。 */
    private static final long SMS_LOCK_TTL = 60L;
    /** 验证码最大失败次数。 */
    private static final int SMS_MAX_FAIL = 5;

    private final UserApi userApi;
    private final RedissonClient redissonClient;

    public UserAuthServiceImpl(UserApi userApi, RedissonClient redissonClient) {
        this.userApi = userApi;
        this.redissonClient = redissonClient;
    }

    @Override
    @Transactional
    public LoginResp miniLogin(LoginReq req) {
        // M1 Mock：code 直接派生 openid，不调真实微信 API（05 §7 终裁、11 Week2）
        String openid = "mock_" + req.code();
        UserDTO user = findByOpenid(openid);
        boolean isNew = false;
        if (user == null) {
            long id = IdWorker.getId();
            // 微信登录用户未绑手机号，mobile 用 "t"+雪花 ID 临时占位（uk_mobile 唯一 + NOT NULL），后续绑定更新
            user = buildUser(id, "t" + id, openid, req.nickname(), req.avatar());
            userApi.insert(user);
            isNew = true;
        } else {
            touchLogin(user);
            userApi.updateById(user);
        }
        StpUtil.login(user.getId());
        return new LoginResp(StpUtil.getTokenValue(), StpUtil.getTokenTimeout(), isNew, String.valueOf(user.getId()));
    }

    @Override
    public void smsSend(SmsSendReq req) {
        String mobile = req.mobile();
        RBucket<String> lock = redissonClient.getBucket(SMS_LOCK_KEY + mobile);
        // 原子占锁：60s 内重复发送抛 20003
        if (!lock.setIfAbsent("1", Duration.ofSeconds(SMS_LOCK_TTL))) {
            throw new BusinessException(UserAuthErrorCode.SMS_SEND_TOO_FREQUENT);
        }
        String code = randomCode();
        redissonClient.getBucket(SMS_CODE_KEY + mobile).set(code, Duration.ofSeconds(SMS_CODE_TTL));
        // M1 Mock：不接真实短信通道，日志模拟（11 Week2）；mobile 脱敏（13 安全 / 19 数据分级）。
        // 验证码属账号敏感凭据，日志一律不打印（13 安全负面清单 / 19 数据分级）。
        log.info("[M1 Mock] 短信验证码下发 mobile={}（code 已写入 Redis，日志不打印）", maskMobile(mobile));
    }

    @Override
    @Transactional
    public LoginResp mobileLogin(MobileLoginReq req) {
        String mobile = req.mobile();
        RBucket<String> codeBucket = redissonClient.getBucket(SMS_CODE_KEY + mobile);
        String cacheCode = codeBucket.get();
        if (cacheCode == null) {
            throw new BusinessException(UserAuthErrorCode.SMS_CODE_ERROR, "验证码已失效，请重新发送");
        }
        if (!cacheCode.equals(req.code())) {
            int fail = incrFail(mobile);
            if (fail >= SMS_MAX_FAIL) {
                codeBucket.delete();
            }
            throw new BusinessException(UserAuthErrorCode.SMS_CODE_ERROR,
                    "验证码错误，剩余 " + (SMS_MAX_FAIL - fail) + " 次");
        }
        // 校验通过：一次性删除验证码与失败计数
        codeBucket.delete();
        redissonClient.getAtomicLong(SMS_FAIL_KEY + mobile).delete();

        UserDTO user = findByMobile(mobile);
        boolean isNew = false;
        if (user == null) {
            long id = IdWorker.getId();
            user = buildUser(id, mobile, null, null, null);
            userApi.insert(user);
            isNew = true;
        } else {
            touchLogin(user);
            userApi.updateById(user);
        }
        StpUtil.login(user.getId());
        return new LoginResp(StpUtil.getTokenValue(), StpUtil.getTokenTimeout(), isNew, String.valueOf(user.getId()));
    }

    @Override
    @Transactional
    public void wechatBind(WechatBindReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        // M1 Mock：code 派生 openid，不调真实微信 API
        String openid = "mock_" + req.code();
        UserDTO user = userApi.getById(userId);
        if (user == null) {
            throw new BusinessException(UserAuthErrorCode.TOKEN_INVALID);
        }
        user.setWechatOpenid(openid);
        userApi.updateById(user);
    }

    @Override
    @Transactional
    public RealNameResp realName(RealNameReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        UserDTO user = userApi.getById(userId);
        if (user == null) {
            throw new BusinessException(UserAuthErrorCode.TOKEN_INVALID);
        }
        // M1 Mock：二要素校验不调真实公安，直接通过落库（11 Week2；M2 前接入通道）
        // 注：id_card_no 一期 Mock 明文，M2 按 26 加密规范改造
        user.setRealName(req.realName());
        user.setIdCardNo(req.idCardNo());
        userApi.updateById(user);
        return new RealNameResp(true, 2); // 2=二要素通过（08 §2.1）
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    private UserDTO findByOpenid(String openid) {
        return userApi.getByOpenid(openid);
    }

    private UserDTO findByMobile(String mobile) {
        return userApi.getByMobile(mobile);
    }

    private int incrFail(String mobile) {
        // 原子自增：RBucket get-then-set 在并发失败下会丢计数（M1 审查修复）
        RAtomicLong atomic = redissonClient.getAtomicLong(SMS_FAIL_KEY + mobile);
        long next = atomic.incrementAndGet();
        atomic.expire(Duration.ofSeconds(SMS_CODE_TTL));
        return (int) next;
    }

    private UserDTO buildUser(long id, String mobile, String openid, String nickname, String avatar) {
        UserDTO user = new UserDTO();
        user.setId(id);
        user.setMobile(mobile);
        user.setWechatOpenid(openid);
        user.setNickname(nickname != null && !nickname.isEmpty() ? nickname : "用户" + id);
        user.setAvatar(avatar);
        user.setGender(0);
        user.setStatus(1);
        user.setFaceVerify(0);
        user.setFirstLoginAt(LocalDateTime.now());
        user.setLastLoginAt(LocalDateTime.now());
        return user;
    }

    private void touchLogin(UserDTO user) {
        LocalDateTime now = LocalDateTime.now();
        user.setLastLoginAt(now);
        if (user.getFirstLoginAt() == null) {
            user.setFirstLoginAt(now);
        }
    }

    private String randomCode() {
        return String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    }

    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 7) {
            return "***";
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }
}
