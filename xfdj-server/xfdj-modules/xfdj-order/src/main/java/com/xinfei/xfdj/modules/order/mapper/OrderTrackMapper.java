package com.xinfei.xfdj.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.order.entity.OrderTrack;
import org.apache.ibatis.annotations.Mapper;

/**
 * 履约轨迹 Mapper（07 §2 `order_track` 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface OrderTrackMapper extends BaseMapper<OrderTrack> {
}