/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户收入趋势点（08 §4.6 GET /api/v1/merchant/finance/income-trend；39 §2.2 折线图数据源）。
 */
package com.itxinfei.onsite.modules.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 商户收入趋势点（08 §4.6 GET /api/v1/merchant/finance/income-trend；39 §2.2 折线图数据源）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "商户收入趋势点")
public record MerchantIncomeTrendResp(

        @Schema(description = "日期（yyyy-MM-dd）")
        String date,

        @Schema(description = "当日收入（分）")
        String income,

        @Schema(description = "当日订单数")
        @JsonSerialize(using = ToStringSerializer.class)
        Long orders
) {
}