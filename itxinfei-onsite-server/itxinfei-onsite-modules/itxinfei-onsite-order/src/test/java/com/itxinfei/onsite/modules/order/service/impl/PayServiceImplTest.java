/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：支付服务单测（08 §2.6 / §6.1，M1 Mock 通道）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.order.dto.MockPayResp;
import com.itxinfei.onsite.modules.order.dto.PayCallbackMockReq;
import com.itxinfei.onsite.modules.order.dto.PayStatusResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;

import org.apache.ibatis.builder.MapperBuilderAssistant;

/**
 * 支付服务单测（08 §2.6 / §6.1，M1 Mock 通道）。
 *
 * <p>覆盖：mockPay 收银台参数生成、onPayCallback 幂等/金额比对/CAS 抢占/状态推进、getPayStatus 状态推导。
 *
 * @author itxinfei（心飞为你飞）
 * @since 1.0.0
 */
class PayServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long USER_B = 200L;
    private static final String ORDER_NO = "itxinfei20261114002";

    private OrderMapper orderMapper;
    private OrderStateMachine stateMachine;
    private PayServiceImpl service;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        stateMachine = mock(OrderStateMachine.class);
        service = new PayServiceImpl(orderMapper, stateMachine);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    private Order payPendingOrder(Long userId) {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo(ORDER_NO);
        order.setUserId(userId);
        order.setStatus(OrderStatus.PAY_PENDING.getValue());
        order.setPayAmount(12800L);
        return order;
    }

    // ==================== mockPay ====================

    @Test
    void mockPayReturnsCashierParams() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(payPendingOrder(USER_A));
        MockPayResp resp = service.mockPay(USER_A, ORDER_NO);
        assertThat(resp.payNo()).startsWith("MOCK-");
        assertThat(resp.payUrl()).contains(ORDER_NO).contains("amount=12800");
    }

    @Test
    void mockPayRejectsMissingOrder() {
        when(orderMapper.findByNo(anyString())).thenReturn(null);
        assertThatThrownBy(() -> service.mockPay(USER_A, "not-exist"))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    @Test
    void mockPayRejectsForeignOrder() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(payPendingOrder(USER_B));
        assertThatThrownBy(() -> service.mockPay(USER_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    @Test
    void mockPayRejectsDuplicatePay() {
        Order paid = payPendingOrder(USER_A);
        paid.setStatus(OrderStatus.ASSIGN_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(paid);
        assertThatThrownBy(() -> service.mockPay(USER_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.DUPLICATE_PAY));
    }

    // ==================== onPayCallback ====================

    @Test
    void callbackFiresPaySuccessWhenValid() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(payPendingOrder(USER_A));
        when(orderMapper.update(any(), any())).thenReturn(1);

        service.onPayCallback(new PayCallbackMockReq(ORDER_NO, "MOCK-abc", 12800L));

        verify(stateMachine).fire(eq(ORDER_NO), eq(OrderEvent.PAY_SUCCESS),
                eq(OperatorType.SYSTEM), eq(null), eq(null));
    }

    @Test
    void callbackIdempotentWhenAlreadyPaid() {
        Order paid = payPendingOrder(USER_A);
        paid.setStatus(OrderStatus.ASSIGN_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(paid);

        service.onPayCallback(new PayCallbackMockReq(ORDER_NO, "MOCK-abc", 12800L));

        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), any());
    }

    @Test
    void callbackRejectsAmountMismatch() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(payPendingOrder(USER_A));
        assertThatThrownBy(() -> service.onPayCallback(
                new PayCallbackMockReq(ORDER_NO, "MOCK-abc", 999L)))
                .isInstanceOf(ParamException.class);
        verify(orderMapper, never()).update(any(), any());
    }

    @Test
    void callbackIdempotentOnCasConflict() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(payPendingOrder(USER_A));
        when(orderMapper.update(any(), any())).thenReturn(0); // CAS 抢占失败

        service.onPayCallback(new PayCallbackMockReq(ORDER_NO, "MOCK-abc", 12800L));

        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), any());
    }

    @Test
    void callbackRejectsMissingOrder() {
        when(orderMapper.findByNo(anyString())).thenReturn(null);
        assertThatThrownBy(() -> service.onPayCallback(
                new PayCallbackMockReq("not-exist", "MOCK-abc", 12800L)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    // ==================== getPayStatus ====================

    @Test
    void payStatusDerivesPaid() {
        Order paid = payPendingOrder(USER_A);
        paid.setStatus(OrderStatus.ASSIGN_PENDING.getValue());
        paid.setPayTime(LocalDateTime.of(2026, 11, 14, 10, 30, 0));
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(paid);

        PayStatusResp resp = service.getPayStatus(USER_A, ORDER_NO);
        assertThat(resp.payStatus()).isEqualTo("PAID");
        assertThat(resp.payTime()).isEqualTo("2026-11-14 10:30:00");
    }

    @Test
    void payStatusDerivesUnpaid() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(payPendingOrder(USER_A));
        PayStatusResp resp = service.getPayStatus(USER_A, ORDER_NO);
        assertThat(resp.payStatus()).isEqualTo("UNPAID");
        assertThat(resp.payTime()).isNull();
    }

    @Test
    void payStatusRejectsForeignOrder() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(payPendingOrder(USER_B));
        assertThatThrownBy(() -> service.getPayStatus(USER_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }
}