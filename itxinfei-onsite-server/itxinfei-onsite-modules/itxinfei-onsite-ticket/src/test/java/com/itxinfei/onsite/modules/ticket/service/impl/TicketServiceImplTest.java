/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单越权防护单测（11 Week5 行 131 场景 5：用户 A 不可查用户 B 工单）。
 */
package com.itxinfei.onsite.modules.ticket.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.ticket.dto.TicketDetailResp;
import com.itxinfei.onsite.modules.ticket.entity.Ticket;
import com.itxinfei.onsite.modules.ticket.enums.TicketStatus;
import com.itxinfei.onsite.modules.ticket.mapper.TicketMapper;
import com.itxinfei.onsite.modules.ticket.statemachine.TicketStateMachine;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;

/**
 * 工单越权防护单测（11 Week5 行 131 场景 5：用户 A 不可查用户 B 工单）。
 *
 * <p>核心断言：不存在与无权同报 ParamException("工单不存在")，防工单号探测。
 *
 * @author itxinfei（心飞为你飞）
 * @since 1.0.0
 */
class TicketServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long USER_B = 200L;
    private static final String TICKET_NO = "itxinfei20261114003";

    private TicketMapper ticketMapper;
    private TicketServiceImpl service;

    @BeforeEach
    void setUp() {
        ticketMapper = mock(TicketMapper.class);
        service = new TicketServiceImpl(
                ticketMapper,
                mock(TicketStateMachine.class),
                mock(RedissonClient.class));
    }

    /** MP Lambda 缓存初始化：纯单测不启动 Spring，LambdaWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Ticket.class);
    }

    private Ticket ownedBy(Long userId) {
        Ticket ticket = new Ticket();
        ticket.setId(3L);
        ticket.setTicketNo(TICKET_NO);
        ticket.setUserId(userId);
        ticket.setTicketType(1);
        ticket.setPriority(2);
        ticket.setStatus(TicketStatus.SUBMITTED.getValue());
        ticket.setTitle("服务投诉");
        ticket.setDescription("技师迟到");
        return ticket;
    }

    @Test
    void detailByUserRejectsForeignTicket() {
        when(ticketMapper.findByNo(TICKET_NO)).thenReturn(ownedBy(USER_B));
        assertThatThrownBy(() -> service.detailByUser(USER_A, TICKET_NO))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("工单不存在");
    }

    @Test
    void detailByUserRejectsMissingTicket() {
        when(ticketMapper.findByNo(TICKET_NO)).thenReturn(null);
        assertThatThrownBy(() -> service.detailByUser(USER_A, TICKET_NO))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("工单不存在");
    }

    @Test
    void detailByUserAllowsOwnTicket() {
        when(ticketMapper.findByNo(TICKET_NO)).thenReturn(ownedBy(USER_A));
        TicketDetailResp resp = service.detailByUser(USER_A, TICKET_NO);
        assertThat(resp.ticketNo()).isEqualTo(TICKET_NO);
        assertThat(resp.title()).isEqualTo("服务投诉");
        verify(ticketMapper).findByNo(TICKET_NO);
    }

    @Test
    void foreignAndMissingBothReportSameMessage() {
        // 防探测：不存在与无权报同一消息
        when(ticketMapper.findByNo("missing")).thenReturn(null);
        when(ticketMapper.findByNo(TICKET_NO)).thenReturn(ownedBy(USER_B));
        assertThatThrownBy(() -> service.detailByUser(USER_A, "missing"))
                .isInstanceOf(ParamException.class)
                .hasMessage("工单不存在");
        assertThatThrownBy(() -> service.detailByUser(USER_A, TICKET_NO))
                .isInstanceOf(ParamException.class)
                .hasMessage("工单不存在");
    }
}