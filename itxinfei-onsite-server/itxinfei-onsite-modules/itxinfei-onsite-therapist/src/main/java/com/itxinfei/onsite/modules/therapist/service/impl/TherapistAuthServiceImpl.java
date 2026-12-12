/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端认证服务实现（08 §3.1）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.therapist.dto.TherapistFaceVerifyReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistFaceVerifyResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistLoginReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistLoginResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistMiniLoginReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistSmsSendReq;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.service.TherapistAuthService;
import com.itxinfei.onsite.starter.satoken.StpTherapistUtil;

import lombok.extern.slf4j.Slf4j;

/**
 * 技师端认证服务实现（08 §3.1）。
 *
 * <p>登录态 = {@link StpTherapistUtil}(type=therapist)，loginId = therapist.id；
 * 与 C 端 {@code StpUtil}、商户端 {@code StpMerchantUtil} 互不干扰。
 *
 * <p>账号载体 = therapist 表；按 {@code mobile} 查询（07 §2 该列无唯一约束，M1 取首条），
 * 无记录则创建 {@code status=0} 待审核草稿（city_id/gender/name 占位），入驻信息经 §3.2 补全。
 *
 * <p>Redis key 与 C 端隔离（10 §5）：{@code itxinfei-onsite:sms:code:therapist:*} 等，避免同号用户/技师互踩。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
public class TherapistAuthServiceImpl implements TherapistAuthService {

    /** 短信验证码存储 key（与 C 端 itxinfei-onsite:sms:code: 隔离）。 */
    private static final String SMS_CODE_KEY = "itxinfei-onsite:sms:code:therapist:";
    /** 短信重发冷却锁 key。 */
    private static final String SMS_LOCK_KEY = "itxinfei-onsite:sms:send:lock:t:";
    /** 短信验证码失败计数 key。 */
    private static final String SMS_FAIL_KEY = "itxinfei-onsite:sms:fail:t:";
    /** 验证码有效期 5 分钟。 */
    private static final long SMS_CODE_TTL = 5 * 60L;
    /** 重发冷却 60s（20003）。 */
    private static final long SMS_LOCK_TTL = 60L;
    /** 验证码最大失败次数。 */
    private static final int SMS_MAX_FAIL = 5;

    private final TherapistMapper therapistMapper;
    private final RedissonClient redissonClient;

    public TherapistAuthServiceImpl(TherapistMapper therapistMapper, RedissonClient redissonClient) {
        this.therapistMapper = therapistMapper;
        this.redissonClient = redissonClient;
    }

    @Override
    public void smsSend(TherapistSmsSendReq req) {
        String mobile = req.mobile();
        RBucket<String> lock = redissonClient.getBucket(SMS_LOCK_KEY + mobile);
        if (!lock.setIfAbsent("1", Duration.ofSeconds(SMS_LOCK_TTL))) {
            throw new BusinessException(TherapistErrorCode.SMS_SEND_TOO_FREQUENT);
        }
        String code = randomCode();
        redissonClient.getBucket(SMS_CODE_KEY + mobile).set(code, Duration.ofSeconds(SMS_CODE_TTL));
        // M1 Mock：不接真实短信通道；mobile 脱敏、验证码不打印（13 安全 / 19 数据分级）。
        log.info("[M1 Mock] 技师端短信验证码下发 mobile={}（code 已写入 Redis，日志不打印）", maskMobile(mobile));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TherapistLoginResp login(TherapistLoginReq req) {
        String mobile = req.mobile();
        verifyCode(mobile, req.code());
        return loginByMobile(mobile, null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TherapistLoginResp miniLogin(TherapistMiniLoginReq req) {
        // M1 Mock：code 直接派生 openid，不调真实微信 API；openid 不落库，按派生 mobile 承载账号
        String openid = "mock_" + req.code();
        String mobile = "wx_" + openid;
        return loginByMobile(mobile, req.nickname(), req.avatar());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TherapistFaceVerifyResp faceVerify(TherapistFaceVerifyReq req) {
        // 双保险：注解 + 会话显式校验（auth 前缀被全局拦截器排除）
        StpTherapistUtil.checkLogin();
        Long therapistId = StpTherapistUtil.getLoginIdAsLong();
        Therapist therapist = therapistMapper.selectById(therapistId);
        if (therapist == null) {
            throw new BusinessException(TherapistErrorCode.NOT_FOUND);
        }
        // M1 Mock：二要素不调真实公安/人脸通道，直接通过落库（11 Week2；M2 前接入通道）
        // 注：id_card_no 一期 Mock 明文，M2 按 26 加密规范改造
        therapist.setName(req.realName());
        therapist.setIdCardNo(req.idCardNo());
        therapist.setAuthFace(1);
        therapistMapper.updateById(therapist);
        return new TherapistFaceVerifyResp(true, 2);
    }

    /**
     * 按手机号登录/建号（login 与 mini-login 共用）。
     *
     * <p>isNew=true 表示本次新建待审核草稿；登录后写入 therapist 会话。
     */
    private TherapistLoginResp loginByMobile(String mobile, String nickname, String avatar) {
        List<Therapist> list = therapistMapper.selectList(new LambdaQueryWrapper<Therapist>()
                .eq(Therapist::getMobile, mobile)
                .orderByAsc(Therapist::getId)
                .last("LIMIT 1"));
        Therapist therapist;
        boolean isNew = false;
        if (list.isEmpty()) {
            therapist = buildDraft(mobile, nickname, avatar);
            therapistMapper.insert(therapist);
            isNew = true;
        } else {
            therapist = list.get(0);
        }
        StpTherapistUtil.login(therapist.getId());
        return new TherapistLoginResp(
                StpTherapistUtil.getTokenValue(),
                StpTherapistUtil.getTokenTimeout(),
                isNew,
                String.valueOf(therapist.getId()));
    }

    /**
     * 校验短信验证码（一次性，错误计数上限 5 次后清除）。
     */
    private void verifyCode(String mobile, String code) {
        RBucket<String> codeBucket = redissonClient.getBucket(SMS_CODE_KEY + mobile);
        String cacheCode = codeBucket.get();
        if (cacheCode == null) {
            throw new BusinessException(TherapistErrorCode.SMS_CODE_ERROR, "验证码已失效，请重新发送");
        }
        if (!cacheCode.equals(code)) {
            int fail = incrFail(mobile);
            if (fail >= SMS_MAX_FAIL) {
                codeBucket.delete();
            }
            throw new BusinessException(TherapistErrorCode.SMS_CODE_ERROR,
                    "验证码错误，剩余 " + (SMS_MAX_FAIL - fail) + " 次");
        }
        codeBucket.delete();
        redissonClient.getAtomicLong(SMS_FAIL_KEY + mobile).delete();
    }

    /**
     * 创建待审核草稿（07 §2 therapist 表 NOT NULL 列占位：city_id=0 / gender=0 / name 占位）。
     */
    private Therapist buildDraft(String mobile, String nickname, String avatar) {
        long id = IdWorker.getId();
        Therapist therapist = new Therapist();
        therapist.setId(id);
        therapist.setMobile(mobile);
        therapist.setName(nickname != null && !nickname.isBlank() ? nickname : "技师" + String.valueOf(id).substring(Math.max(0, String.valueOf(id).length() - 4)));
        therapist.setAvatar(avatar);
        therapist.setGender(0);
        therapist.setStatus(0);
        therapist.setOnlineStatus(0);
        therapist.setCityId(0);
        return therapist;
    }

    private int incrFail(String mobile) {
        // 原子自增：RBucket get-then-set 在并发失败下会丢计数（M1 审查修复）
        RAtomicLong atomic = redissonClient.getAtomicLong(SMS_FAIL_KEY + mobile);
        long next = atomic.incrementAndGet();
        atomic.expire(Duration.ofSeconds(SMS_CODE_TTL));
        return (int) next;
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
