/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：履约轨迹 Mapper（07 §2 `order_track` 表）。
 */
package com.itxinfei.onsite.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.order.entity.OrderTrack;
import org.apache.ibatis.annotations.Mapper;

/**
 * 履约轨迹 Mapper（07 §2 `order_track` 表）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface OrderTrackMapper extends BaseMapper<OrderTrack> {
}