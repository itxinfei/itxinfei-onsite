/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：预警中心告警项响应（11 Week4 任务 5：3 类告警规则实时计算）。
 */
package com.itxinfei.onsite.modules.ticket.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 预警中心告警项响应（11 Week4 任务 5：3 类告警规则实时计算）。
 *
 * <p>M1 查询型看板，不持久化告警记录（07 无告警表）；PagerDuty 对接 M2。
 *
 * @param alertType  告警类型：THERAPIST_OFFLINE=技师在线=0 / CITY_BAD_REVIEW=城市差评率 / MERCHANT_REFUND_RATE=商户月退款率
 * @param priority   优先级：0=P0 1=P1
 * @param targetId   告警目标 ID（城市 ID / 商户 ID）
 * @param targetName 告警目标名称
 * @param metricValue 当前指标值
 * @param threshold   告警阈值
 * @param triggeredAt 触发时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AlertItemResp(

        String alertType,

        Integer priority,

        @JsonSerialize(using = ToStringSerializer.class)
        Long targetId,

        String targetName,

        String metricValue,

        String threshold,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime triggeredAt
) {
}