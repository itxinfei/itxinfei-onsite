/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：订单越权防护单测（11 Week5 行 131 场景 1：用户 A 不可查/操作用户 B 订单）。
 */
package com.xinfei.xfdj.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import tools.jackson.databind.ObjectMapper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.modules.catalog.api.CatalogApi;
import com.xinfei.xfdj.modules.order.dto.OrderDetailResp;
import com.xinfei.xfdj.modules.order.entity.Order;
import com.xinfei.xfdj.modules.order.entity.OrderItem;
import com.xinfei.xfdj.modules.order.enums.OrderStatus;
import com.xinfei.xfdj.modules.order.error.OrderErrorCode;
import com.xinfei.xfdj.modules.order.mapper.OrderItemMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderRefundMapper;
import com.xinfei.xfdj.modules.order.statemachine.OrderStateMachine;
import com.xinfei.xfdj.modules.user.api.UserApi;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;

/**
 * 订单越权防护单测（11 Week5 行 131 场景 1：用户 A 不可查/操作用户 B 订单）。
 *
 * <p>核心断言：不存在与无权同报 ORDER_NOT_FOUND(20033)，防订单号探测。
 *
 * @author xfdj
 * @since 1.0.0
 */
class OrderServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long USER_B = 200L;
    private static final String ORDER_NO = "xfdj20261114001";

    private OrderMapper orderMapper;
    private OrderItemMapper orderItemMapper;
    private OrderServiceImpl service;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        orderItemMapper = mock(OrderItemMapper.class);
        service = new OrderServiceImpl(
                orderMapper,
                orderItemMapper,
                mock(OrderRefundMapper.class),
                mock(OrderStateMachine.class),
                mock(CatalogApi.class),
                mock(UserApi.class),
                mock(RedissonClient.class),
                new ObjectMapper());
    }

    /** MP Lambda 缓存初始化：纯单测不启动 Spring，LambdaWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, OrderItem.class);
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
                new com.xinfei.xfdj.modules.order.dto.OrderCancelReq("不想要了")))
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

    private String catchCode(Runnable action) {
        try {
            action.run();
            throw new AssertionError("应抛 BusinessException");
        } catch (BusinessException ex) {
            return String.valueOf(ex.getErrorCode().getCode());
        }
    }
}