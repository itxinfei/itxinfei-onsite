/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单状态变更日志 Mapper（07 §2 `order_status_log` 表）。
 */
package com.itxinfei.onsite.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.order.entity.OrderStatusLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单状态变更日志 Mapper（07 §2 `order_status_log` 表）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface OrderStatusLogMapper extends BaseMapper<OrderStatusLog> {
}