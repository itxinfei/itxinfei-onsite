/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师归属校验器实现（O-77：实现留技师域，接口下沉 starter）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import org.springframework.stereotype.Service;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.starter.satoken.TherapistOwnershipVerifier;

/**
 * 技师归属校验器实现（O-77：实现留技师域，接口下沉 starter）。
 *
 * <p>供 starter 的 {@code TherapistContext} 在商户代操作场景校验目标技师归属，
 * 越权统一抛 30006（24 错误码 / 08 §3 越权防护）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class TherapistOwnershipVerifierImpl implements TherapistOwnershipVerifier {

    private final TherapistMapper therapistMapper;

    public TherapistOwnershipVerifierImpl(TherapistMapper therapistMapper) {
        this.therapistMapper = therapistMapper;
    }

    @Override
    public void requireOwnedByMerchant(Long merchantId, Long therapistId) {
        if (merchantId == null) {
            throw new BusinessException(TherapistErrorCode.MERCHANT_PERMISSION_DENIED);
        }
        Therapist therapist = therapistMapper.selectById(therapistId);
        if (therapist == null || therapist.getMerchantId() == null
                || !therapist.getMerchantId().equals(merchantId)) {
            throw new BusinessException(TherapistErrorCode.MERCHANT_PERMISSION_DENIED);
        }
    }
}
