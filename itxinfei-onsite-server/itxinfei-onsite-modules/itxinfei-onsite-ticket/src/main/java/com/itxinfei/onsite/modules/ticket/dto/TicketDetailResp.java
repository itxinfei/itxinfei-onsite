/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单详情响应（08 §5.27 `GET /api/v1/admin/cs/tickets/{id}` / `GET /api/v1/customer/cs/tickets/{id}`）。
 */
package com.itxinfei.onsite.modules.ticket.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 工单详情响应（08 §5.27 `GET /api/v1/admin/cs/tickets/{id}` / `GET /api/v1/customer/cs/tickets/{id}`）。
 *
 * @param ticketNo        工单编号
 * @param ticketType      工单类型
 * @param ticketTypeLabel 工单类型中文
 * @param priority        优先级（0-3）
 * @param priorityLabel   优先级中文
 * @param status          状态值（90-95）
 * @param statusLabel     状态中文
 * @param orderNo         关联订单编号（冗余展示，M1 暂不回填——跨模块查询留 Week5+）
 * @param title           标题
 * @param description     描述
 * @param assignedAgentId 当前处理人 ID
 * @param resolutionType  裁决结果类型
 * @param resolutionNote  裁决备注
 * @param createdAt       创建时间
 * @param closedAt        关闭时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TicketDetailResp(

        String ticketNo,

        Integer ticketType,

        String ticketTypeLabel,

        Integer priority,

        String priorityLabel,

        Integer status,

        String statusLabel,

        String orderNo,

        String title,

        String description,

        @JsonSerialize(using = ToStringSerializer.class)
        Long assignedAgentId,

        Integer resolutionType,

        String resolutionNote,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime closedAt
) {
}