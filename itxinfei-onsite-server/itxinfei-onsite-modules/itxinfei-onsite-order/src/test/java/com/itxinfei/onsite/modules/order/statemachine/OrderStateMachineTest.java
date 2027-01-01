/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单状态机单测（25 §2.1 全量转换矩阵 + §5.1 fire 五步模板）。
 */
package com.itxinfei.onsite.modules.order.statemachine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderStatusLog;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderStatusLogMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 订单状态机单测（25 §2.1 全量转换矩阵 + §5.1 fire 五步模板）。
 *
 * <p>覆盖：
 * <ul>
 *   <li>next()：全量 43 条注册边逐条校验目标态</li>
 *   <li>next()：未注册转换返回 null</li>
 *   <li>next()：终态（11/12）无出边</li>
 *   <li>fire()：成功路径（CAS=1 → 写日志 → 回写实体）</li>
 *   <li>fire()：CAS 冲突（rows=0 → 20007）</li>
 *   <li>fire()：未注册转换 → 20007</li>
 *   <li>fire()：订单不存在 → 20033</li>
 * </ul>
 *
 * @author itxinfei（心飞为你飞）
 * @since 1.0.0
 */
class OrderStateMachineTest {

    private OrderMapper orderMapper;
    private OrderStatusLogMapper logMapper;
    private OrderStateMachine stateMachine;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        logMapper = mock(OrderStatusLogMapper.class);
        stateMachine = new OrderStateMachine(orderMapper, logMapper);
    }

    // ==================== next() 全量边校验 ====================

    @Test
    void testPayPendingEdges() {
        assertThat(stateMachine.next(OrderStatus.PAY_PENDING, OrderEvent.PAY_SUCCESS)).isEqualTo(OrderStatus.ASSIGN_PENDING);
        assertThat(stateMachine.next(OrderStatus.PAY_PENDING, OrderEvent.USER_CANCEL)).isEqualTo(OrderStatus.CANCELED);
        assertThat(stateMachine.next(OrderStatus.PAY_PENDING, OrderEvent.PAY_TIMEOUT)).isEqualTo(OrderStatus.CANCELED);
        assertThat(stateMachine.next(OrderStatus.PAY_PENDING, OrderEvent.ADMIN_CANCEL)).isEqualTo(OrderStatus.CANCELED);
    }

    @Test
    void testAssignPendingEdges() {
        assertThat(stateMachine.next(OrderStatus.ASSIGN_PENDING, OrderEvent.ASSIGN)).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(stateMachine.next(OrderStatus.ASSIGN_PENDING, OrderEvent.GRAB)).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(stateMachine.next(OrderStatus.ASSIGN_PENDING, OrderEvent.FORCE_ASSIGN)).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(stateMachine.next(OrderStatus.ASSIGN_PENDING, OrderEvent.MERCHANT_REJECT)).isEqualTo(OrderStatus.CANCELED);
        assertThat(stateMachine.next(OrderStatus.ASSIGN_PENDING, OrderEvent.AUTO_CANCEL_TIMEOUT)).isEqualTo(OrderStatus.CANCELED);
        assertThat(stateMachine.next(OrderStatus.ASSIGN_PENDING, OrderEvent.REASSIGN)).isEqualTo(OrderStatus.ASSIGN_PENDING);
        assertThat(stateMachine.next(OrderStatus.ASSIGN_PENDING, OrderEvent.USER_CANCEL)).isEqualTo(OrderStatus.CANCELED);
        assertThat(stateMachine.next(OrderStatus.ASSIGN_PENDING, OrderEvent.ADMIN_CANCEL)).isEqualTo(OrderStatus.CANCELED);
    }

    @Test
    void testAssignedEdges() {
        assertThat(stateMachine.next(OrderStatus.ASSIGNED, OrderEvent.THERAPIST_ACCEPT)).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(stateMachine.next(OrderStatus.ASSIGNED, OrderEvent.THERAPIST_REJECT)).isEqualTo(OrderStatus.ASSIGN_PENDING);
        assertThat(stateMachine.next(OrderStatus.ASSIGNED, OrderEvent.DEPART)).isEqualTo(OrderStatus.DEPARTED);
        assertThat(stateMachine.next(OrderStatus.ASSIGNED, OrderEvent.REASSIGN)).isEqualTo(OrderStatus.ASSIGNED);
        assertThat(stateMachine.next(OrderStatus.ASSIGNED, OrderEvent.USER_CANCEL)).isEqualTo(OrderStatus.CANCELED);
        assertThat(stateMachine.next(OrderStatus.ASSIGNED, OrderEvent.ADMIN_CANCEL)).isEqualTo(OrderStatus.CANCELED);
    }

    @Test
    void testDepartedEdges() {
        assertThat(stateMachine.next(OrderStatus.DEPARTED, OrderEvent.ARRIVE)).isEqualTo(OrderStatus.ARRIVED);
        assertThat(stateMachine.next(OrderStatus.DEPARTED, OrderEvent.ARRIVE_TIMEOUT)).isEqualTo(OrderStatus.AFTER_SALE);
    }

    @Test
    void testArrivedEdges() {
        assertThat(stateMachine.next(OrderStatus.ARRIVED, OrderEvent.START)).isEqualTo(OrderStatus.IN_SERVICE);
    }

    @Test
    void testInServiceEdges() {
        assertThat(stateMachine.next(OrderStatus.IN_SERVICE, OrderEvent.COMPLETE)).isEqualTo(OrderStatus.CONFIRM_PENDING);
        assertThat(stateMachine.next(OrderStatus.IN_SERVICE, OrderEvent.EXTEND)).isEqualTo(OrderStatus.IN_SERVICE);
        assertThat(stateMachine.next(OrderStatus.IN_SERVICE, OrderEvent.EXTEND_CONFIRM)).isEqualTo(OrderStatus.IN_SERVICE);
        assertThat(stateMachine.next(OrderStatus.IN_SERVICE, OrderEvent.FORCE_STOP)).isEqualTo(OrderStatus.AFTER_SALE);
    }

    @Test
    void testConfirmPendingEdges() {
        assertThat(stateMachine.next(OrderStatus.CONFIRM_PENDING, OrderEvent.CONFIRM_START)).isEqualTo(OrderStatus.CONFIRM_PENDING);
        assertThat(stateMachine.next(OrderStatus.CONFIRM_PENDING, OrderEvent.CONFIRM_END)).isEqualTo(OrderStatus.COMPLETED);
        assertThat(stateMachine.next(OrderStatus.CONFIRM_PENDING, OrderEvent.CONFIRM_TIMEOUT)).isEqualTo(OrderStatus.COMPLETED);
        assertThat(stateMachine.next(OrderStatus.CONFIRM_PENDING, OrderEvent.CONFIRM_COMPLETE)).isEqualTo(OrderStatus.CONFIRM_PENDING);
        assertThat(stateMachine.next(OrderStatus.CONFIRM_PENDING, OrderEvent.REFUND_APPLY)).isEqualTo(OrderStatus.AFTER_SALE);
        assertThat(stateMachine.next(OrderStatus.CONFIRM_PENDING, OrderEvent.FORCE_STOP)).isEqualTo(OrderStatus.AFTER_SALE);
    }

    @Test
    void testCompletedEdges() {
        assertThat(stateMachine.next(OrderStatus.COMPLETED, OrderEvent.REVIEW)).isEqualTo(OrderStatus.COMPLETED);
        assertThat(stateMachine.next(OrderStatus.COMPLETED, OrderEvent.AUTO_REVIEW_TIMEOUT)).isEqualTo(OrderStatus.COMPLETED);
        assertThat(stateMachine.next(OrderStatus.COMPLETED, OrderEvent.TRIGGER_SETTLE)).isEqualTo(OrderStatus.SPLIT_PENDING);
        assertThat(stateMachine.next(OrderStatus.COMPLETED, OrderEvent.REFUND_APPLY)).isEqualTo(OrderStatus.AFTER_SALE);
    }

    @Test
    void testSplitPendingEdges() {
        assertThat(stateMachine.next(OrderStatus.SPLIT_PENDING, OrderEvent.SPLIT_SUCCESS)).isEqualTo(OrderStatus.SPLIT_DONE);
        assertThat(stateMachine.next(OrderStatus.SPLIT_PENDING, OrderEvent.REFUND_APPLY)).isEqualTo(OrderStatus.AFTER_SALE);
    }

    @Test
    void testAfterSaleEdges() {
        assertThat(stateMachine.next(OrderStatus.AFTER_SALE, OrderEvent.APPROVE_REFUND)).isEqualTo(OrderStatus.REFUNDING);
        assertThat(stateMachine.next(OrderStatus.AFTER_SALE, OrderEvent.REJECT_REFUND)).isEqualTo(OrderStatus.COMPLETED);
        assertThat(stateMachine.next(OrderStatus.AFTER_SALE, OrderEvent.PARTIAL_REFUND_SETTLE)).isEqualTo(OrderStatus.SPLIT_PENDING);
        assertThat(stateMachine.next(OrderStatus.AFTER_SALE, OrderEvent.REASSIGN_AFTER_COMPLAINT)).isEqualTo(OrderStatus.ASSIGNED);
    }

    @Test
    void testRefundingAndSplitDoneEdges() {
        assertThat(stateMachine.next(OrderStatus.REFUNDING, OrderEvent.REFUND_CALLBACK)).isEqualTo(OrderStatus.REFUNDED);
        assertThat(stateMachine.next(OrderStatus.SPLIT_DONE, OrderEvent.COMPLAINT_ROLLBACK)).isEqualTo(OrderStatus.AFTER_SALE);
    }

    // ==================== next() 未注册 / 终态 ====================

    @Test
    void testUnregisteredTransitionReturnsNull() {
        assertThat(stateMachine.next(OrderStatus.PAY_PENDING, OrderEvent.ASSIGN)).isNull();
        assertThat(stateMachine.next(OrderStatus.COMPLETED, OrderEvent.PAY_SUCCESS)).isNull();
        assertThat(stateMachine.next(OrderStatus.ARRIVED, OrderEvent.DEPART)).isNull();
        assertThat(stateMachine.next(OrderStatus.REFUNDING, OrderEvent.REVIEW)).isNull();
    }

    @Test
    void testTerminalStatesHaveNoOutgoing() {
        for (OrderEvent event : OrderEvent.values()) {
            assertThat(stateMachine.next(OrderStatus.REFUNDED, event)).isNull();
            assertThat(stateMachine.next(OrderStatus.CANCELED, event)).isNull();
        }
    }

    // ==================== fire() 行为校验 ====================

    @Test
    void testFireSuccess() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo("itxinfei20261117001");
        order.setStatus(OrderStatus.PAY_PENDING.getValue());
        when(orderMapper.findByNo("itxinfei20261117001")).thenReturn(order);
        when(orderMapper.casUpdateStatus(1L, OrderStatus.PAY_PENDING.getValue(), OrderStatus.ASSIGN_PENDING.getValue()))
                .thenReturn(1);

        Order result = stateMachine.fire("itxinfei20261117001", OrderEvent.PAY_SUCCESS,
                OperatorType.SYSTEM, 0L, "支付成功");

        assertThat(result.getStatus()).isEqualTo(OrderStatus.ASSIGN_PENDING.getValue());
        verify(logMapper).insert(any(OrderStatusLog.class));
    }

    @Test
    void testFireCasConflict() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo("itxinfei20261117001");
        order.setStatus(OrderStatus.ASSIGN_PENDING.getValue());
        when(orderMapper.findByNo("itxinfei20261117001")).thenReturn(order);
        when(orderMapper.casUpdateStatus(anyLong(), any(), any())).thenReturn(0);

        assertThatThrownBy(() -> stateMachine.fire("itxinfei20261117001", OrderEvent.ASSIGN,
                OperatorType.MERCHANT_DELEGATE, 10L, "指派"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("状态已变更");
    }

    @Test
    void testFireUnregisteredTransition() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo("itxinfei20261117001");
        order.setStatus(OrderStatus.REFUNDED.getValue());
        when(orderMapper.findByNo("itxinfei20261117001")).thenReturn(order);

        assertThatThrownBy(() -> stateMachine.fire("itxinfei20261117001", OrderEvent.PAY_SUCCESS,
                OperatorType.USER, 100L, "重复支付"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不允许操作");
    }

    @Test
    void testFireOrderNotFound() {
        when(orderMapper.findByNo(anyString())).thenReturn(null);

        assertThatThrownBy(() -> stateMachine.fire("itxinfei404", OrderEvent.PAY_SUCCESS,
                OperatorType.USER, 100L, "支付"))
                .isInstanceOf(BusinessException.class);
    }
}