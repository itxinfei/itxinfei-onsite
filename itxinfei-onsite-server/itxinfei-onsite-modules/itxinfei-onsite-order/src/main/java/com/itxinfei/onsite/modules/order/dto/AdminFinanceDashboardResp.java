/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端经营看板响应（08 §5.7 GET /api/v1/admin/finance/dashboard）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 运营端经营看板响应（08 §5.7 GET /api/v1/admin/finance/dashboard）。
 *
 * <p>40 §671/§680 明确工作台由 finance/dashboard + order/stats + refund/list 前端聚合，
 * 08 §5.7 仅给路径级契约；本 DTO 取 40 §124 四 KPI 中可由本域表直接统计的三项 +
 * 33 §111「今日平台 GMV」，不发明表与列（统计口径均来自 07 列）。
 *
 * @param gmv                今日 GMV（今日支付订单实付合计，分，String）
 * @param orderCount          今日订单数
 * @param pendingRefundCount  待审退款单数（40 §124「待处理」）
 * @param platformIncome      平台累计收入（分，String）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminFinanceDashboardResp(

        String gmv,

        long orderCount,

        long pendingRefundCount,

        String platformIncome
) {
}
