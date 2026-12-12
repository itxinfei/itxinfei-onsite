/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端订单监控服务单测（08 §5.6；退款审核状态机/幂等/错误码 + 轨迹投影）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import tools.jackson.databind.ObjectMapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.AdminDispatchStatsResp;
import com.itxinfei.onsite.modules.order.dto.AdminFullTrackResp;
import com.itxinfei.onsite.modules.order.dto.AdminOrderCancelReq;
import com.itxinfei.onsite.modules.order.dto.AdminOrderListResp;
import com.itxinfei.onsite.modules.order.dto.AdminOrderPoolResp;
import com.itxinfei.onsite.modules.order.dto.AdminRefundResp;
import com.itxinfei.onsite.modules.order.dto.GpsTrailPoint;
import com.itxinfei.onsite.modules.order.dto.GpsTrailResp;
import com.itxinfei.onsite.modules.order.dto.OrderDetailResp;
import com.itxinfei.onsite.modules.order.dto.RefundAuditReq;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderItem;
import com.itxinfei.onsite.modules.order.entity.OrderRefund;
import com.itxinfei.onsite.modules.order.entity.OrderStatusLog;
import com.itxinfei.onsite.modules.order.entity.OrderTrack;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.error.AdminOpsErrorCode;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderItemMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderRefundMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderStatusLogMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderTrackMapper;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 运营端订单监控服务单测（08 §5.6；退款审核状态机/幂等/错误码 + 轨迹投影）。
 *
 * @author itxinfei-onsite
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

    // ==================== list 订单列表 ====================

    private Order monitorOrder() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo("XF20261113009");
        order.setStatus(5);
        order.setUserId(100L);
        order.setTherapistId(300L);
        order.setMerchantId(10L);
        order.setPayAmount(9_000L);
        order.setAppointTime(LocalDateTime.now().plusHours(1));
        order.setCreatedAt(LocalDateTime.now());
        return order;
    }

    @Test
    void listProjectsPageWithKeywordAndStatus() {
        Page<Order> page = new Page<>(2, 10);
        page.setTotal(21);
        page.setRecords(List.of(monitorOrder()));
        when(orderMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<AdminOrderListResp> result = service.list(5, "XF", 2, 10);

        assertThat(result.getTotal()).isEqualTo(21);
        assertThat(result.getPageNum()).isEqualTo(2);
        assertThat(result.getPageSize()).isEqualTo(10);
        assertThat(result.getList()).hasSize(1);
        AdminOrderListResp item = result.getList().get(0);
        assertThat(item.orderNo()).isEqualTo("XF20261113009");
        assertThat(item.userId()).isEqualTo("100");
        assertThat(item.therapistId()).isEqualTo("300");
        assertThat(item.merchantId()).isEqualTo("10");
        assertThat(item.statusLabel()).isEqualTo("服务中");
        assertThat(item.payAmount()).isEqualTo("9000");
    }

    @Test
    void listHandlesNullStatusBlankKeywordAndNullIds() {
        Order order = monitorOrder();
        order.setUserId(null);
        order.setTherapistId(null);
        order.setMerchantId(null);
        Page<Order> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(order));
        when(orderMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<AdminOrderListResp> result = service.list(null, "  ", 1, 20);

        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).userId()).isNull();
        assertThat(result.getList().get(0).therapistId()).isNull();
        assertThat(result.getList().get(0).merchantId()).isNull();
    }

    @Test
    void listReturnsEmptyPage() {
        Page<Order> page = new Page<>(1, 10);
        page.setTotal(0);
        page.setRecords(List.of());
        when(orderMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<AdminOrderListResp> result = service.list(null, null, 1, 10);

        assertThat(result.getList()).isEmpty();
        assertThat(result.getTotal()).isZero();
    }

    // ==================== detail 详情脱敏 ====================

    @Test
    void detailMasksMobileInAddressSnapshot() {
        Order order = monitorOrder();
        order.setAddressSnapshot("{\"name\":\"张先生\",\"mobile\":\"13800001234\","
                + "\"address\":\"北京市朝阳区xx路1号\"}");
        when(orderMapper.findByNo("XF20261113009")).thenReturn(order);
        OrderItem item = new OrderItem();
        item.setServiceName("足疗");
        item.setDuration(60);
        when(orderItemMapper.selectOne(any())).thenReturn(item);

        OrderDetailResp resp = service.detail("XF20261113009");

        assertThat(resp.serviceName()).isEqualTo("足疗");
        assertThat(resp.duration()).isEqualTo(60);
        assertThat(resp.addressSnapshot()).contains("138****1234").doesNotContain("13800001234");
    }

    @Test
    void detailKeepsRawSnapshotWhenBlankNullOrInvalidOrShortMobile() {
        Order order = monitorOrder();
        order.setAddressSnapshot(null);
        when(orderMapper.findByNo("XF20261113009")).thenReturn(order);
        when(orderItemMapper.selectOne(any())).thenReturn(null);
        assertThat(service.detail("XF20261113009").addressSnapshot()).isNull();

        order.setAddressSnapshot("   ");
        assertThat(service.detail("XF20261113009").addressSnapshot()).isEqualTo("   ");

        order.setAddressSnapshot("not-json");
        assertThat(service.detail("XF20261113009").addressSnapshot()).isEqualTo("not-json");

        order.setAddressSnapshot("{\"mobile\":\"123\"}"); // 短号不脱敏
        assertThat(service.detail("XF20261113009").addressSnapshot()).contains("123");
    }

    @Test
    void detailHandlesMissingItemAndNullReferenceIds() {
        Order order = monitorOrder();
        order.setServiceId(null);
        order.setTherapistId(null);
        order.setMerchantId(null);
        when(orderMapper.findByNo("XF20261113009")).thenReturn(order);
        when(orderItemMapper.selectOne(any())).thenReturn(null);

        OrderDetailResp resp = service.detail("XF20261113009");

        assertThat(resp.serviceName()).isNull();
        assertThat(resp.duration()).isNull();
        assertThat(resp.serviceId()).isNull();
        assertThat(resp.therapistId()).isNull();
        assertThat(resp.merchantId()).isNull();
    }

    // ==================== fullTrack 轨迹 ====================

    @Test
    void fullTrackMapsAllEventLabelsAndNullOperator() {
        Order order = monitorOrder();
        when(orderMapper.findByNo("XF20261113009")).thenReturn(order);
        List<OrderTrack> tracks = List.of(
                track(1L, 0), track(2L, 1), track(3L, 2), track(4L, 3),
                track(5L, 4), track(6L, 5), track(7L, 9), track(8L, 7), track(9L, null));
        when(orderTrackMapper.selectList(any())).thenReturn(tracks);
        OrderStatusLog log = new OrderStatusLog();
        log.setFromStatus(5);
        log.setToStatus(6);
        log.setEvent("complete");
        log.setOperatorType(3);
        log.setOperatorId(null); // 空操作人
        log.setReason("服务完成");
        when(orderStatusLogMapper.selectList(any())).thenReturn(List.of(log));

        AdminFullTrackResp resp = service.fullTrack("XF20261113009");

        assertThat(resp.tracks()).hasSize(9);
        assertThat(resp.tracks().get(0).eventTypeLabel()).isEqualTo("已接单");
        assertThat(resp.tracks().get(1).eventTypeLabel()).isEqualTo("出发");
        assertThat(resp.tracks().get(2).eventTypeLabel()).isEqualTo("到达");
        assertThat(resp.tracks().get(3).eventTypeLabel()).isEqualTo("开始");
        assertThat(resp.tracks().get(4).eventTypeLabel()).isEqualTo("结束");
        assertThat(resp.tracks().get(5).eventTypeLabel()).isEqualTo("异常上报");
        assertThat(resp.tracks().get(6).eventTypeLabel()).isEqualTo("报警态");
        assertThat(resp.tracks().get(7).eventTypeLabel()).isEqualTo("未知事件");
        assertThat(resp.tracks().get(8).eventTypeLabel()).isNull();
        assertThat(resp.statusLogs().get(0).operatorId()).isNull();
        assertThat(resp.statusLogs().get(0).reason()).isEqualTo("服务完成");
    }

    private OrderTrack track(Long id, Integer eventType) {
        OrderTrack t = new OrderTrack();
        t.setId(id);
        t.setOrderId(1L);
        t.setEventType(eventType);
        t.setCreatedAt(LocalDateTime.now());
        return t;
    }

    // ==================== gpsTrail GPS 回放 ====================

    private OrderTrack gpsPoint(Long id, String lng, String lat, LocalDateTime createdAt) {
        OrderTrack t = new OrderTrack();
        t.setId(id);
        t.setOrderId(1L);
        t.setEventType(1);
        t.setLongitude(new BigDecimal(lng));
        t.setLatitude(new BigDecimal(lat));
        t.setCreatedAt(createdAt);
        return t;
    }

    @Test
    void gpsTrailComputesDistanceSpeedAndAppliesTimeWindow() {
        Order order = monitorOrder();
        when(orderMapper.findByNo("XF20261113009")).thenReturn(order);
        LocalDateTime first = LocalDateTime.now().minusMinutes(10);
        LocalDateTime second = LocalDateTime.now().minusMinutes(5);
        when(orderTrackMapper.selectList(any())).thenReturn(List.of(
                gpsPoint(1L, "116.481028", "39.989643", first),
                gpsPoint(2L, "116.490000", "39.995000", second)));

        GpsTrailResp resp = service.gpsTrail("XF20261113009",
                LocalDateTime.now().minusHours(1), LocalDateTime.now());

        assertThat(resp.points()).hasSize(2);
        assertThat(resp.points().get(0).speedKmh()).isEqualByComparingTo("0.00");
        assertThat(resp.points().get(0).distanceFromPrevKm()).isEqualByComparingTo("0.000");
        assertThat(resp.points().get(1).speedKmh()).isPositive();
        assertThat(resp.points().get(1).distanceFromPrevKm()).isPositive();
        assertThat(resp.totalDistanceKm()).isPositive();
        assertThat(resp.pointCount()).isEqualTo(2);
    }

    @Test
    void gpsTrailSinglePointHasZeroMetrics() {
        Order order = monitorOrder();
        when(orderMapper.findByNo("XF20261113009")).thenReturn(order);
        when(orderTrackMapper.selectList(any()))
                .thenReturn(List.of(gpsPoint(1L, "116.48", "39.99", LocalDateTime.now())));

        GpsTrailResp resp = service.gpsTrail("XF20261113009", null, null);

        assertThat(resp.points()).hasSize(1);
        assertThat(resp.points().get(0).speedKmh()).isEqualByComparingTo("0.00");
        assertThat(resp.points().get(0).distanceFromPrevKm()).isEqualByComparingTo("0.000");
        assertThat(resp.totalDistanceKm()).isEqualByComparingTo("0.000");
    }

    @Test
    void gpsTrailReturnsEmptyWhenNoPoints() {
        Order order = monitorOrder();
        when(orderMapper.findByNo("XF20261113009")).thenReturn(order);
        when(orderTrackMapper.selectList(any())).thenReturn(List.of());

        GpsTrailResp resp = service.gpsTrail("XF20261113009", null, null);

        assertThat(resp.points()).isEmpty();
        assertThat(resp.pointCount()).isZero();
        assertThat(resp.totalDistanceKm()).isEqualByComparingTo("0.000");
    }

    // ==================== refundList 退款审核列表 ====================

    @Test
    void refundListProjectsRecordsWithStatusFilter() {
        OrderRefund r = refund(100L, "XF20261113001", 0);
        Page<OrderRefund> page = new Page<>(1, 10);
        page.setTotal(1);
        page.setRecords(List.of(r));
        when(orderRefundMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<AdminRefundResp> result = service.refundList(0, 1, 10);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
        AdminRefundResp item = result.getList().get(0);
        assertThat(item.id()).isEqualTo("100");
        assertThat(item.orderNo()).isEqualTo("XF20261113001");
        assertThat(item.refundNo()).isEqualTo("RF100");
        assertThat(item.refundAmount()).isEqualTo("1000");
        assertThat(item.status()).isZero();
        assertThat(item.auditUser()).isNull();
    }

    @Test
    void refundListHandlesNullStatus() {
        Page<OrderRefund> page = new Page<>(1, 10);
        page.setTotal(0);
        page.setRecords(List.of());
        when(orderRefundMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<AdminRefundResp> result = service.refundList(null, 1, 10);

        assertThat(result.getList()).isEmpty();
    }

    // ==================== pool 待派单池 ====================

    @Test
    void poolProjectsMaskedOrdersAndHandlesMissingItem() {
        Order order = monitorOrder();
        order.setStatus(1);
        order.setAddressSnapshot("{\"address\":\"北京市朝阳区xx路1号\",\"mobile\":\"13800001234\"}");
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(orderItemMapper.selectOne(any())).thenReturn(null);

        List<AdminOrderPoolResp> list = service.pool();

        assertThat(list).hasSize(1);
        assertThat(list.get(0).orderNo()).isEqualTo("XF20261113009");
        assertThat(list.get(0).serviceName()).isNull();
        assertThat(list.get(0).payAmount()).isEqualTo("9000");
        assertThat(list.get(0).addressSnapshot()).contains("138****1234");
    }

    @Test
    void poolReturnsEmptyWhenNoPendingOrders() {
        when(orderMapper.selectList(any())).thenReturn(List.of());

        assertThat(service.pool()).isEmpty();
    }

    // ==================== forceCancel 强制取消 ====================

    @Test
    void forceCancelRejectsMissingOrder() {
        when(orderMapper.findByNo("NOT_EXIST")).thenReturn(null);

        assertThatThrownBy(() -> service.forceCancel("NOT_EXIST",
                new AdminOrderCancelReq("违规"), 9L))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode().getCode()).isEqualTo(20033));
    }

    @Test
    void forceCancelUnpaidOrderReturnsZeroRefund() {
        Order order = monitorOrder();
        order.setStatus(0);
        when(orderMapper.findByNo("XF20261113009")).thenReturn(order);

        String refund = service.forceCancel("XF20261113009",
                new AdminOrderCancelReq("违规下单"), 9L);

        assertThat(refund).isEqualTo("0");
        verify(orderStateMachine).fire("XF20261113009", OrderEvent.ADMIN_CANCEL,
                OperatorType.ADMIN, 9L, "运营强制取消：违规下单");
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).updateById(captor.capture());
        assertThat(captor.getValue().getCancelReason()).isEqualTo("运营强制取消：违规下单");
        assertThat(captor.getValue().getCancelUser()).isEqualTo(OperatorType.ADMIN.getValue());
    }

    @Test
    void forceCancelPaidOrderReturnsPayAmount() {
        Order order = monitorOrder();
        order.setStatus(2);
        when(orderMapper.findByNo("XF20261113009")).thenReturn(order);

        String refund = service.forceCancel("XF20261113009",
                new AdminOrderCancelReq("客诉"), 9L);

        assertThat(refund).isEqualTo("9000");
    }

    // ==================== dispatchStats 派单统计 ====================

    @Test
    void dispatchStatsAveragesWaitMinutesForPendingOrders() {
        Order pending = monitorOrder();
        pending.setStatus(1);
        pending.setCreatedAt(LocalDateTime.now().minusMinutes(30));
        when(orderMapper.selectCount(any())).thenReturn(1L, 2L, 3L);
        when(orderMapper.selectList(any())).thenReturn(List.of(pending));

        AdminDispatchStatsResp resp = service.dispatchStats();

        assertThat(resp.pendingDispatchCount()).isEqualTo(1);
        assertThat(resp.todayNewOrderCount()).isEqualTo(2);
        assertThat(resp.todayDispatchedCount()).isEqualTo(3);
        assertThat(resp.avgWaitMinutes()).isEqualTo(30L);
    }

    @Test
    void dispatchStatsReturnsZeroWaitWhenPoolEmpty() {
        when(orderMapper.selectCount(any())).thenReturn(0L, 0L, 0L);
        when(orderMapper.selectList(any())).thenReturn(List.of());

        AdminDispatchStatsResp resp = service.dispatchStats();

        assertThat(resp.pendingDispatchCount()).isZero();
        assertThat(resp.avgWaitMinutes()).isZero();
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
