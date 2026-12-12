/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单状态机单测（25 §8.2 转换矩阵 7 条边 + fire CAS 模板）。
 */
package com.itxinfei.onsite.modules.ticket.statemachine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.ticket.entity.Ticket;
import com.itxinfei.onsite.modules.ticket.enums.TicketEvent;
import com.itxinfei.onsite.modules.ticket.enums.TicketStatus;
import com.itxinfei.onsite.modules.ticket.mapper.TicketMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 工单状态机单测（25 §8.2 转换矩阵 7 条边 + fire CAS 模板）。
 *
 * <p>覆盖：
 * <ul>
 *   <li>next()：7 条注册边逐条校验目标态</li>
 *   <li>next()：未注册转换返回 null</li>
 *   <li>next()：终态 95 无出边</li>
 *   <li>fire()：成功路径（CAS=1 → 回写实体）</li>
 *   <li>fire()：CAS 冲突（rows=0 → ParamException）</li>
 *   <li>fire()：未注册转换 → ParamException</li>
 *   <li>fire()：工单不存在 → ParamException</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class TicketStateMachineTest {

    private TicketMapper ticketMapper;
    private TicketStateMachine stateMachine;

    @BeforeEach
    void setUp() {
        ticketMapper = mock(TicketMapper.class);
        stateMachine = new TicketStateMachine(ticketMapper);
    }

    // ==================== next() 全量边校验 ====================

    @Test
    void testSubmittedEdges() {
        assertThat(stateMachine.next(TicketStatus.SUBMITTED, TicketEvent.ACCEPT))
                .isEqualTo(TicketStatus.ACCEPTED);
    }

    @Test
    void testAcceptedEdges() {
        assertThat(stateMachine.next(TicketStatus.ACCEPTED, TicketEvent.EVIDENCE))
                .isEqualTo(TicketStatus.EVIDENCING);
        assertThat(stateMachine.next(TicketStatus.ACCEPTED, TicketEvent.JUDGE))
                .isEqualTo(TicketStatus.JUDGED);
    }

    @Test
    void testEvidencingEdges() {
        assertThat(stateMachine.next(TicketStatus.EVIDENCING, TicketEvent.JUDGE))
                .isEqualTo(TicketStatus.JUDGED);
    }

    @Test
    void testJudgedEdges() {
        assertThat(stateMachine.next(TicketStatus.JUDGED, TicketEvent.EXECUTE))
                .isEqualTo(TicketStatus.EXECUTING);
        assertThat(stateMachine.next(TicketStatus.JUDGED, TicketEvent.CLOSE))
                .isEqualTo(TicketStatus.CLOSED);
    }

    @Test
    void testExecutingEdges() {
        assertThat(stateMachine.next(TicketStatus.EXECUTING, TicketEvent.CLOSE))
                .isEqualTo(TicketStatus.CLOSED);
    }

    // ==================== next() 未注册 / 终态 ====================

    @Test
    void testUnregisteredTransitionReturnsNull() {
        assertThat(stateMachine.next(TicketStatus.SUBMITTED, TicketEvent.JUDGE)).isNull();
        assertThat(stateMachine.next(TicketStatus.ACCEPTED, TicketEvent.CLOSE)).isNull();
        assertThat(stateMachine.next(TicketStatus.EVIDENCING, TicketEvent.ACCEPT)).isNull();
    }

    @Test
    void testTerminalStateHasNoOutgoing() {
        for (TicketEvent event : TicketEvent.values()) {
            assertThat(stateMachine.next(TicketStatus.CLOSED, event)).isNull();
        }
    }

    // ==================== fire() 行为校验 ====================

    @Test
    void testFireSuccess() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setTicketNo("TK20261117001");
        ticket.setStatus(TicketStatus.SUBMITTED.getValue());
        when(ticketMapper.findByNo("TK20261117001")).thenReturn(ticket);
        when(ticketMapper.casUpdateStatus(1L, TicketStatus.SUBMITTED.getValue(), TicketStatus.ACCEPTED.getValue()))
                .thenReturn(1);

        Ticket result = stateMachine.fire("TK20261117001", TicketEvent.ACCEPT);

        assertThat(result.getStatus()).isEqualTo(TicketStatus.ACCEPTED.getValue());
    }

    @Test
    void testFireCasConflict() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setTicketNo("TK20261117001");
        ticket.setStatus(TicketStatus.ACCEPTED.getValue());
        when(ticketMapper.findByNo("TK20261117001")).thenReturn(ticket);
        when(ticketMapper.casUpdateStatus(anyLong(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any())).thenReturn(0);

        assertThatThrownBy(() -> stateMachine.fire("TK20261117001", TicketEvent.EVIDENCE))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("状态已变更");
    }

    @Test
    void testFireUnregisteredTransition() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setTicketNo("TK20261117001");
        ticket.setStatus(TicketStatus.CLOSED.getValue());
        when(ticketMapper.findByNo("TK20261117001")).thenReturn(ticket);

        assertThatThrownBy(() -> stateMachine.fire("TK20261117001", TicketEvent.ACCEPT))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("不允许操作");
    }

    @Test
    void testFireTicketNotFound() {
        when(ticketMapper.findByNo(org.mockito.ArgumentMatchers.anyString())).thenReturn(null);

        assertThatThrownBy(() -> stateMachine.fire("TK404", TicketEvent.ACCEPT))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("工单不存在");
    }
}