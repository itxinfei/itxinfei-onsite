/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单越权防护单测（11 Week5 行 131 场景 1：用户 A 不可查/操作用户 B 订单）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import tools.jackson.databind.ObjectMapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;
import com.itxinfei.onsite.modules.order.dto.OrderCalcReq;
import com.itxinfei.onsite.modules.order.dto.OrderCalcResp;
import com.itxinfei.onsite.modules.order.dto.OrderCreateReq;
import com.itxinfei.onsite.modules.order.dto.OrderCreateResp;
import com.itxinfei.onsite.modules.order.dto.OrderDetailResp;
import com.itxinfei.onsite.modules.order.dto.OrderListResp;
import com.itxinfei.onsite.modules.order.dto.UrgeResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderItem;
import com.itxinfei.onsite.modules.order.entity.OrderRefund;
import com.itxinfei.onsite.modules.order.entity.Review;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderItemMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderRefundMapper;
import com.itxinfei.onsite.modules.order.mapper.ReviewMapper;
import com.itxinfei.onsite.modules.order.service.RefundRuleService;
import com.itxinfei.onsite.modules.order.service.RefundRuleService.RefundQuote;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.api.dto.UserAddressDTO;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

/**
 * 订单越权防护单测（11 Week5 行 131 场景 1：用户 A 不可查/操作用户 B 订单）。
 *
 * <p>核心断言：不存在与无权同报 ORDER_NOT_FOUND(20033)，防订单号探测。
 *
 * @author itxinfei（心飞为你飞）
 * @since 1.0.0
 */
class OrderServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long USER_B = 200L;
    private static final String ORDER_NO = "itxinfei20261114001";

    private OrderMapper orderMapper;
    private OrderItemMapper orderItemMapper;
    private OrderRefundMapper orderRefundMapper;
    private OrderStateMachine stateMachine;
    private RefundRuleService refundRuleService;
    private ReviewMapper reviewMapper;
    private RedissonClient redissonClient;
    private CatalogApi catalogApi;
    private UserApi userApi;
    private OrderServiceImpl service;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        orderItemMapper = mock(OrderItemMapper.class);
        orderRefundMapper = mock(OrderRefundMapper.class);
        stateMachine = mock(OrderStateMachine.class);
        refundRuleService = mock(RefundRuleService.class);
        reviewMapper = mock(ReviewMapper.class);
        redissonClient = mock(RedissonClient.class);
        catalogApi = mock(CatalogApi.class);
        userApi = mock(UserApi.class);
        RAtomicLong sequence = mock(RAtomicLong.class);
        when(sequence.incrementAndGet()).thenReturn(1L);
        when(redissonClient.getAtomicLong(anyString())).thenReturn(sequence);
        service = new OrderServiceImpl(
                orderMapper,
                orderItemMapper,
                orderRefundMapper,
                stateMachine,
                catalogApi,
                userApi,
                redissonClient,
                new ObjectMapper(),
                refundRuleService,
                reviewMapper);
    }

    /** MP Lambda 缓存初始化：纯单测不启动 Spring，LambdaWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, OrderItem.class);
        TableInfoHelper.initTableInfo(assistant, Review.class);
    }

    private Order ownedBy(Long userId) {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNo(ORDER_NO);
        order.setUserId(userId);
        order.setStatus(OrderStatus.PAY_PENDING.getValue());
        order.setAmount(10000L);
        order.setTravelFee(0L);
        order.setDiscountAmount(0L);
        order.setPayAmount(10000L);
        return order;
    }

    @Test
    void detailRejectsForeignOrder() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedBy(USER_B));
        assertThatThrownBy(() -> service.detail(USER_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
        // 越权时不应继续查明细
        verify(orderItemMapper, never()).selectOne(any());
    }

    @Test
    void detailRejectsMissingOrder() {
        when(orderMapper.findByNo(anyString())).thenReturn(null);
        assertThatThrownBy(() -> service.detail(USER_A, "not-exist"))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    @Test
    void detailReturnsOwnOrder() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedBy(USER_A));
        OrderItem item = new OrderItem();
        item.setServiceName("全身推拿");
        item.setDuration(60);
        when(orderItemMapper.selectOne(any())).thenReturn(item);

        OrderDetailResp resp = service.detail(USER_A, ORDER_NO);

        assertThat(resp.orderNo()).isEqualTo(ORDER_NO);
        assertThat(resp.serviceName()).isEqualTo("全身推拿");
        assertThat(resp.payAmount()).isEqualTo("10000");
    }

    @Test
    void cancelRejectsForeignOrder() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedBy(USER_B));
        assertThatThrownBy(() -> service.cancel(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.OrderCancelReq("不想要了")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    @Test
    void detailTreatsForeignSameAsMissing() {
        // 防探测：不存在与无权报同一错误码
        when(orderMapper.findByNo("missing")).thenReturn(null);
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedBy(USER_B));
        String missingCode = catchCode(() -> service.detail(USER_A, "missing"));
        String foreignCode = catchCode(() -> service.detail(USER_A, ORDER_NO));
        assertThat(missingCode).isEqualTo(foreignCode).isEqualTo("20033");
    }

    @Test
    void cancelUsesRuleQuoteBeforeChangingOrderState() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.ASSIGNED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(refundRuleService.quoteCancellation(order))
                .thenReturn(new RefundQuote(2L, 1L, 0, "{\"auditRuleId\":1}", 8_400L));

        String amount = service.cancel(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.OrderCancelReq("行程有变"));

        assertThat(amount).isEqualTo("8400");
        InOrder orderOfCalls = inOrder(refundRuleService, stateMachine, orderMapper);
        orderOfCalls.verify(refundRuleService).quoteCancellation(order);
        orderOfCalls.verify(stateMachine).fire(ORDER_NO, OrderEvent.USER_CANCEL,
                OperatorType.USER, USER_A, "行程有变");
        orderOfCalls.verify(orderMapper).updateById(any(Order.class));
    }

    @Test
    void refundApplyPersistsAuditSnapshotAsPartialRefund() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.CONFIRM_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(refundRuleService.quoteAfterSales(order))
                .thenReturn(new RefundQuote(null, 2L, 1, "{\"auditRuleId\":2,\"slaHours\":2}", 6_000L));

        var response = service.refundApply(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.RefundApplyReq("服务争议"));

        ArgumentCaptor<OrderRefund> refundCaptor = ArgumentCaptor.forClass(OrderRefund.class);
        verify(orderRefundMapper).insert(refundCaptor.capture());
        OrderRefund refund = refundCaptor.getValue();
        assertThat(refund.getRefundAmount()).isEqualTo(6_000L);
        assertThat(refund.getRefundRuleId()).isNull();
        assertThat(refund.getAuditRuleId()).isEqualTo(2L);
        assertThat(refund.getAuditLevel()).isEqualTo(1);
        assertThat(refund.getRuleSnapshot()).contains("auditRuleId");
        assertThat(refund.getRefundType()).isEqualTo(2);
        assertThat(response.refundAmount()).isEqualTo("6000");
    }

    @Test
    void refundApplyRejectsUnsupportedStateBeforeRuleLookup() {
        Order order = ownedBy(USER_A);
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);

        assertThatThrownBy(() -> service.refundApply(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.RefundApplyReq("未支付")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_STATUS_INVALID));

        verify(refundRuleService, never()).quoteAfterSales(order);
        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), any());
    }

    @Test
    void refundApplyDoesNotChangeStateWhenRuleConfigurationIsMissing() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.COMPLETED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(refundRuleService.quoteAfterSales(order)).thenThrow(new BusinessException(
                com.itxinfei.onsite.common.error.SystemErrorCode.CONFIG_MISSING, "审批规则缺失"));

        assertThatThrownBy(() -> service.refundApply(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.RefundApplyReq("配置缺失")))
                .isInstanceOf(BusinessException.class);

        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), any());
        verify(orderRefundMapper, never()).insert(any(OrderRefund.class));
    }

    // ==================== calc 费用试算 ====================

    private ServiceItemDTO service(long price, Integer travelFeeType, String travelFeeRule) {
        ServiceItemDTO s = new ServiceItemDTO();
        s.setId(50L);
        s.setName("全身推拿");
        s.setPrice(price);
        s.setMerchantId(10L);
        s.setDurationMin(60);
        s.setTravelFeeType(travelFeeType);
        s.setTravelFeeRule(travelFeeRule);
        return s;
    }

    @Test
    void calcFreeTravelReturnsZeroFee() {
        when(catalogApi.getOnSaleById(50L)).thenReturn(service(10_000L, 0, null));

        OrderCalcResp resp = service.calc(USER_A,
                new OrderCalcReq(50L, null, null, 1L, null, null, null));

        assertThat(resp.amount()).isEqualTo("10000");
        assertThat(resp.travelFee()).isEqualTo("0");
        assertThat(resp.discountAmount()).isEqualTo("0");
        assertThat(resp.payAmount()).isEqualTo("10000");
    }

    @Test
    void calcDistanceTravelUsesFallback() {
        when(catalogApi.getOnSaleById(50L)).thenReturn(service(10_000L, 1, null));

        OrderCalcResp resp = service.calc(USER_A,
                new OrderCalcReq(50L, null, null, 1L, null, null, null));

        assertThat(resp.travelFee()).isEqualTo("1500");
        assertThat(resp.payAmount()).isEqualTo("11500");
    }

    @Test
    void calcFixedTravelParsesRule() {
        when(catalogApi.getOnSaleById(50L))
                .thenReturn(service(10_000L, 2, "{\"fixedFee\":888}"));

        OrderCalcResp resp = service.calc(USER_A,
                new OrderCalcReq(50L, null, null, 1L, null, null, null));

        assertThat(resp.travelFee()).isEqualTo("888");
    }

    @Test
    void calcFixedTravelFallsBackOnBadRuleOrNullRuleOrMissingFee() {
        when(catalogApi.getOnSaleById(50L)).thenReturn(service(10_000L, 2, "not-json"));
        assertThat(service.calc(USER_A, new OrderCalcReq(50L, null, null, 1L, null, null, null))
                .travelFee()).isEqualTo("1500");

        when(catalogApi.getOnSaleById(50L)).thenReturn(service(10_000L, 2, null));
        assertThat(service.calc(USER_A, new OrderCalcReq(50L, null, null, 1L, null, null, null))
                .travelFee()).isEqualTo("1500");

        when(catalogApi.getOnSaleById(50L)).thenReturn(service(10_000L, 2, "{\"other\":1}"));
        assertThat(service.calc(USER_A, new OrderCalcReq(50L, null, null, 1L, null, null, null))
                .travelFee()).isEqualTo("1500");
    }

    @Test
    void calcTreatsNullTravelFeeTypeAsFree() {
        when(catalogApi.getOnSaleById(50L)).thenReturn(service(10_000L, null, null));

        assertThat(service.calc(USER_A, new OrderCalcReq(50L, null, null, 1L, null, null, null))
                .travelFee()).isEqualTo("0");
    }

    // ==================== list 我的订单（O-114 reviewed） ====================

    @Test
    void listMarksReviewedFromReviewRows() {
        Order o1 = ownedBy(USER_A);
        o1.setId(1L);
        Order o2 = ownedBy(USER_A);
        o2.setId(2L);
        when(orderMapper.selectList(any())).thenReturn(List.of(o1, o2));
        when(orderItemMapper.selectOne(any()))
                .thenAnswer(inv -> {
                    OrderItem item = new OrderItem();
                    item.setServiceName("泰式SPA套餐001");
                    return item;
                });
        Review review = new Review();
        review.setOrderId(1L);
        when(reviewMapper.selectList(any())).thenReturn(List.of(review));

        List<OrderListResp> rows = service.list(USER_A, null);

        assertThat(rows).hasSize(2);
        assertThat(rows.get(0).reviewed()).isTrue();
        assertThat(rows.get(1).reviewed()).isFalse();
    }

    @Test
    void listSkipsReviewQueryWhenNoOrders() {
        when(orderMapper.selectList(any())).thenReturn(List.of());

        assertThat(service.list(USER_A, null)).isEmpty();

        verifyNoInteractions(reviewMapper);
    }

    // ==================== create 下单 ====================

    private UserDTO user() {
        UserDTO u = new UserDTO();
        u.setId(USER_A);
        u.setNickname("张三");
        u.setMobile("13800000000");
        return u;
    }

    private UserAddressDTO address() {
        UserAddressDTO a = new UserAddressDTO();
        a.setId(7L);
        a.setUserId(USER_A);
        a.setName("张先生");
        a.setMobile("13800000000");
        a.setProvince("北京市");
        a.setCity("北京市");
        a.setDistrict("朝阳区");
        a.setStreet("xx路");
        a.setAddress("1号院2单元301");
        a.setLongitude(new java.math.BigDecimal("116.481028"));
        a.setLatitude(new java.math.BigDecimal("39.989643"));
        return a;
    }

    private OrderCreateReq createReq(LocalDateTime appointTime) {
        return new OrderCreateReq(50L, null, appointTime, 7L, "备注", null, null, null, null, null);
    }

    private void stubCreatePrerequisites(ServiceItemDTO item) {
        when(catalogApi.getOnSaleById(50L)).thenReturn(item);
        when(userApi.getById(USER_A)).thenReturn(user());
        when(userApi.getAddressById(7L)).thenReturn(address());
    }

    @Test
    void createPersistsOrderAndItemAndReturnsDeadline() {
        stubCreatePrerequisites(service(10_800L, 1, null));

        OrderCreateResp resp = service.create(USER_A, createReq(LocalDateTime.now().plusHours(2)));

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).insert(orderCaptor.capture());
        Order created = orderCaptor.getValue();
        assertThat(created.getOrderNo()).startsWith("XF");
        assertThat(created.getStatus()).isZero();
        assertThat(created.getConfirmStatus()).isZero();
        assertThat(created.getUserId()).isEqualTo(USER_A);
        assertThat(created.getUserName()).isEqualTo("张三");
        assertThat(created.getUserMobile()).isEqualTo("13800000000");
        assertThat(created.getMerchantId()).isEqualTo(10L);
        assertThat(created.getAmount()).isEqualTo(10_800L);
        assertThat(created.getTravelFee()).isEqualTo(1_500L);
        assertThat(created.getDiscountAmount()).isZero();
        assertThat(created.getPayAmount()).isEqualTo(12_300L);
        assertThat(created.getExtra()).isNull();
        assertThat(created.getAddressSnapshot()).contains("116.481028").contains("39.989643");

        ArgumentCaptor<OrderItem> itemCaptor = ArgumentCaptor.forClass(OrderItem.class);
        verify(orderItemMapper).insert(itemCaptor.capture());
        OrderItem item = itemCaptor.getValue();
        assertThat(item.getServiceId()).isEqualTo(50L);
        assertThat(item.getServiceName()).isEqualTo("全身推拿");
        assertThat(item.getDuration()).isEqualTo(60); // 未指定时长取项目标准
        assertThat(item.getPrice()).isEqualTo(10_800L);
        assertThat(item.getQuantity()).isEqualTo(1);

        assertThat(resp.orderNo()).startsWith("XF");
        assertThat(resp.payAmount()).isEqualTo("12300");
        assertThat(resp.status()).isZero();
        assertThat(resp.payDeadline()).isNotNull();
    }

    @Test
    void createPayDeadlineUsesPersistedCreatedAt() {
        stubCreatePrerequisites(service(10_800L, 1, null));
        LocalDateTime createdAt = LocalDateTime.now().minusMinutes(1);
        doAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(1L);
            o.setCreatedAt(createdAt);
            return 1;
        }).when(orderMapper).insert(any(Order.class));

        OrderCreateResp resp = service.create(USER_A, createReq(LocalDateTime.now().plusHours(2)));

        assertThat(resp.payDeadline()).isEqualTo(createdAt.plusMinutes(15));
    }

    @Test
    void createPlatformSelfServiceAssignsMerchantZero() {
        // O-111 乙案：平台自营（merchant_mode=1）订单归属 0，商户端不可见
        ServiceItemDTO s = service(10_800L, 0, null);
        s.setMerchantMode(1);
        stubCreatePrerequisites(s);

        service.create(USER_A, createReq(LocalDateTime.now().plusHours(2)));

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).insert(orderCaptor.capture());
        assertThat(orderCaptor.getValue().getMerchantId()).isZero();
    }

    @Test
    void createFailsWhenModeSelfButMerchantMissing() {
        ServiceItemDTO s = service(10_800L, 0, null);
        s.setMerchantMode(2);
        s.setMerchantId(null);
        stubCreatePrerequisites(s);

        assertThatThrownBy(() -> service.create(USER_A, createReq(LocalDateTime.now().plusHours(2))))
                .isInstanceOf(com.itxinfei.onsite.common.error.ParamException.class);
    }

    @Test
    void createUsesRequestedDurationMinutes() {
        stubCreatePrerequisites(service(10_800L, 0, null));
        OrderCreateReq req = new OrderCreateReq(50L, null, LocalDateTime.now().plusHours(2),
                7L, null, null, 90, null, null, null);

        service.create(USER_A, req);

        ArgumentCaptor<OrderItem> itemCaptor = ArgumentCaptor.forClass(OrderItem.class);
        verify(orderItemMapper).insert(itemCaptor.capture());
        assertThat(itemCaptor.getValue().getDuration()).isEqualTo(90);
    }

    @Test
    void createRejectsPastAppointTime() {
        stubCreatePrerequisites(service(10_800L, 0, null));

        assertThatThrownBy(() -> service.create(USER_A, createReq(LocalDateTime.now().minusHours(1))))
                .isInstanceOf(com.itxinfei.onsite.common.error.ParamException.class)
                .hasMessageContaining("预约时间必须晚于当前时间");
        verify(orderMapper, never()).insert(any(Order.class));
    }

    @Test
    void createRequiresHotelNameAndRoomNo() {
        stubCreatePrerequisites(service(10_800L, 0, null));
        OrderCreateReq missing = new OrderCreateReq(50L, null, LocalDateTime.now().plusHours(2),
                7L, null, null, null, 2, "  ", null);

        assertThatThrownBy(() -> service.create(USER_A, missing))
                .isInstanceOf(com.itxinfei.onsite.common.error.ParamException.class)
                .hasMessageContaining("酒店场景需填写酒店名和房间号");
    }

    @Test
    void createBuildsFullHotelExtraJson() {
        stubCreatePrerequisites(service(10_800L, 0, null));
        OrderCreateReq hotel = new OrderCreateReq(50L, null, LocalDateTime.now().plusHours(2),
                7L, null, null, null, 2, "希尔顿", "808");

        service.create(USER_A, hotel);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).insert(orderCaptor.capture());
        String extra = orderCaptor.getValue().getExtra();
        assertThat(extra).contains("sceneType").contains("hotelName").contains("roomNo").contains("808");
    }

    @Test
    void createBuildsPartialExtraJson() {
        stubCreatePrerequisites(service(10_800L, 0, null));
        OrderCreateReq partial = new OrderCreateReq(50L, null, LocalDateTime.now().plusHours(2),
                7L, null, null, null, 1, null, null);

        service.create(USER_A, partial);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).insert(orderCaptor.capture());
        String extra = orderCaptor.getValue().getExtra();
        assertThat(extra).contains("sceneType").doesNotContain("hotelName").doesNotContain("roomNo");
    }

    @Test
    void createRejectsMissingUser() {
        when(catalogApi.getOnSaleById(50L)).thenReturn(service(10_800L, 0, null));
        when(userApi.getById(USER_A)).thenReturn(null);

        assertThatThrownBy(() -> service.create(USER_A, createReq(LocalDateTime.now().plusHours(2))))
                .isInstanceOf(com.itxinfei.onsite.common.error.ParamException.class)
                .hasMessageContaining("用户不存在");
    }

    @Test
    void createRejectsMissingOrForeignAddress() {
        when(catalogApi.getOnSaleById(50L)).thenReturn(service(10_800L, 0, null));
        when(userApi.getById(USER_A)).thenReturn(user());
        when(userApi.getAddressById(7L)).thenReturn(null);

        assertThatThrownBy(() -> service.create(USER_A, createReq(LocalDateTime.now().plusHours(2))))
                .isInstanceOf(com.itxinfei.onsite.common.error.ParamException.class)
                .hasMessageContaining("地址不存在或不属于当前用户");

        UserAddressDTO foreign = address();
        foreign.setUserId(USER_B);
        when(userApi.getAddressById(7L)).thenReturn(foreign);
        assertThatThrownBy(() -> service.create(USER_A, createReq(LocalDateTime.now().plusHours(2))))
                .isInstanceOf(com.itxinfei.onsite.common.error.ParamException.class)
                .hasMessageContaining("地址不存在或不属于当前用户");
    }

    // ==================== detail / list ====================

    @Test
    void detailHandlesMissingItem() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedBy(USER_A));
        when(orderItemMapper.selectOne(any())).thenReturn(null);

        OrderDetailResp resp = service.detail(USER_A, ORDER_NO);

        assertThat(resp.serviceName()).isNull();
        assertThat(resp.duration()).isNull();
        assertThat(resp.orderNo()).isEqualTo(ORDER_NO);
    }

    @Test
    void listReturnsOrdersWithStatusLabel() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.IN_SERVICE.getValue());
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        OrderItem item = new OrderItem();
        item.setServiceName("足疗");
        item.setOrderId(1L);
        when(orderItemMapper.selectOne(any())).thenReturn(item);

        var list = service.list(USER_A, OrderStatus.IN_SERVICE.getValue());

        assertThat(list).hasSize(1);
        assertThat(list.get(0).statusLabel()).isEqualTo("服务中");
        assertThat(list.get(0).serviceName()).isEqualTo("足疗");
        assertThat(list.get(0).payAmount()).isEqualTo("10000");
    }

    @Test
    void listReturnsAllStatusesWhenStatusNullAndHandlesMissingItem() {
        Order order = ownedBy(USER_A);
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(orderItemMapper.selectOne(any())).thenReturn(null);

        var list = service.list(USER_A, null);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).serviceName()).isNull();
        assertThat(list.get(0).status()).isZero();
    }

    // ==================== cancel ====================

    @Test
    void cancelPendingOrderRefundsZeroWithoutRuleQuote() {
        Order order = ownedBy(USER_A); // PAY_PENDING
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);

        String amount = service.cancel(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.OrderCancelReq("不想要了"));

        assertThat(amount).isEqualTo("0");
        verify(refundRuleService, never()).quoteCancellation(any());
        verify(stateMachine).fire(ORDER_NO, OrderEvent.USER_CANCEL, OperatorType.USER, USER_A, "不想要了");
        verify(orderMapper).updateById(any(Order.class));
    }

    @Test
    void cancelAssignPendingUsesRuleQuote() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.ASSIGN_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(refundRuleService.quoteCancellation(order))
                .thenReturn(new RefundQuote(1L, null, 0, "{}", 3_000L));

        String amount = service.cancel(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.OrderCancelReq("计划有变"));

        assertThat(amount).isEqualTo("3000");
        verify(stateMachine).fire(ORDER_NO, OrderEvent.USER_CANCEL, OperatorType.USER, USER_A, "计划有变");
    }

    @Test
    void cancelInServiceOrderThrows20029() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.IN_SERVICE.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);

        assertThatThrownBy(() -> service.cancel(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.OrderCancelReq("服务中")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.IN_SERVICE_CANNOT_CANCEL));
        verify(stateMachine, never()).fire(anyString(), any(), any(), any(), any());
    }

    // ==================== urge 催单 ====================

    private RBucket<String> urgeBucket(boolean acquired) {
        RBucket<String> bucket = mock(RBucket.class);
        when(bucket.trySet("1", 300, TimeUnit.SECONDS)).thenReturn(acquired);
        doReturn(bucket).when(redissonClient).getBucket("itxinfei-onsite:order:urge:" + ORDER_NO);
        return bucket;
    }

    private RAtomicLong urgeCounter(long count) {
        RAtomicLong counter = mock(RAtomicLong.class);
        when(counter.incrementAndGet()).thenReturn(count);
        when(redissonClient.getAtomicLong("itxinfei-onsite:order:urge:count:" + ORDER_NO)).thenReturn(counter);
        return counter;
    }

    @Test
    void urgeRejectsUnsupportedStatus() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.COMPLETED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);

        assertThatThrownBy(() -> service.urge(USER_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_STATUS_INVALID));
    }

    @Test
    void urgeRateLimitedWithinWindow() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.DEPARTED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        urgeBucket(false);

        assertThatThrownBy(() -> service.urge(USER_A, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.RATE_LIMIT));
    }

    @Test
    void urgeFirstCallSetsCounterExpiry() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.ASSIGN_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        urgeBucket(true);
        RAtomicLong counter = urgeCounter(1L);

        UrgeResp resp = service.urge(USER_A, ORDER_NO);

        assertThat(resp.urgeCount()).isEqualTo(1);
        assertThat(resp.nextUrgeAfterSec()).isEqualTo(300);
        verify(counter).expire(java.time.Duration.ofHours(24));
    }

    @Test
    void urgeLaterCallsDoNotRefreshExpiry() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.DEPARTED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        urgeBucket(true);
        RAtomicLong counter = urgeCounter(3L);

        UrgeResp resp = service.urge(USER_A, ORDER_NO);

        assertThat(resp.urgeCount()).isEqualTo(3);
        verify(counter, never()).expire(any(java.time.Duration.class));
    }

    // ==================== refundApply ====================

    @Test
    void refundApplyFullRefundMarksTypeOne() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.COMPLETED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(refundRuleService.quoteAfterSales(order))
                .thenReturn(new RefundQuote(1L, null, 0, "{}", 10_000L)); // 与实付相等

        var resp = service.refundApply(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.RefundApplyReq("全额退"));

        assertThat(resp.refundAmount()).isEqualTo("10000");
        assertThat(resp.status()).isZero();
        assertThat(resp.refundNo()).startsWith("RF");
        ArgumentCaptor<OrderRefund> captor = ArgumentCaptor.forClass(OrderRefund.class);
        verify(orderRefundMapper).insert(captor.capture());
        assertThat(captor.getValue().getRefundType()).isEqualTo(1);
        assertThat(captor.getValue().getStatus()).isZero();
        verify(stateMachine).fire(ORDER_NO, OrderEvent.REFUND_APPLY, OperatorType.USER, USER_A, "全额退");
    }

    @Test
    void refundApplyAllowsSplitPendingState() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.SPLIT_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(refundRuleService.quoteAfterSales(order))
                .thenReturn(new RefundQuote(null, null, 0, "{}", 1_000L));

        var resp = service.refundApply(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.RefundApplyReq("部分退"));

        assertThat(resp.refundAmount()).isEqualTo("1000");
        ArgumentCaptor<OrderRefund> captor = ArgumentCaptor.forClass(OrderRefund.class);
        verify(orderRefundMapper).insert(captor.capture());
        assertThat(captor.getValue().getRefundType()).isEqualTo(2);
    }

    @Test
    void refundApplyRejectsAfterSaleState() {
        Order order = ownedBy(USER_A);
        order.setStatus(OrderStatus.AFTER_SALE.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);

        assertThatThrownBy(() -> service.refundApply(USER_A, ORDER_NO,
                new com.itxinfei.onsite.modules.order.dto.RefundApplyReq("售后中")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_STATUS_INVALID));
    }

    @Test
    void createSkipsSequenceExpiryWhenNotFirstOfDay() {
        RAtomicLong second = mock(RAtomicLong.class);
        when(second.incrementAndGet()).thenReturn(2L);
        when(redissonClient.getAtomicLong(anyString())).thenReturn(second);
        stubCreatePrerequisites(service(10_800L, 0, null));

        service.create(USER_A, createReq(LocalDateTime.now().plusHours(2)));

        verify(second, never()).expire(any(java.time.Duration.class));
    }

    private String catchCode(Runnable action) {
        try {
            action.run();
            throw new AssertionError("应抛 BusinessException");
        } catch (BusinessException ex) {
            return String.valueOf(ex.getErrorCode().getCode());
        }
    }
}