/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：商户认证服务实现（08 §4.1）。
 */
package com.xinfei.xfdj.modules.merchant.service.impl;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.common.error.SystemErrorCode;
import com.xinfei.xfdj.modules.merchant.dto.MerchantLoginReq;
import com.xinfei.xfdj.modules.merchant.dto.MerchantLoginResp;
import com.xinfei.xfdj.modules.merchant.dto.MerchantRegisterReq;
import com.xinfei.xfdj.modules.merchant.dto.MerchantRegisterResp;
import com.xinfei.xfdj.modules.merchant.entity.Merchant;
import com.xinfei.xfdj.modules.merchant.entity.MerchantQualification;
import com.xinfei.xfdj.modules.merchant.entity.MerchantStaff;
import com.xinfei.xfdj.modules.merchant.error.MerchantErrorCode;
import com.xinfei.xfdj.modules.merchant.mapper.MerchantMapper;
import com.xinfei.xfdj.modules.merchant.mapper.MerchantQualificationMapper;
import com.xinfei.xfdj.modules.merchant.mapper.MerchantStaffMapper;
import com.xinfei.xfdj.starter.satoken.StpMerchantUtil;
import com.xinfei.xfdj.modules.merchant.service.MerchantAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商户认证服务实现（08 §4.1）。
 *
 * <p>M1 Mock 口径：
 * <ul>
 *   <li>register 即创建店长子账号（初始密码 123456），M2 改为审核通过后短信下发；</li>
 *   <li>login 按 mobile 单条件查 staff（M1 假设手机号全局唯一），
 *       M2 改为 merchantId + mobile 双条件（uk_merchant_mobile 语义）；</li>
 *   <li>password 明文比对，M2 接 BCrypt（26 §3 密钥中心）。</li>
 * </ul>
 *
 * @author xfdj
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class MerchantAuthServiceImpl implements MerchantAuthService {

    private static final String DEFAULT_STAFF_PASSWORD = "123456";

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

        // 2. 自动创建店长子账号（M1 Mock：初始密码 123456）
        MerchantStaff staff = new MerchantStaff();
        staff.setMerchantId(merchant.getId());
        staff.setName("店长");
        staff.setMobile(req.contactPhone());
        staff.setRole(1);
        staff.setPasswordHash(DEFAULT_STAFF_PASSWORD);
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
        // M1 明文比对；M2 改 BCrypt.checkpw(req.password(), staff.getPasswordHash())
        if (!req.password().equals(staff.getPasswordHash())) {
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