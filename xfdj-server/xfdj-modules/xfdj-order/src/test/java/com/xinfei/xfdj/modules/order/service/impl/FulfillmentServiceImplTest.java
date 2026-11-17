/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：履约越权防护单测（11 Week5 行 131 场景 3：用户不可查他单轨迹 / 技师不可操作他单履约）。
 */
package com.xinfei.xfdj.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.modules.order.dto.OrderTrackResp;
import com.xinfei.xfdj.modules.order.entity.Order;
import com.xinfei.xfdj.modules.order.entity.OrderTrack;
import com.xinfei.xfdj.modules.order.error.OrderErrorCode;
import com.xinfei.xfdj.modules.order.mapper.OrderItemMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderMapper;
import com.xinfei.xfdj.modules.order.mapper.OrderTrackMapper;
import com.xinfei.xfdj.modules.order.statemachine.OrderStateMachine;
import com.xinfei.xfdj.modules.therapist.api.TherapistApi;
import com.xinfei.xfdj.starter.satoken.TherapistContext;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 履约越权防护单测（11 Week5 行 131 场景 3：用户不可查他单轨迹 / 技师不可操作他单履约）。
 *
 * <p>核心断言：
 * <ul>
 *   <li>requireUserOrder：用户 A 查用户 B 订单轨迹 → ORDER_NOT_FOUND(20033)</li>
 *   <li>requireTherapistOrder：技师 A 操作技师 B 订单 / 未派单订单 → ORDER_NOT_FOUND(20033)</li>
 * </ul>
 *
 * @author xfdj
 * @since 1.0.0
 */
class FulfillmentServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long USER_B = 200L;
    private static final Long THERAPIST_A = 300L;
    private static final Long THERAPIST_B = 400L;
    private static final String ORDER_NO = "xfdj20261114002";

    private OrderMapper orderMapper;
    private OrderTrackMapper trackMapper;
    private OrderStateMachine stateMachine;
    private FulfillmentServiceImpl service;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        trackMapper = mock(OrderTrackMapper.class);
        stateMachine = mock(OrderStateMachine.class);
        service = new FulfillmentServiceImpl(
                orderMapper,
                mock(OrderItemMapper.class),
                trackMapper,
                stateMachine,
                mock(TherapistApi.class),
                mock(TherapistContext.class));
    }

    /** MP Lambda 缓存初始化：纯单测不启动 Spring，LambdaWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, OrderTrack.class);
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
}