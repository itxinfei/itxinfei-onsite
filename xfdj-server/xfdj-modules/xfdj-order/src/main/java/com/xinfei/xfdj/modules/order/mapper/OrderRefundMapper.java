package com.xinfei.xfdj.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.order.entity.OrderRefund;
import org.apache.ibatis.annotations.Mapper;

/**
 * 退款单 Mapper（07 §2 `order_refund` 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface OrderRefundMapper extends BaseMapper<OrderRefund> {
}