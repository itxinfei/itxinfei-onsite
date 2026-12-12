/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：MerchantApi 实现：委托 MerchantMapper，实体 → 契约 DTO（O-77）。
 */
package com.itxinfei.onsite.modules.merchant.api.impl;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.itxinfei.onsite.modules.merchant.api.MerchantApi;
import com.itxinfei.onsite.modules.merchant.api.dto.MerchantDTO;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;

/**
 * {@link MerchantApi} 实现：委托 MerchantMapper，实体 → 契约 DTO（O-77）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class MerchantApiImpl implements MerchantApi {

    private final MerchantMapper merchantMapper;

    public MerchantApiImpl(MerchantMapper merchantMapper) {
        this.merchantMapper = merchantMapper;
    }

    @Override
    public MerchantDTO getById(Long id) {
        return toDto(merchantMapper.selectById(id));
    }

    /** 实体 → DTO，null 安全（PII 字段不复制，MerchantDTO 无对应属性）。 */
    private MerchantDTO toDto(Merchant merchant) {
        if (merchant == null) {
            return null;
        }
        MerchantDTO dto = new MerchantDTO();
        BeanUtils.copyProperties(merchant, dto);
        return dto;
    }
}
