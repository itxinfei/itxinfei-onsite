/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端派单效率统计响应（08 §5.5 admin/order/stats）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 运营端派单效率统计响应（08 §5.5）。
 *
 * @param pendingDispatchCount 当前待派单数（status=1）
 * @param todayNewOrderCount   今日新增订单数
 * @param todayDispatchedCount 今日已派单数（今日下单且已派单，status>=2）
 * @param avgWaitMinutes       待派单平均等待时长（分钟，status=1 池内均值；空池为 0）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminDispatchStatsResp(
        int pendingDispatchCount,
        int todayNewOrderCount,
        int todayDispatchedCount,
        long avgWaitMinutes
) {
}
