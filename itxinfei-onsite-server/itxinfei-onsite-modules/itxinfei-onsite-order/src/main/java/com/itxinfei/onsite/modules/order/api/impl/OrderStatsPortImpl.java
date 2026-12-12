/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单统计端口实现（PIPL 后三接口消费，O-65 M1 后行批次）。
 */
package com.itxinfei.onsite.modules.order.api.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderRefundMapper;
import com.itxinfei.onsite.modules.user.port.OrderStatsPort;
import org.springframework.stereotype.Service;

/**
 * 订单统计端口实现（PIPL 后三接口消费，O-65 M1 后行批次）。
 *
 * <p>实现 user 模块定义的 {@link OrderStatsPort} 消费端口（依赖倒置解循环：
 * order → user 已有依赖方向，user 不可反向依赖 order，端口定义在消费方、实现在提供方）。
 * 归 itxinfei-onsite-order 模块所有，直接注入本域 Mapper（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class OrderStatsPortImpl implements OrderStatsPort {

    /** 终态状态值（11 已退款 / 12 已取消 / 13 已分账，25 §1.1）。 */
    private static final List<Integer> TERMINAL_STATUS = List.of(
            OrderStatus.REFUNDED.getValue(),
            OrderStatus.CANCELED.getValue(),
            OrderStatus.SPLIT_DONE.getValue());

    private final OrderMapper orderMapper;
    private final OrderRefundMapper orderRefundMapper;

    public OrderStatsPortImpl(OrderMapper orderMapper, OrderRefundMapper orderRefundMapper) {
        this.orderMapper = orderMapper;
        this.orderRefundMapper = orderRefundMapper;
    }

    @Override
    public long countByUserId(Long userId) {
        return orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId));
    }

    @Override
    public boolean hasActiveByUserId(Long userId) {
        return orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .notIn(Order::getStatus, TERMINAL_STATUS)) > 0;
    }

    @Override
    public boolean hasProcessingRefundByUserId(Long userId) {
        return orderRefundMapper.countProcessingByUserId(userId) > 0;
    }
}