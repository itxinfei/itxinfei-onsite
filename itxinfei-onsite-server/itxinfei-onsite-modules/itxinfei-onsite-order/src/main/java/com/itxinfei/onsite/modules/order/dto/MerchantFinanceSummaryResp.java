/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户经营总览（08 §4.6 GET /api/v1/merchant/finance/summary）。
 */
package com.itxinfei.onsite.modules.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 商户经营总览（08 §4.6 GET /api/v1/merchant/finance/summary）。
 *
 * <p>金额一律分制 String 出参（13 规约）；收入口径=已完成订单实付金额（status IN 7/8/13），
 * 与技师端收入口径一致；待结算=status=8 待分账，已结算=split_record 分账成功商户所得。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "商户经营总览")
public record MerchantFinanceSummaryResp(

        @Schema(description = "今日收入（分）")
        String todayIncome,

        @Schema(description = "本月收入（分）")
        String monthIncome,

        @Schema(description = "累计收入（分）")
        String totalIncome,

        @Schema(description = "今日完成订单数")
        @JsonSerialize(using = ToStringSerializer.class)
        Long todayOrders,

        @Schema(description = "本月完成订单数")
        @JsonSerialize(using = ToStringSerializer.class)
        Long monthOrders,

        @Schema(description = "待结算金额（分，status=8 待分账）")
        String pendingSettle,

        @Schema(description = "已结算金额（分，split_record 分账成功商户所得）")
        String settledAmount
) {
}