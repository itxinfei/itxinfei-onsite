/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师工作台数据出参（08 §3.3 GET /api/v1/therapist/workbench）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 技师工作台数据出参（08 §3.3 GET /api/v1/therapist/workbench）。
 *
 * <p>金额字段分制 String 出参（10 §1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record WorkbenchResp(
        /** 今日完成单量。 */
        long todayOrders,
        /** 今日收入（分，String 出参）。 */
        String todayIncome,
        /** 进行中订单数（待接单后至待确认，status 2-6）。 */
        long pendingOrders,
        /** 本月接单数（therapist.month_orders 冗余字段）。 */
        int monthOrders,
        /** 本月收入（分，String 出参）。 */
        String monthIncome,
        /** 综合评分。 */
        BigDecimal rating,
        /** 待处理消息（M1 返回空数组，M2 接消息中心）。 */
        List<String> notifications
) {
}