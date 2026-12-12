/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户基础信息契约 DTO（G19 商户赋能代查，08 §5.29）。
 */
package com.itxinfei.onsite.modules.merchant.api.dto;

import lombok.Data;

/**
 * 商户基础信息契约 DTO（G19 商户赋能代查用，08 §5.29）。
 *
 * <p>PII 字段（mobile/address 等）不入契约（19 数据分级：跨模块只传业务必需字段）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
public class MerchantDTO {

    /** 商户 ID */
    private Long id;

    /** 商户名称 */
    private String merchantName;

    /** 商户类型（07 merchant.merchant_type） */
    private Integer merchantType;

    /** 城市 ID（区域均价/供需比口径） */
    private Integer cityId;

    /** 城市名称 */
    private String cityName;

    /** 商户状态（0 待审核 / 1 正常 / 2 冻结，07 merchant.status） */
    private Integer status;
}
