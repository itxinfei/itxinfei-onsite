package com.xinfei.xfdj.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.order.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单服务项 Mapper（07 §2 `order_item` 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}