/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户子账号管理服务实现（08 §4.7）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.modules.merchant.dto.StaffResp;
import com.itxinfei.onsite.modules.merchant.dto.StaffSaveReq;
import com.itxinfei.onsite.modules.merchant.entity.MerchantStaff;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantStaffMapper;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;
import com.itxinfei.onsite.modules.merchant.service.MerchantStaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

/**
 * 商户子账号管理服务实现（08 §4.7）。
 *
 * <p>越权防护：所有操作先 {@link #getOwned} 校验归属，不存在/非本商户统一报
 * "子账号不存在"（PARAM_INVALID，不泄露存在性）。
 *
 * <p>密码口径（O-113）：新增/修改统一 BCrypt.hashpw(强度 10) 落库，与 admin 侧一致（26 §1.2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class MerchantStaffServiceImpl implements MerchantStaffService {

    private final MerchantStaffMapper staffMapper;

    @Override
    public List<StaffResp> list(Long merchantId) {
        return staffMapper.selectList(new LambdaQueryWrapper<MerchantStaff>()
                        .eq(MerchantStaff::getMerchantId, merchantId)
                        .orderByDesc(MerchantStaff::getCreatedAt))
                .stream().map(this::toResp).toList();
    }

    @Override
    public StaffResp create(Long merchantId, StaffSaveReq req) {
        if (req.password() == null || req.password().isBlank()) {
            throw new BusinessException(SystemErrorCode.PARAM_INVALID, "新增子账号必须设置密码");
        }
        if (existsByMobile(merchantId, req.mobile(), null)) {
            throw new BusinessException(SystemErrorCode.PARAM_INVALID, "该手机号已存在子账号");
        }

        MerchantStaff staff = new MerchantStaff();
        staff.setMerchantId(merchantId);
        staff.setName(req.name());
        staff.setMobile(req.mobile());
        staff.setRole(req.role());
        staff.setPasswordHash(BCrypt.hashpw(req.password(), BCrypt.gensalt(10)));
        staff.setStatus(req.status() == null ? 1 : req.status());
        staffMapper.insert(staff);
        return toResp(staff);
    }

    @Override
    public void update(Long merchantId, Long staffId, StaffSaveReq req) {
        MerchantStaff staff = getOwned(merchantId, staffId);
        if (!staff.getMobile().equals(req.mobile())
                && existsByMobile(merchantId, req.mobile(), staffId)) {
            throw new BusinessException(SystemErrorCode.PARAM_INVALID, "该手机号已存在子账号");
        }

        staff.setName(req.name());
        staff.setMobile(req.mobile());
        staff.setRole(req.role());
        if (req.status() != null) {
            staff.setStatus(req.status());
        }
        // password null=不改；否则 BCrypt 哈希后落库（O-113）
        if (req.password() != null && !req.password().isBlank()) {
            staff.setPasswordHash(BCrypt.hashpw(req.password(), BCrypt.gensalt(10)));
        }
        staffMapper.updateById(staff);
    }

    @Override
    public void delete(Long merchantId, Long staffId) {
        MerchantStaff staff = getOwned(merchantId, staffId);
        if (staffId.equals(StpMerchantUtil.getLoginIdAsLong())) {
            throw new BusinessException(SystemErrorCode.PARAM_INVALID, "不能删除当前登录账号");
        }
        // 最后一个店长保护
        if (Integer.valueOf(1).equals(staff.getRole())) {
            long managerCount = staffMapper.selectCount(new LambdaQueryWrapper<MerchantStaff>()
                    .eq(MerchantStaff::getMerchantId, merchantId)
                    .eq(MerchantStaff::getRole, 1));
            if (managerCount <= 1) {
                throw new BusinessException(SystemErrorCode.PARAM_INVALID, "不能删除最后一个店长账号");
            }
        }
        staffMapper.deleteById(staffId);
    }

    /** 校验子账号归属：不存在/非本商户统一抛"子账号不存在"（防越权+防探测）。 */
    private MerchantStaff getOwned(Long merchantId, Long staffId) {
        MerchantStaff staff = staffMapper.selectById(staffId);
        if (staff == null || !merchantId.equals(staff.getMerchantId())) {
            throw new BusinessException(SystemErrorCode.PARAM_INVALID, "子账号不存在");
        }
        return staff;
    }

    /** 同商户下 mobile 查重（excludeStaffId 排除自身，编辑场景）。 */
    private boolean existsByMobile(Long merchantId, String mobile, Long excludeStaffId) {
        LambdaQueryWrapper<MerchantStaff> wrapper = new LambdaQueryWrapper<MerchantStaff>()
                .eq(MerchantStaff::getMerchantId, merchantId)
                .eq(MerchantStaff::getMobile, mobile);
        if (excludeStaffId != null) {
            wrapper.ne(MerchantStaff::getId, excludeStaffId);
        }
        return staffMapper.selectCount(wrapper) > 0;
    }

    private StaffResp toResp(MerchantStaff po) {
        return new StaffResp(
                String.valueOf(po.getId()),
                po.getName(),
                maskMobile(po.getMobile()),
                po.getRole(),
                po.getStatus(),
                po.getLastLoginAt());
    }

    /** 手机号脱敏：138****1234。 */
    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() != 11) {
            return mobile;
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(7);
    }
}