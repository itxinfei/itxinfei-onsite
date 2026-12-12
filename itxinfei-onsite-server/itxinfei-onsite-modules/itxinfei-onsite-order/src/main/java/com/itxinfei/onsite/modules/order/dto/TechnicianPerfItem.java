/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师绩效明细（08 §5.29 G19 第 1 组 schedule-config）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;

/**
 * 技师绩效明细（08 §5.29 G19 第 1 组）。
 *
 * <p>ID 出参 String（10 §1）；比率字段为 0-1 小数（scale 4）。
 *
 * @param therapistId     技师 ID
 * @param therapistName   技师姓名
 * @param completedOrders 周期内完成单数（status 7）
 * @param avgRating       平均 overallRating（1-5，无评价为 0）
 * @param onTimeRate      准时率（无可判准时预约单为 null）
 * @param complaintRate   投诉率（低分评价占比，无评价为 0）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TechnicianPerfItem(
        String therapistId,
        String therapistName,
        Integer completedOrders,
        BigDecimal avgRating,
        BigDecimal onTimeRate,
        BigDecimal complaintRate
) {
}
