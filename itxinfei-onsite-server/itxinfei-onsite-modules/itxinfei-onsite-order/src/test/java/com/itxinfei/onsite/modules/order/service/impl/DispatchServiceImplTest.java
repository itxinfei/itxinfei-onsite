/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：派单服务单测（08 §4.4 / §3.4 / §5.5）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import tools.jackson.databind.ObjectMapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.order.dto.AssignReq;
import com.itxinfei.onsite.modules.order.dto.DispatchOrderResp;
import com.itxinfei.onsite.modules.order.dto.RejectReq;
import com.itxinfei.onsite.modules.order.dto.UrgeResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.DispatchErrorCode;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderItemMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import com.itxinfei.onsite.starter.satoken.TherapistContext;

/**
 * 派单服务单测（08 §4.4 / §3.4 / §5.5）。
 *
 * <p>覆盖：指派技师校验链（存在/归属/上岗/在线/非服务中）、催单频控、技师拒单回池、超时兜底。
 *
 * @author itxinfei（心飞为你飞）
 * @since 1.0.0
 */
class DispatchServiceImplTest {

    private static final Long MERCHANT_A = 10L;
    private static final Long MERCHANT_B = 20L;
    private static final Long THERAPIST_A = 300L;
    private static final String ORDER_NO = "itxinfei20261114003";

