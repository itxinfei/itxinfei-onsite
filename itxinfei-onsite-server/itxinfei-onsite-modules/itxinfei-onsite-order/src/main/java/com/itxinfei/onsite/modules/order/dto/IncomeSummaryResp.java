/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师收入概览出参（08 §3.7 GET /api/v1/therapist/income/summary）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 技师收入概览出参（08 §3.7 GET /api/v1/therapist/income/summary）。
 *
 * <p>金额分制 String 出参（10 §1）。收入口径 M1：已完成订单实付合计（未扣抽佣，M2 接分账）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record IncomeSummaryResp(
        /** 本月收入（分，String）。 */
        String monthIncome,
        /** 累计收入（分，String）。 */
        String totalIncome,
        /** 待结算金额（分，String，status=8 待分账）。 */
        String pendingSettle
) {
}