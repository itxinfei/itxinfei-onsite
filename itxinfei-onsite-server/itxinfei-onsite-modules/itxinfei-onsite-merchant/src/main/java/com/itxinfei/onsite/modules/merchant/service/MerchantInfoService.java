/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户信息查看/编辑服务（08 §4.7 GET/PUT /api/v1/merchant/info）。
 */
package com.itxinfei.onsite.modules.merchant.service;

import com.itxinfei.onsite.modules.merchant.dto.MerchantInfoResp;
import com.itxinfei.onsite.modules.merchant.dto.MerchantInfoUpdateReq;

/**
 * 商户信息查看/编辑服务（08 §4.7 GET/PUT /api/v1/merchant/info）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface MerchantInfoService {

    /** 查看本商户信息（不含敏感字段）。 */
    MerchantInfoResp get(Long merchantId);

    /** 编辑本商户信息（null 字段不修改）。 */
    void update(Long merchantId, MerchantInfoUpdateReq req);
}