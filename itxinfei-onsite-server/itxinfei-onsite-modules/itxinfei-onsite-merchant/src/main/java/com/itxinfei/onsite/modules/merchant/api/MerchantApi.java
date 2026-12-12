/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户域跨模块契约接口（MerchantApi，O-77）。
 */
package com.itxinfei.onsite.modules.merchant.api;

import com.itxinfei.onsite.modules.merchant.api.dto.MerchantDTO;

/**
 * 商户域跨模块契约接口（O-77：跨模块经 Api 契约，AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface MerchantApi {

    /**
     * 按 ID 取商户基础信息（G19 商户赋能代查，08 §5.29）。
     *
     * @param id 商户 ID
     * @return 商户基础信息；不存在返回 null
     */
    MerchantDTO getById(Long id);
}