    private OrderMapper orderMapper;
    private OrderItemMapper orderItemMapper;
    private OrderStateMachine stateMachine;
    private TherapistApi therapistApi;
    private ConfigService configService;
    private RedissonClient redissonClient;
    private DispatchServiceImpl service;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        orderItemMapper = mock(OrderItemMapper.class);
        stateMachine = mock(OrderStateMachine.class);
        therapistApi = mock(TherapistApi.class);
        configService = mock(ConfigService.class);
        redissonClient = mock(RedissonClient.class);
        service = new DispatchServiceImpl(orderMapper, orderItemMapper,
                stateMachine, therapistApi, configService, new ObjectMapper(), redissonClient,
                mock(TherapistContext.class));
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    /** 商户 A 的待接单订单。 */
    private Order merchantOrder() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo(ORDER_NO);
        order.setMerchantId(MERCHANT_A);
        order.setStatus(OrderStatus.ASSIGN_PENDING.getValue());
        order.setPayAmount(12800L);
        return order;
    }

    /** 合法技师：上岗 + 在线空闲 + 归属商户 A。 */
    private TherapistDTO validTherapist() {
        TherapistDTO t = new TherapistDTO();
        t.setId(THERAPIST_A);
        t.setMerchantId(MERCHANT_A);
        t.setStatus(1);
        t.setOnlineStatus(1);
        return t;
    }

    // ==================== assign 指派 ====================

    @Test
    void assignFiresEventAndWritesTherapistId() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(merchantOrder());
        when(therapistApi.getById(THERAPIST_A)).thenReturn(validTherapist());
        Order fired = new Order();
        fired.setId(1L);
        when(stateMachine.fire(eq(ORDER_NO), eq(OrderEvent.ASSIGN),
                eq(OperatorType.MERCHANT), eq(MERCHANT_A), any())).thenReturn(fired);

        service.assign(MERCHANT_A, ORDER_NO, new AssignReq(THERAPIST_A, "指派备注"));

        verify(stateMachine).fire(eq(ORDER_NO), eq(OrderEvent.ASSIGN),
                eq(OperatorType.MERCHANT), eq(MERCHANT_A), eq("指派备注"));
        verify(orderMapper).updateById(any(Order.class));
    }

    @Test
    void assignRejectsForeignMerchant() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(merchantOrder()); // 归属 MERCHANT_A
        assertThatThrownBy(() -> service.assign(MERCHANT_B, ORDER_NO,
                new AssignReq(THERAPIST_A, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), any());
    }

    @Test
    void assignRejectsTherapistNotFound() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(merchantOrder());
        when(therapistApi.getById(THERAPIST_A)).thenReturn(null);
        assertThatThrownBy(() -> service.assign(MERCHANT_A, ORDER_NO,
                new AssignReq(THERAPIST_A, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(DispatchErrorCode.THERAPIST_NOT_FOUND));
    }

    @Test
    void assignRejectsTherapistNotOwnedByMerchant() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(merchantOrder());
        TherapistDTO foreign = validTherapist();
        foreign.setMerchantId(MERCHANT_B); // 归属另一商户
        when(therapistApi.getById(THERAPIST_A)).thenReturn(foreign);
        assertThatThrownBy(() -> service.assign(MERCHANT_A, ORDER_NO,
                new AssignReq(THERAPIST_A, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(DispatchErrorCode.MERCHANT_NO_PERMISSION));
    }

    @Test
    void assignRejectsTherapistNotApproved() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(merchantOrder());
        TherapistDTO pending = validTherapist();
        pending.setStatus(0); // 待审核
        when(therapistApi.getById(THERAPIST_A)).thenReturn(pending);
        assertThatThrownBy(() -> service.assign(MERCHANT_A, ORDER_NO,
                new AssignReq(THERAPIST_A, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(DispatchErrorCode.THERAPIST_NOT_APPROVED));
    }

    @Test
    void assignRejectsOfflineTherapist() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(merchantOrder());
        TherapistDTO offline = validTherapist();
        offline.setOnlineStatus(0);
        when(therapistApi.getById(THERAPIST_A)).thenReturn(offline);
        assertThatThrownBy(() -> service.assign(MERCHANT_A, ORDER_NO,
                new AssignReq(THERAPIST_A, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(DispatchErrorCode.THERAPIST_OFFLINE));
    }

    @Test
    void assignRejectsInServiceTherapist() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(merchantOrder());
        TherapistDTO busy = validTherapist();
        busy.setOnlineStatus(2); // 服务中
        when(therapistApi.getById(THERAPIST_A)).thenReturn(busy);
        assertThatThrownBy(() -> service.assign(MERCHANT_A, ORDER_NO,
                new AssignReq(THERAPIST_A, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(DispatchErrorCode.THERAPIST_IN_SERVICE));
    }

    // ==================== urgeByMerchant 催单 ====================

    @Test
    void urgeReturnsCountAndInterval() {
        Order assigned = merchantOrder();
        assigned.setStatus(OrderStatus.ASSIGNED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(assigned);
        RBucket<String> bucket = mock(RBucket.class);
        doReturn(bucket).when(redissonClient).getBucket("itxinfei-onsite:order:urge:m:" + ORDER_NO);
        when(bucket.trySet("1", 300, TimeUnit.SECONDS)).thenReturn(true);
        RAtomicLong counter = mock(RAtomicLong.class);
        when(redissonClient.getAtomicLong("itxinfei-onsite:order:urge:count:m:" + ORDER_NO)).thenReturn(counter);
        when(counter.incrementAndGet()).thenReturn(1L);

        UrgeResp resp = service.urgeByMerchant(MERCHANT_A, ORDER_NO);

        assertThat(resp.urgeCount()).isEqualTo(1);
        assertThat(resp.nextUrgeAfterSec()).isEqualTo(300);
        verify(counter).expire(Duration.ofHours(24));
    }

    @Test
    void urgeRateLimitedWithinWindow() {
        Order departed = merchantOrder();
        departed.setStatus(OrderStatus.DEPARTED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(departed);
        RBucket<String> bucket = mock(RBucket.class);
        doReturn(bucket).when(redissonClient).getBucket("itxinfei-onsite:order:urge:m:" + ORDER_NO);
        when(bucket.trySet("1", 300, TimeUnit.SECONDS)).thenReturn(false); // 频控命中

        assertThatThrownBy(() -> service.urgeByMerchant(MERCHANT_A, ORDER_NO))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void urgeRejectsWrongStatus() {
        Order inService = merchantOrder();
        inService.setStatus(OrderStatus.IN_SERVICE.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(inService);
        assertThatThrownBy(() -> service.urgeByMerchant(MERCHANT_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_STATUS_INVALID));
    }

    // ==================== rejectByTherapist 技师拒单 ====================

    @Test
    void rejectByTherapistClearsTherapistId() {
        Order assigned = merchantOrder();
        assigned.setTherapistId(THERAPIST_A);
        assigned.setStatus(OrderStatus.ASSIGNED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(assigned);
        when(stateMachine.fire(eq(ORDER_NO), eq(OrderEvent.THERAPIST_REJECT),
                eq(OperatorType.THERAPIST), eq(THERAPIST_A), any())).thenReturn(assigned);

        service.rejectByTherapist(THERAPIST_A, ORDER_NO, new RejectReq("太远了"));

        verify(stateMachine).fire(eq(ORDER_NO), eq(OrderEvent.THERAPIST_REJECT),
                eq(OperatorType.THERAPIST), eq(THERAPIST_A), eq("太远了"));
        // 2→1 回池：updateById 清空 therapistId
        verify(orderMapper).updateById(any(Order.class));
    }

    @Test
    void rejectByTherapistRejectsForeignOrder() {
        Order assigned = merchantOrder();
        assigned.setTherapistId(999L); // 别的技师的单
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(assigned);
        assertThatThrownBy(() -> service.rejectByTherapist(THERAPIST_A, ORDER_NO,
                new RejectReq("不接")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    // ==================== autoCancelTimeout 超时兜底 ====================

    @Test
    void autoCancelCancelsExpiredOrders() {
        when(configService.getInt("order.dispatch_timeout_minutes", 10)).thenReturn(10);
        Order expired = merchantOrder();
        expired.setPayTime(LocalDateTime.now().minusMinutes(30));
        when(orderMapper.selectList(any())).thenReturn(List.of(expired));
        when(stateMachine.fire(eq(ORDER_NO), eq(OrderEvent.AUTO_CANCEL_TIMEOUT),
                eq(OperatorType.SYSTEM), eq(null), anyString())).thenReturn(expired);
        when(configService.getInt("order.auto_cancel_coupon_id", 2)).thenReturn(2);

        int count = service.autoCancelTimeout();

        assertThat(count).isEqualTo(1);
        verify(stateMachine).fire(eq(ORDER_NO), eq(OrderEvent.AUTO_CANCEL_TIMEOUT),
                eq(OperatorType.SYSTEM), eq(null), eq("派单超时自动取消"));
        verify(orderMapper).updateById(any(Order.class));
    }

    @Test
    void autoCancelSkipsWhenNoTimeout() {
        when(configService.getInt("order.dispatch_timeout_minutes", 10)).thenReturn(10);
        when(orderMapper.selectList(any())).thenReturn(List.of());
        int count = service.autoCancelTimeout();
        assertThat(count).isZero();
        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), any());
    }

    // ==================== listGrabPool 抢单池 ====================

    @Test
    void listGrabPoolReturnsAssignPendingOrders() {
        Order poolOrder = merchantOrder();
        poolOrder.setAddressSnapshot("{\"address\":\"北京市朝阳区xx路1号\"}");
        when(orderMapper.selectList(any())).thenReturn(List.of(poolOrder));

        List<DispatchOrderResp> list = service.listGrabPool();

        assertThat(list).hasSize(1);
        assertThat(list.get(0).orderNo()).isEqualTo(ORDER_NO);
        assertThat(list.get(0).address()).isEqualTo("北京市朝阳区xx路1号");
    }

    // ==================== listByTherapist 技师订单列表（08 §3.4 GET /order/list） ====================

    @Test
    void listByTherapistReturnsPagedOrders() {
        Order order = merchantOrder();
        order.setTherapistId(THERAPIST_A);
        order.setStatus(OrderStatus.IN_SERVICE.getValue());
        Page<Order> page = new Page<>(2, 10);
        page.setTotal(21);
        page.setRecords(List.of(order));
        when(orderMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<DispatchOrderResp> result =
                service.listByTherapist(THERAPIST_A, OrderStatus.IN_SERVICE.getValue(), 2, 10);

        assertThat(result.getTotal()).isEqualTo(21);
        assertThat(result.getPageNum()).isEqualTo(2);
        assertThat(result.getPageSize()).isEqualTo(10);
        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).orderNo()).isEqualTo(ORDER_NO);
        assertThat(result.getList().get(0).status()).isEqualTo(OrderStatus.IN_SERVICE.getValue());
    }

    @Test
    void listByTherapistKeepsAllStatusesWhenStatusNull() {
        Order order = merchantOrder();
        order.setTherapistId(THERAPIST_A);
        Page<Order> page = new Page<>(1, 20);
        page.setTotal(1);
        page.setRecords(List.of(order));
        when(orderMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<DispatchOrderResp> result = service.listByTherapist(THERAPIST_A, null, 1, 20);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
    }
}