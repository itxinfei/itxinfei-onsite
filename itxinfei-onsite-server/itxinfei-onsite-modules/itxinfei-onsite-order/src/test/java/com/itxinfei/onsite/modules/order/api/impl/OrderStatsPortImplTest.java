/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单统计端口实现单测（O-65 M1 后行批次 · PIPL 后三接口消费）。
 */
package com.itxinfei.onsite.modules.order.api.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderRefundMapper;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 订单统计端口实现单测（O-65 M1 后行批次 · PIPL 后三接口消费）。
 *
 * <p>核心断言：countByUserId/hasActiveByUserId 查询均以 userId 过滤（数据隔离），
 * hasActiveByUserId 排除终态（11/12/13），hasProcessingRefundByUserId 委托退款 Mapper。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class OrderStatsPortImplTest {

    private static final Long USER_A = 100L;

    private OrderMapper orderMapper;
    private OrderRefundMapper orderRefundMapper;
    private OrderStatsPortImpl port;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        orderRefundMapper = mock(OrderRefundMapper.class);
        port = new OrderStatsPortImpl(orderMapper, orderRefundMapper);
    }

    /** MP Lambda 缓存初始化：纯单测不启动 Spring，LambdaWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void countByUserIdFiltersByUserId() {
        when(orderMapper.selectCount(any())).thenReturn(12L);

        long count = port.countByUserId(USER_A);

        assertThat(count).isEqualTo(12L);
        ArgumentCaptor<Wrapper<Order>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(orderMapper).selectCount(captor.capture());
        // 查询条件必须含 user_id 列（仅统计本人订单）
        assertThat(captor.getValue().getSqlSegment()).contains("user_id");
    }

    @Test
    @SuppressWarnings("unchecked")
    void hasActiveByUserIdExcludesTerminalStatus() {
        when(orderMapper.selectCount(any())).thenReturn(2L);

        boolean active = port.hasActiveByUserId(USER_A);

        assertThat(active).isTrue();
        ArgumentCaptor<Wrapper<Order>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(orderMapper).selectCount(captor.capture());
        Wrapper<Order> wrapper = captor.getValue();
        String sql = wrapper.getSqlSegment();
        // 必须按 user_id 过滤 + NOT IN 终态（11 已退款/12 已取消/13 已分账，25 §1.1）
        assertThat(sql).contains("user_id");
        assertThat(sql).contains("NOT IN");
        // 终态值是绑定参数，断言 11/12/13 真实落入参数（O-65 审查 S2：不止看 SQL 文本）
        assertThat(((AbstractWrapper<Order, ?, ?>) wrapper).getParamNameValuePairs().values())
                .contains(OrderStatus.REFUNDED.getValue(),
                        OrderStatus.CANCELED.getValue(),
                        OrderStatus.SPLIT_DONE.getValue());
    }

    @Test
    void hasActiveByUserIdReturnsFalseWhenNoActiveOrder() {
        when(orderMapper.selectCount(any())).thenReturn(0L);

        assertThat(port.hasActiveByUserId(USER_A)).isFalse();
    }

    @Test
    void hasProcessingRefundByUserIdDelegatesToRefundMapper() {
        when(orderRefundMapper.countProcessingByUserId(USER_A)).thenReturn(1L);

        assertThat(port.hasProcessingRefundByUserId(USER_A)).isTrue();
        verify(orderRefundMapper).countProcessingByUserId(USER_A);
    }

    @Test
    void hasProcessingRefundByUserIdReturnsFalseWhenNone() {
        when(orderRefundMapper.countProcessingByUserId(USER_A)).thenReturn(0L);

        assertThat(port.hasProcessingRefundByUserId(USER_A)).isFalse();
    }
}