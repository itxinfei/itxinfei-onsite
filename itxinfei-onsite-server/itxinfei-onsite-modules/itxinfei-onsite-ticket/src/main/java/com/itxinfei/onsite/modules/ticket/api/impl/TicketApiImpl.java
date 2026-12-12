/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单域对外 API 实现（O-64：sos-alert 自动建 P0 工单）。
 */
package com.itxinfei.onsite.modules.ticket.api.impl;

import com.itxinfei.onsite.modules.ticket.api.TicketApi;
import com.itxinfei.onsite.modules.ticket.dto.TicketCreateReq;
import com.itxinfei.onsite.modules.ticket.service.TicketService;
import org.springframework.stereotype.Service;

/**
 * 工单域对外 API 实现（O-64：sos-alert 自动建 P0 工单）。
 *
 * <p>归 itxinfei-onsite-ticket 模块所有，包装本域 {@link TicketService#createByUser}；
 * 类型/优先级按 08 §5.28 契约固定（5=紧急 / 0=P0，SLA 5min 由工单域 SLA 规则承载）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class TicketApiImpl implements TicketApi {

    /** 工单类型：5=紧急（14 ticket_type 字典）。 */
    private static final int TYPE_EMERGENCY = 5;

    /** 优先级：0=P0（08 §5.28 自动建 P0 工单）。 */
    private static final int PRIORITY_P0 = 0;

    private final TicketService ticketService;

    public TicketApiImpl(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @Override
    public String createEmergencyTicket(Long userId, String orderNo, String title, String description) {
        return ticketService.createByUser(userId,
                new TicketCreateReq(TYPE_EMERGENCY, title, description, orderNo, PRIORITY_P0));
    }

    @Override
    public String createSafetyAlertTicket(Long userId, String orderNo, String title, String description, int priority) {
        // 偏离路线告警：注册 ticket_type=5 紧急 + 调用方优先级（G21 P1，08 §5.29）
        return ticketService.createByUser(userId,
                new TicketCreateReq(TYPE_EMERGENCY, title, description, orderNo, priority));
    }
}
