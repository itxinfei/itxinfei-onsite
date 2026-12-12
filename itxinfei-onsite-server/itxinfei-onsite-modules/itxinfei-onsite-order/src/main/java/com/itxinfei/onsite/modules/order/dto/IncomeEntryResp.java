/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师收支明细流水出参（08 §3.7 GET /api/v1/therapist/income/entries）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 技师收支明细流水出参（08 §3.7 GET /api/v1/therapist/income/entries）。
 *
 * <p>M1 简化：每笔已完成订单一条收入记录；M2 接分账流水后补充抽佣扣除等类型。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record IncomeEntryResp(
        /** 订单编号。 */
        String orderNo,
        /** 金额（分，String 出参，10 §1）。 */
        String amount,
        /** 类型：M1 固定 ORDER_INCOME（订单收入）。 */
        String type,
        /** 发生时间（订单完成时间，yyyy-MM-dd HH:mm:ss）。 */
        String time
) {
}