/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户认证服务实现（08 §4.1）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.modules.merchant.dto.MerchantLoginReq;
import com.itxinfei.onsite.modules.merchant.dto.MerchantLoginResp;
import com.itxinfei.onsite.modules.merchant.dto.MerchantRegisterReq;
import com.itxinfei.onsite.modules.merchant.dto.MerchantRegisterResp;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.entity.MerchantQualification;
import com.itxinfei.onsite.modules.merchant.entity.MerchantStaff;
import com.itxinfei.onsite.modules.merchant.error.MerchantErrorCode;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantQualificationMapper;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantStaffMapper;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;
import com.itxinfei.onsite.modules.merchant.service.MerchantAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商户认证服务实现（08 §4.1）。
 *
 * <p>M1 Mock 口径：
 * <ul>
 *   <li>register 即创建店长子账号（初始密码 admin123），M2 改为审核通过后短信下发；</li>
 *   <li>login 按 mobile 单条件查 staff（M1 假设手机号全局唯一），
 *       M2 改为 merchantId + mobile 双条件（uk_merchant_mobile 语义）；</li>
 *   <li>password 使用 BCrypt.checkpw 校验（O-113，强度 10，与 admin 侧一致）；
 *       历史明文行在登录成功时透明升级为 BCrypt 哈希，存量数据无需迁移；</li>
 *   <li>注册自动创建的店长子账号初始密码与后台超管、dev 种子统一为 admin123（O-113 口径同步）。</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class MerchantAuthServiceImpl implements MerchantAuthService {

    /** 默认子账号密码（O-113：与 sys_user admin123、dev 种子一致，落库前经 BCrypt 哈希）。 */
    private static final String DEFAULT_STAFF_PASSWORD = "admin123";

    private final MerchantMapper merchantMapper;
    private final MerchantStaffMapper staffMapper;
    private final MerchantQualificationMapper qualificationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MerchantRegisterResp register(MerchantRegisterReq req) {
        // 企业商户营业执照必填（05 §A1）
        if (Integer.valueOf(2).equals(req.merchantType())
                && (req.businessLicense() == null || req.businessLicense().isBlank())) {
            throw new BusinessException(SystemErrorCode.PARAM_INVALID, "企业商户必须上传营业执照");
        }

        // 1. 写商户主体（status=0 待审核）
        Merchant merchant = new Merchant();
        merchant.setMerchantName(req.name());
        merchant.setMerchantType(req.merchantType());
        merchant.setMobile(req.contactPhone());
        merchant.setLegalIdCardNo(req.idCard());
        merchant.setCityId(req.cityId());
        merchant.setCityName(req.cityName());
        merchant.setAddress(req.address());
        merchant.setLongitude(req.longitude());
        merchant.setLatitude(req.latitude());
        merchant.setIntro(req.intro());
        merchant.setStatus(0);
        merchant.setJoinedAt(LocalDateTime.now());
        merchantMapper.insert(merchant);

        // 2. 自动创建店长子账号（M1 Mock：初始密码 admin123，BCrypt 落库）
        MerchantStaff staff = new MerchantStaff();
        staff.setMerchantId(merchant.getId());
        staff.setName("店长");
        staff.setMobile(req.contactPhone());
        staff.setRole(1);
        staff.setPasswordHash(BCrypt.hashpw(DEFAULT_STAFF_PASSWORD, BCrypt.gensalt(10)));
        staff.setStatus(1);
        staffMapper.insert(staff);

        // 3. 营业执照落资质表（qual_type=1，07 §4 merchant_qualification）
        if (req.businessLicense() != null && !req.businessLicense().isBlank()) {
            MerchantQualification qual = new MerchantQualification();
            qual.setMerchantId(merchant.getId());
            qual.setQualType(1);
            qual.setCertImage(req.businessLicense());
            qual.setAuditStatus(0);
            qualificationMapper.insert(qual);
        }

        return new MerchantRegisterResp(String.valueOf(merchant.getId()), 0);
    }

    @Override
    public MerchantLoginResp login(MerchantLoginReq req) {
        // M1：按 mobile 单条件查；M2 改 merchantId + mobile
        MerchantStaff staff = staffMapper.selectOne(new LambdaQueryWrapper<MerchantStaff>()
                .eq(MerchantStaff::getMobile, req.mobile())
                .last("LIMIT 1"));
        if (staff == null) {
            throw new BusinessException(SystemErrorCode.PARAM_INVALID, "手机号或密码错误");
        }
        if (Integer.valueOf(0).equals(staff.getStatus())) {
            throw new BusinessException(MerchantErrorCode.STAFF_PERMISSION_DENIED, "账号已禁用，请联系店长");
        }
        // O-113：BCrypt 校验（26 §1.2 唯一推荐算法）；历史明文行（hash 非 $2 开头）
        // 仅在比对通过后透明升级为 BCrypt，避免 dev/旧库存量账号被锁死。
        // 注意先判前缀再校验：BCrypt.checkpw 对非法摘要会抛 IllegalArgumentException。
        String storedHash = staff.getPasswordHash();
        boolean bcryptRow = storedHash != null && storedHash.startsWith("$2");
        boolean matched = bcryptRow && BCrypt.checkpw(req.password(), storedHash);
        if (!bcryptRow && req.password().equals(storedHash)) {
            matched = true;
            String upgraded = BCrypt.hashpw(req.password(), BCrypt.gensalt(10));
            staffMapper.update(null, new LambdaUpdateWrapper<MerchantStaff>()
                    .set(MerchantStaff::getPasswordHash, upgraded)
                    .eq(MerchantStaff::getId, staff.getId()));
        }
        if (!matched) {
            throw new BusinessException(SystemErrorCode.PARAM_INVALID, "手机号或密码错误");
        }

        Merchant merchant = merchantMapper.selectById(staff.getMerchantId());
        if (merchant == null) {
            throw new BusinessException(MerchantErrorCode.NOT_REGISTERED);
        }
        if (Integer.valueOf(2).equals(merchant.getStatus())) {
            throw new BusinessException(MerchantErrorCode.FROZEN);
        }

        // 商户端多账号体系登录（type=merchant，loginId=staffId）
        StpMerchantUtil.login(staff.getId());
        StpMerchantUtil.setMerchantId(merchant.getId());
        staffMapper.update(null, new LambdaUpdateWrapper<MerchantStaff>()
                .set(MerchantStaff::getLastLoginAt, LocalDateTime.now())
                .eq(MerchantStaff::getId, staff.getId()));

        return new MerchantLoginResp(
                StpMerchantUtil.getTokenValue(),
                StpMerchantUtil.getTokenTimeout(),
                String.valueOf(staff.getId()),
                String.valueOf(merchant.getId()),
                staff.getName(),
                staff.getRole());
    }
}