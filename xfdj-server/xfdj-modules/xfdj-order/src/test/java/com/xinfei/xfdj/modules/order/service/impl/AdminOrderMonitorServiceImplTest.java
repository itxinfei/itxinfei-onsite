/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：运营端订单监控服务单测（08 §5.6；退款审核状态机/幂等/错误码 + 轨迹投影）。
 */
package com.xinfei.xfdj.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import tools.jackson.databind.ObjectMapper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.modules.order.dto.AdminFullTrackResp;
import com.xinfei.xfdj.modules.order.dto.RefundAuditReq;
import com.xinfei.xfdj.modules.order.entity.Order;
import com.xinfei.xfdj.modules.order.entity.OrderItem;
import com.xinfei.xfdj.modules.order.entity.OrderRefund;
import com.xinfei.xfdj.modules.order.entity.OrderStatusLog;
import com.xinfei.xfdj.modules.order.entity.OrderTrack;
import com.xinfei.xfdj.modules.order.enums.OperatorType;
import com.xinfei.xfdj.modules.order.enums.OrderEvent;
import com.xinfei.xfdj.modules.order.error.AdminOpsErrorCode;
import com.xinfei.xfdj.modules.order.error.OrderErrorCode;
import com.xinfei.xfdj.modules.order.mapper.OrderItemMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderRefundMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderStatusLogMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderTrackMapper;
import com.xinfei.xfdj.modules.order.statemachine.OrderStateMachine;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 运营端订单监控服务单测（08 §5.6；退款审核状态机/幂等/错误码 + 轨迹投影）。
 *
 * @author xfdj
 * @since 1.0.0
 */
class AdminOrderMonitorServiceImplTest {

    private OrderMapper orderMapper;
    private OrderItemMapper orderItemMapper;
    private OrderTrackMapper orderTrackMapper;
    private OrderStatusLogMapper orderStatusLogMapper;
    private OrderRefundMapper orderRefundMapper;
    private OrderStateMachine orderStateMachine;
    private AdminOrderMonitorServiceImpl service;

    /** MP Lambda 缓存初始化：纯单测不启动 Spring，LambdaWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, OrderItem.class);
        TableInfoHelper.initTableInfo(assistant, OrderTrack.class);
        TableInfoHelper.initTableInfo(assistant, OrderStatusLog.class);
        TableInfoHelper.initTableInfo(assistant, OrderRefund.class);
    }

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        orderItemMapper = mock(OrderItemMapper.class);
        orderTrackMapper = mock(OrderTrackMapper.class);
        orderStatusLogMapper = mock(OrderStatusLogMapper.class);
        orderRefundMapper = mock(OrderRefundMapper.class);
        orderStateMachine = mock(OrderStateMachine.class);
        service = new AdminOrderMonitorServiceImpl(orderMapper, orderItemMapper, orderTrackMapper,
                orderStatusLogMapper, orderRefundMapper, orderStateMachine, new ObjectMapper());
    }

    /** 正常：审核通过触发 APPROVE_REFUND（9→10），退款单 status→1、审核人落库。 */
    @Test
    void auditRefundApproveFiresApproveEventAndMarksStatus() {
        when(orderRefundMapper.selectById(100L)).thenReturn(refund(100L, "XF20261113001", 0));
        when(orderRefundMapper.update(any(), any())).thenReturn(1);

        service.auditRefund(100L, new RefundAuditReq(true, "材料齐全"), 9L);

        verify(orderStateMachine).fire("XF20261113001", OrderEvent.APPROVE_REFUND,
                OperatorType.ADMIN, 9L, "材料齐全");
        ArgumentCaptor<OrderRefund> captor = ArgumentCaptor.forClass(OrderRefund.class);
        verify(orderRefundMapper).update(captor.capture(), any());
        assertThat(captor.getValue().getStatus()).isEqualTo(1);
        assertThat(captor.getValue().getAuditUser()).isEqualTo("9");
    }

    /** 正常：驳回触发 REJECT_REFUND（9→7），退款单 status→4。 */
    @Test
    void auditRefundRejectFiresRejectEventAndMarksStatus() {
        when(orderRefundMapper.selectById(101L)).thenReturn(refund(101L, "XF20261113002", 0));
        when(orderRefundMapper.update(any(), any())).thenReturn(1);

        service.auditRefund(101L, new RefundAuditReq(false, "证据不足"), 9L);

        verify(orderStateMachine).fire("XF20261113002", OrderEvent.REJECT_REFUND,
                OperatorType.ADMIN, 9L, "证据不足");
        ArgumentCaptor<OrderRefund> captor = ArgumentCaptor.forClass(OrderRefund.class);
        verify(orderRefundMapper).update(captor.capture(), any());
        assertThat(captor.getValue().getStatus()).isEqualTo(4);
    }

