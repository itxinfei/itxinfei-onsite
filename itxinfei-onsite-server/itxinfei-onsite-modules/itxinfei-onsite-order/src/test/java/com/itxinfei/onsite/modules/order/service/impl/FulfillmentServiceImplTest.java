/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：履约越权防护单测（11 Week5 行 131 场景 3：用户不可查他单轨迹 / 技师不可操作他单履约）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.order.dto.ExtendReq;
import com.itxinfei.onsite.modules.order.dto.ExtendResp;
import com.itxinfei.onsite.modules.order.dto.OrderTrackResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderItem;
import com.itxinfei.onsite.modules.order.entity.OrderTrack;
import com.itxinfei.onsite.modules.order.entity.PayRecord;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderItemMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderTrackMapper;
import com.itxinfei.onsite.modules.order.mapper.PayRecordMapper;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.starter.satoken.TherapistContext;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

/**
 * 履约越权防护单测（11 Week5 行 131 场景 3：用户不可查他单轨迹 / 技师不可操作他单履约）。
 *
 * <p>核心断言：
 * <ul>
 *   <li>requireUserOrder：用户 A 查用户 B 订单轨迹 → ORDER_NOT_FOUND(20033)</li>
 *   <li>requireTherapistOrder：技师 A 操作技师 B 订单 / 未派单订单 → ORDER_NOT_FOUND(20033)</li>
 * </ul>
 *
 * @author itxinfei（心飞为你飞）
 * @since 1.0.0
 */
class FulfillmentServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long USER_B = 200L;
    private static final Long THERAPIST_A = 300L;
    private static final Long THERAPIST_B = 400L;
    private static final String ORDER_NO = "itxinfei20261114002";
    private static final String AUTO_COMPLETE_SECONDS_KEY = "order.seconds_to_auto_complete";
    private static final int DEFAULT_AUTO_COMPLETE_SECONDS = 86_400;

    private OrderMapper orderMapper;
    private OrderItemMapper orderItemMapper;
    private OrderTrackMapper trackMapper;
    private PayRecordMapper payRecordMapper;
    private OrderStateMachine stateMachine;
    private TherapistContext therapistContext;
    private ConfigService configService;
    private PlatformTransactionManager transactionManager;
    private FulfillmentServiceImpl service;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        orderItemMapper = mock(OrderItemMapper.class);
        trackMapper = mock(OrderTrackMapper.class);
        payRecordMapper = mock(PayRecordMapper.class);
        stateMachine = mock(OrderStateMachine.class);
        therapistContext = mock(TherapistContext.class);
        configService = mock(ConfigService.class);
        transactionManager = mock(PlatformTransactionManager.class);
        when(transactionManager.getTransaction(any())).thenAnswer(invocation -> new SimpleTransactionStatus());
        when(orderMapper.updateById(any(Order.class))).thenReturn(1);
        service = new FulfillmentServiceImpl(
                orderMapper,
                orderItemMapper,
                trackMapper,
                payRecordMapper,
                stateMachine,
                mock(TherapistApi.class),
                therapistContext,
                configService,
                transactionManager);
    }

    /** MP Lambda 缓存初始化：纯单测不启动 Spring，LambdaWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, OrderTrack.class);
        TableInfoHelper.initTableInfo(assistant, OrderItem.class);
        TableInfoHelper.initTableInfo(assistant, PayRecord.class);
    }

    private Order orderOf(Long userId, Long therapistId) {
        Order order = new Order();
        order.setId(2L);
        order.setOrderNo(ORDER_NO);
        order.setUserId(userId);
        order.setTherapistId(therapistId);
        order.setStatus(6);
        return order;
    }

    @Test
    void trackForUserRejectsForeignOrder() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(orderOf(USER_B, THERAPIST_A));
        assertThatThrownBy(() -> service.trackForUser(USER_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
        // 越权时不应继续查轨迹
        verify(trackMapper, never()).selectList(any());
    }

    @Test
    void trackForUserRejectsMissingOrder() {
        when(orderMapper.findByNo(anyString())).thenReturn(null);
        assertThatThrownBy(() -> service.trackForUser(USER_A, "not-exist"))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    @Test
    void trackForUserAllowsOwnOrder() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(orderOf(USER_A, null));
        when(trackMapper.selectList(any())).thenReturn(List.of());
        OrderTrackResp resp = service.trackForUser(USER_A, ORDER_NO);
        assertThat(resp.orderNo()).isEqualTo(ORDER_NO);
        assertThat(resp.tracks()).isEmpty();
    }

    @Test
    void departRejectsForeignTherapist() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(orderOf(USER_A, THERAPIST_A));
        assertThatThrownBy(() -> service.depart(THERAPIST_B, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
        // 越权时不应驱动状态机
        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), anyString());
    }

    @Test
    void departRejectsUnassignedOrder() {
        // 未派单订单（therapistId=null）：任何技师均不可操作
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(orderOf(USER_A, null));
        assertThatThrownBy(() -> service.depart(THERAPIST_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    // ==================== confirmEndAsTherapist 技师端代验收（08 §3.5 G9 透传） ====================

    @Test
    void confirmEndAsTherapistCompletesWhenConfirmStarted() {
        Order order = orderOf(USER_A, THERAPIST_A);
        order.setConfirmStatus(1);
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);

        service.confirmEndAsTherapist(THERAPIST_A, ORDER_NO);

        // confirm_status=1：直接推进 CONFIRM_END，无需补发 CONFIRM_START
        verify(stateMachine).fire(eq(ORDER_NO), eq(OrderEvent.CONFIRM_END),
                eq(OperatorType.THERAPIST), eq(THERAPIST_A), anyString());
        verify(stateMachine, never()).fire(eq(ORDER_NO), eq(OrderEvent.CONFIRM_START),
                any(), any(), anyString());
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).updateById(captor.capture());
        assertThat(captor.getValue().getConfirmStatus()).isEqualTo(2);
    }

    @Test
    void confirmEndAsTherapistAutoFillsConfirmStartWhenZero() {
        Order order = orderOf(USER_A, THERAPIST_A);
        order.setConfirmStatus(0);
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);

        service.confirmEndAsTherapist(THERAPIST_A, ORDER_NO);

        // 幂等兜底：confirm_status=0 先补发 CONFIRM_START，再 CONFIRM_END
        verify(stateMachine).fire(eq(ORDER_NO), eq(OrderEvent.CONFIRM_START),
                eq(OperatorType.THERAPIST), eq(THERAPIST_A), anyString());
        verify(stateMachine).fire(eq(ORDER_NO), eq(OrderEvent.CONFIRM_END),
                eq(OperatorType.THERAPIST), eq(THERAPIST_A), anyString());
    }

    @Test
    void confirmEndAsTherapistIdempotentWhenAlreadyConfirmed() {
        Order order = orderOf(USER_A, THERAPIST_A);
        order.setConfirmStatus(2);
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);

        service.confirmEndAsTherapist(THERAPIST_A, ORDER_NO);

        // 已验收：幂等返回，不驱动状态机、不回写
        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), anyString());
        verify(orderMapper, never()).updateById(any(Order.class));
    }

    @Test
    void confirmEndAsTherapistRejectsForeignOrder() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(orderOf(USER_A, THERAPIST_B));
        assertThatThrownBy(() -> service.confirmEndAsTherapist(THERAPIST_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), any());
    }

    // ==================== G9 自动完成超时参数化（35 #3） ====================

    @Test
    void autoConfirmTimeoutUsesDefault86400Seconds() {
        when(orderMapper.selectList(any())).thenReturn(List.of());

        assertTimeoutThreshold(DEFAULT_AUTO_COMPLETE_SECONDS);
        verifyNoInteractions(stateMachine);
    }

    @Test
    void autoConfirmTimeoutUsesConfiguredSecondsAndFulfillTime() {
        Order order = orderOf(USER_A, THERAPIST_A);
        when(configService.getInt(AUTO_COMPLETE_SECONDS_KEY, DEFAULT_AUTO_COMPLETE_SECONDS)).thenReturn(3_600);
        when(orderMapper.selectList(any())).thenReturn(List.of(order));

        assertTimeoutThreshold(3_600);

        verify(stateMachine).fire(eq(ORDER_NO), eq(OrderEvent.CONFIRM_TIMEOUT),
                eq(OperatorType.SYSTEM), eq(0L), anyString());
        ArgumentCaptor<Order> updateCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).updateById(updateCaptor.capture());
        assertThat(updateCaptor.getValue().getConfirmStatus()).isEqualTo(3);
        assertThat(updateCaptor.getValue().getCompleteTime()).isNotNull();
    }

    @Test
    void autoConfirmTimeoutRollsBackFailedOrderAndContinuesNextOrder() {
        when(configService.getInt(AUTO_COMPLETE_SECONDS_KEY, DEFAULT_AUTO_COMPLETE_SECONDS)).thenReturn(3_600);
        Order failed = orderOf(USER_A, THERAPIST_A);
        failed.setId(3L);
        failed.setOrderNo("itxinfei20261124003");
        Order succeeded = orderOf(USER_A, THERAPIST_B);
        succeeded.setId(4L);
        succeeded.setOrderNo("itxinfei20261124004");
        when(orderMapper.selectList(any())).thenReturn(List.of(failed, succeeded));
        when(orderMapper.updateById(any(Order.class))).thenAnswer(invocation -> {
            Order update = invocation.getArgument(0);
            if (failed.getId().equals(update.getId())) {
                throw new IllegalStateException("子态回写失败");
            }
            return 1;
        });

        assertThat(service.autoConfirmTimeout()).isEqualTo(1);

        verify(transactionManager, times(2)).getTransaction(any());
        verify(transactionManager).rollback(any(TransactionStatus.class));
        verify(transactionManager).commit(any(TransactionStatus.class));
        verify(stateMachine).fire(eq(failed.getOrderNo()), eq(OrderEvent.CONFIRM_TIMEOUT),
                eq(OperatorType.SYSTEM), eq(0L), anyString());
        verify(stateMachine).fire(eq(succeeded.getOrderNo()), eq(OrderEvent.CONFIRM_TIMEOUT),
                eq(OperatorType.SYSTEM), eq(0L), anyString());
    }

    @Test
    void autoConfirmTimeoutRollsBackWhenSubstateUpdateAffectsNoRows() {
        when(configService.getInt(AUTO_COMPLETE_SECONDS_KEY, DEFAULT_AUTO_COMPLETE_SECONDS)).thenReturn(3_600);
        when(orderMapper.selectList(any())).thenReturn(List.of(orderOf(USER_A, THERAPIST_A)));
        when(orderMapper.updateById(any(Order.class))).thenReturn(0);

        assertThat(service.autoConfirmTimeout()).isZero();

        verify(transactionManager).rollback(any(TransactionStatus.class));
        verify(transactionManager, never()).commit(any(TransactionStatus.class));
    }

    @Test
    void autoConfirmTimeoutDisabledWhenConfiguredZero() {
        when(configService.getInt(AUTO_COMPLETE_SECONDS_KEY, DEFAULT_AUTO_COMPLETE_SECONDS)).thenReturn(0);

        assertThat(service.autoConfirmTimeout()).isZero();

        verify(configService).getInt(AUTO_COMPLETE_SECONDS_KEY, DEFAULT_AUTO_COMPLETE_SECONDS);
        verifyNoInteractions(orderMapper, stateMachine);
    }

    @SuppressWarnings("unchecked")
    private void assertTimeoutThreshold(int configuredSeconds) {
        when(configService.getInt(AUTO_COMPLETE_SECONDS_KEY, DEFAULT_AUTO_COMPLETE_SECONDS))
                .thenReturn(configuredSeconds);
        LocalDateTime before = LocalDateTime.now();

        service.autoConfirmTimeout();

        LocalDateTime after = LocalDateTime.now();
        verify(configService).getInt(AUTO_COMPLETE_SECONDS_KEY, DEFAULT_AUTO_COMPLETE_SECONDS);
        ArgumentCaptor<Wrapper<Order>> queryCaptor = ArgumentCaptor.forClass(Wrapper.class);
        verify(orderMapper).selectList(queryCaptor.capture());
        AbstractWrapper<Order, ?, ?> query = (AbstractWrapper<Order, ?, ?>) queryCaptor.getValue();
        assertThat(query.getSqlSegment())
                .contains("status")
                .contains("fulfill_time")
                .contains("confirm_status")
                .doesNotContain("confirm_start_time");
        assertThat(query.getParamNameValuePairs())
                .containsValue(6)
                .containsValue(0)
                .containsValue(1);
        LocalDateTime threshold = query.getParamNameValuePairs().values().stream()
                .filter(LocalDateTime.class::isInstance)
                .map(LocalDateTime.class::cast)
                .findFirst()
                .orElseThrow();
        assertThat(threshold).isBetween(
                before.minusSeconds(configuredSeconds),
                after.minusSeconds(configuredSeconds));
    }

    // ==================== extend 技师发起加钟（08 §3.5） ====================

    /** 差价折算基准：单价 10000 分 / 60 分钟。 */
    private OrderItem baseItem(Long orderId) {
        OrderItem base = new OrderItem();
        base.setId(10L);
        base.setOrderId(orderId);
        base.setServiceId(99L);
        base.setDuration(60);
        base.setPrice(10000L);
        return base;
    }

    @Test
    void extendCreatesPayRecordAndReturnsResp() {
        Order order = orderOf(USER_A, THERAPIST_A);
        order.setStatus(OrderStatus.IN_SERVICE.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(orderItemMapper.selectOne(any())).thenReturn(baseItem(order.getId()));
        when(payRecordMapper.selectCount(any())).thenReturn(0L);

        // 加钟 30 分钟：10000 × 30 / 60 = 5000 分
        ExtendResp resp = service.extend(THERAPIST_A, ORDER_NO, new ExtendReq(30));

        assertThat(resp.orderNo()).isEqualTo(ORDER_NO);
        assertThat(resp.addMinutes()).isEqualTo(30);
        assertThat(resp.amount()).isEqualTo("5000");
        verify(stateMachine).fire(eq(ORDER_NO), eq(OrderEvent.EXTEND),
                eq(OperatorType.THERAPIST), eq(THERAPIST_A), anyString());
        ArgumentCaptor<PayRecord> captor = ArgumentCaptor.forClass(PayRecord.class);
        verify(payRecordMapper).insert(captor.capture());
        PayRecord record = captor.getValue();
        assertThat(record.getPayNo()).startsWith("EX");
        assertThat(record.getOrderNo()).isEqualTo(ORDER_NO);
        assertThat(record.getPayAmount()).isEqualTo(5000L);
        assertThat(record.getPayStatus()).isEqualTo(0);
        assertThat(record.getThirdCallback()).contains("30");
    }

    @Test
    void extendRejectsMerchantDelegate() {
        // 05 §7 第 7 批⑯：商户代操作不在加钟授权范围
        when(therapistContext.isMerchantDelegate()).thenReturn(true);
        assertThatThrownBy(() -> service.extend(THERAPIST_A, ORDER_NO, new ExtendReq(30)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("商户代操作");
        verify(orderMapper, never()).findByNo(anyString());
    }

    @Test
    void extendRejectsNonMultipleOf15() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(orderOf(USER_A, THERAPIST_A));
        assertThatThrownBy(() -> service.extend(THERAPIST_A, ORDER_NO, new ExtendReq(20)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("15 分钟的整数倍");
        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), anyString());
    }

    @Test
    void extendRejectsNonServiceOrder() {
        Order order = orderOf(USER_A, THERAPIST_A);
        order.setStatus(OrderStatus.COMPLETED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        assertThatThrownBy(() -> service.extend(THERAPIST_A, ORDER_NO, new ExtendReq(30)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_STATUS_INVALID));
        verify(payRecordMapper, never()).insert(any(PayRecord.class));
    }

    @Test
    void extendRejectsWhenPendingPayRecordExists() {
        Order order = orderOf(USER_A, THERAPIST_A);
        order.setStatus(OrderStatus.IN_SERVICE.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(orderItemMapper.selectOne(any())).thenReturn(baseItem(order.getId()));
        when(payRecordMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> service.extend(THERAPIST_A, ORDER_NO, new ExtendReq(30)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("待用户确认");
        verify(payRecordMapper, never()).insert(any(PayRecord.class));
    }

    @Test
    void extendRejectsWhenNoBaseItem() {
        Order order = orderOf(USER_A, THERAPIST_A);
        order.setStatus(OrderStatus.IN_SERVICE.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(orderItemMapper.selectOne(any())).thenReturn(null);

        assertThatThrownBy(() -> service.extend(THERAPIST_A, ORDER_NO, new ExtendReq(30)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("服务时长/价格");
    }

    @Test
    void extendRejectsForeignTherapist() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(orderOf(USER_A, THERAPIST_B));
        assertThatThrownBy(() -> service.extend(THERAPIST_A, ORDER_NO, new ExtendReq(30)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    // ==================== extendConfirm 用户确认加钟补差价（08 §2.5） ====================

    @Test
    void extendConfirmPaysPendingAndInsertsItem() {
        Order order = orderOf(USER_A, THERAPIST_A);
        order.setPayAmount(10000L);
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);

        PayRecord pending = new PayRecord();
        pending.setId(7L);
        pending.setPayNo("EX-abc");
        pending.setOrderNo(ORDER_NO);
        pending.setPayAmount(5000L);
        pending.setPayStatus(0);
        pending.setThirdCallback("{\"extendMinutes\":30}");
        when(payRecordMapper.selectOne(any())).thenReturn(pending);

        OrderItem base = new OrderItem();
        base.setServiceId(99L);
        when(orderItemMapper.selectOne(any())).thenReturn(base);

        service.extendConfirm(USER_A, ORDER_NO);

        verify(stateMachine).fire(eq(ORDER_NO), eq(OrderEvent.EXTEND_CONFIRM),
                eq(OperatorType.USER), eq(USER_A), anyString());
        // 加钟明细落库（45 T4：order_item 承载）
        ArgumentCaptor<OrderItem> itemCaptor = ArgumentCaptor.forClass(OrderItem.class);
        verify(orderItemMapper).insert(itemCaptor.capture());
        OrderItem extendItem = itemCaptor.getValue();
        assertThat(extendItem.getServiceName()).isEqualTo("加钟 +30min");
        assertThat(extendItem.getDuration()).isEqualTo(30);
        assertThat(extendItem.getPrice()).isEqualTo(5000L);
        // 补差价单置为已支付（M1 Mock 通道）
        ArgumentCaptor<PayRecord> payCaptor = ArgumentCaptor.forClass(PayRecord.class);
        verify(payRecordMapper).updateById(payCaptor.capture());
        assertThat(payCaptor.getValue().getPayStatus()).isEqualTo(2);
        assertThat(payCaptor.getValue().getThirdPayNo()).startsWith("MOCK-");
        // 订单实付累加：10000 + 5000 = 15000（29 §4.1 佣金基数含加钟）
        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).updateById(orderCaptor.capture());
        assertThat(orderCaptor.getValue().getPayAmount()).isEqualTo(15000L);
    }

    @Test
    void extendConfirmRejectsWhenNoPending() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(orderOf(USER_A, THERAPIST_A));
        when(payRecordMapper.selectOne(any())).thenReturn(null);

        assertThatThrownBy(() -> service.extendConfirm(USER_A, ORDER_NO))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("没有待支付");
        verify(orderItemMapper, never()).insert(any(OrderItem.class));
    }

    @Test
    void extendConfirmRejectsForeignUser() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(orderOf(USER_B, THERAPIST_A));
        assertThatThrownBy(() -> service.extendConfirm(USER_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
        verify(payRecordMapper, never()).selectOne(any());
    }
}