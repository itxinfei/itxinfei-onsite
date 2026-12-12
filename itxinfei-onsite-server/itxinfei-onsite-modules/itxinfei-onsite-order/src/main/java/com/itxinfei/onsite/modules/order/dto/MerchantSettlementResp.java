/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户结算单列表项（08 §4.6 GET /api/v1/merchant/finance/settlements）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 商户结算单列表项（08 §4.6 GET /api/v1/merchant/finance/settlements）。
 *
 * <p>07 无独立 settlement 表，按 29 §5 T+1 分账视图投影 split_record（与运营端口径一致）；
 * serviceName 从 order_item 冗余回填。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "商户结算单列表项")
public record MerchantSettlementResp(

        @Schema(description = "结算单号（split_record.id）")
        String settlementId,

        @Schema(description = "订单编号")
        String orderNo,

        @Schema(description = "服务项目名")
        String serviceName,

        @Schema(description = "实付金额（分）")
        String payAmount,

        @Schema(description = "平台抽佣（分）")
        String commission,

        @Schema(description = "商户应得（分）")
        String merchantIncome,

        @Schema(description = "结算状态：0 待结算 / 1 已结算")
        Integer settleStatus,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @Schema(description = "结算时间")
        LocalDateTime settledAt
) {
}