    /** 异常：退款单不存在 → 40003，且不触发状态机。 */
    @Test
    void auditRefundNotFoundThrows40003() {
        when(orderRefundMapper.selectById(404L)).thenReturn(null);

        assertThatThrownBy(() -> service.auditRefund(404L, new RefundAuditReq(true, null), 9L))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode().getCode()).isEqualTo(40003));
        verify(orderStateMachine, never()).fire(any(), any(), any(), any(), any());
    }

    /** 异常：已处理退款单重复审核 → 40004（幂等），不触发状态机。 */
    @Test
    void auditRefundAlreadyHandledThrows40004() {
        when(orderRefundMapper.selectById(102L)).thenReturn(refund(102L, "XF20261113003", 1));

        assertThatThrownBy(() -> service.auditRefund(102L, new RefundAuditReq(true, null), 9L))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode().getCode()).isEqualTo(40004));
        verify(orderStateMachine, never()).fire(any(), any(), any(), any(), any());
    }

    /** 边界：CAS 更新受影响行数为 0（并发重复审核）→ 40002。 */
    @Test
    void auditRefundCasConflictThrows40002() {
        when(orderRefundMapper.selectById(103L)).thenReturn(refund(103L, "XF20261113004", 0));
        when(orderRefundMapper.update(any(), any())).thenReturn(0);

        assertThatThrownBy(() -> service.auditRefund(103L, new RefundAuditReq(true, null), 9L))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode().getCode()).isEqualTo(40002));
    }

    /** 正常：完整轨迹投影（轨迹点中文标签 + 状态变更留痕）。 */
    @Test
    void fullTrackMapsTracksAndStatusLogs() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo("XF20261113001");
        order.setStatus(5);
        when(orderMapper.findByNo("XF20261113001")).thenReturn(order);

        OrderTrack track = new OrderTrack();
        track.setEventType(1);
        when(orderTrackMapper.selectList(any())).thenReturn(List.of(track));

        OrderStatusLog log = new OrderStatusLog();
        log.setFromStatus(4);
        log.setToStatus(5);
        log.setEvent("start");
        log.setOperatorType(4);
        log.setOperatorId(9L);
        when(orderStatusLogMapper.selectList(any())).thenReturn(List.of(log));

        AdminFullTrackResp resp = service.fullTrack("XF20261113001");

        assertThat(resp.orderNo()).isEqualTo("XF20261113001");
        assertThat(resp.status()).isEqualTo(5);
        assertThat(resp.tracks()).hasSize(1);
        assertThat(resp.tracks().get(0).eventTypeLabel()).isEqualTo("出发");
        assertThat(resp.statusLogs()).hasSize(1);
        assertThat(resp.statusLogs().get(0).event()).isEqualTo("start");
        assertThat(resp.statusLogs().get(0).operatorId()).isEqualTo("9");
    }

    /** 异常：订单不存在 → 20033。 */
    @Test
    void detailNotFoundThrows20033() {
        when(orderMapper.findByNo("NOT_EXIST")).thenReturn(null);

        assertThatThrownBy(() -> service.detail("NOT_EXIST"))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode().getCode()).isEqualTo(20033));
    }

    /** 构造退款单（status 由用例指定）。 */
    private OrderRefund refund(Long id, String orderNo, int status) {
        OrderRefund refund = new OrderRefund();
        refund.setId(id);
        refund.setOrderNo(orderNo);
        refund.setRefundNo("RF" + id);
        refund.setRefundAmount(1000L);
        refund.setStatus(status);
        return refund;
    }

    /** 编译期锚定错误码枚举已注册（防止用例与主代码脱节）。 */
    @Test
    void errorCodesAreRegistered() {
        assertThat(AdminOpsErrorCode.REFUND_NOT_FOUND.getCode()).isEqualTo(40003);
        assertThat(OrderErrorCode.ORDER_NOT_FOUND.getCode()).isEqualTo(20033);
    }
}
