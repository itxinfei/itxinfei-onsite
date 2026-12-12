/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单列表项响应（08 §5.27 `GET /api/v1/admin/cs/tickets` / `GET /api/v1/customer/cs/tickets`）。
 */
package com.itxinfei.onsite.modules.ticket.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 工单列表项响应（08 §5.27 `GET /api/v1/admin/cs/tickets` / `GET /api/v1/customer/cs/tickets`）。
 *
 * @param ticketNo   工单编号
 * @param ticketType 工单类型
 * @param priority   优先级（0-3）
 * @param status     状态值（90-95）
 * @param statusLabel 状态中文
 * @param title      标题
 * @param createdAt  创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TicketListResp(

        String ticketNo,

        Integer ticketType,

        Integer priority,

        Integer status,

        String statusLabel,

        String title,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}