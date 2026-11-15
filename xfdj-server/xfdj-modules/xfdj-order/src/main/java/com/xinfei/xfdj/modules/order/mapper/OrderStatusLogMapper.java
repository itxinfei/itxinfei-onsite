package com.xinfei.xfdj.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.order.entity.OrderStatusLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单状态变更日志 Mapper（07 §2 `order_status_log` 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface OrderStatusLogMapper extends BaseMapper<OrderStatusLog> {
}