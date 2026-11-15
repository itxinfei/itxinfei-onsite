package com.xinfei.xfdj.modules.merchant.service;

import com.xinfei.xfdj.modules.merchant.dto.MerchantInfoResp;
import com.xinfei.xfdj.modules.merchant.dto.MerchantInfoUpdateReq;

/**
 * 商户信息查看/编辑服务（08 §4.7 GET/PUT /api/v1/merchant/info）。
 *
 * @author xfdj
 * @since 1.0.0
 */
public interface MerchantInfoService {

    /** 查看本商户信息（不含敏感字段）。 */
    MerchantInfoResp get(Long merchantId);

    /** 编辑本商户信息（null 字段不修改）。 */
    void update(Long merchantId, MerchantInfoUpdateReq req);
}