/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户收支流水明细项（08 §4.6 GET /api/v1/merchant/finance/entries）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商户收支流水明细项（08 §4.6 GET /api/v1/merchant/finance/entries）。
 *
 * <p>M1 数据源=order 表投影：已完成订单→订单收入(+pay_amount)、
 * 已退款订单→退款(-pay_amount)；抽佣/调整 M2 接 ledger_entry 后补。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "商户收支流水明细项")
public record MerchantFinanceEntryResp(

        @Schema(description = "流水号（订单 ID）")
        String id,

        @Schema(description = "流水类型：1 订单收入 / 2 抽佣 / 3 退款 / 4 调整")
        Integer type,

        @Schema(description = "类型中文")
        String typeLabel,

        @Schema(description = "金额（分，正=收入 负=支出）")
        String amount,

        @Schema(description = "关联订单号")
        String orderNo,

        @Schema(description = "备注")
        String remark,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @Schema(description = "时间")
        LocalDateTime createdAt
) {
}