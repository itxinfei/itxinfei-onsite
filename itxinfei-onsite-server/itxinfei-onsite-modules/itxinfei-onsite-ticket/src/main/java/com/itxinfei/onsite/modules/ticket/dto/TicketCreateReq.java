/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端创建工单请求（08 §5.27 `POST /api/v1/customer/cs/tickets`）。
 */
package com.itxinfei.onsite.modules.ticket.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * C 端创建工单请求（08 §5.27 `POST /api/v1/customer/cs/tickets`）。
 *
 * <p>投诉自动关联当前订单号；类型/优先级字典见 14 ticket_type / ticket_priority。
 *
 * @param ticketType  工单类型：1=投诉 2=退款 3=咨询 4=建议 5=紧急 6=其他
 * @param title       标题
 * @param description 描述
 * @param orderNo     关联订单编号（投诉/退款必填）
 * @param priority    优先级（可选，默认 P2：0=P0 1=P1 2=P2 3=P3）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TicketCreateReq(

        @NotNull Integer ticketType,

        @NotNull @Size(max = 256) String title,

        @NotNull String description,

        String orderNo,

        Integer priority
) {
}