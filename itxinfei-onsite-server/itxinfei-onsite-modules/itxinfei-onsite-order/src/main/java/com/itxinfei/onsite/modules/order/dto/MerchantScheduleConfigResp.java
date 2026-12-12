/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户排班/绩效数据响应（08 §5.29 G19 第 1 组 schedule-config）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商户排班/绩效数据响应（08 §5.29 G19 第 1 组：技师排班出勤率 + 绩效得分 + 准时率 + 投诉率，日/周/月）。
 *
 * <p>M1 = 运营后台数据看板代查（08 §5.29 第 7 批冲突⑨裁决；商户自助视图 = M2）。
 * 口径：完成单 = status 7（25 状态机）；准时率 = 到达留痕（order_track event=2）不晚于
 * appointTime 的比例；投诉率 = 低分评价（overallRating≤2）占比；绩效得分 = 平均 overallRating（1-5）。
 *
 * @param merchantId       商户 ID
 * @param period           周期（day/week/month）
 * @param totalTechnicians 历史全部技师数（有过完成单的去重技师）
 * @param activeTechnicians 周期内有完成单的技师数
 * @param attendanceRate   排班出勤率 = active/total（无技师为 null）
 * @param technicians      技师绩效明细（完成单降序，上限 50）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantScheduleConfigResp(
        String merchantId,
        String period,
        Integer totalTechnicians,
        Integer activeTechnicians,
        BigDecimal attendanceRate,
        List<TechnicianPerfItem> technicians
) {
}
