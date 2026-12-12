/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：GPS 轨迹回放响应（08 §5.29 G21 gps-trail）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * GPS 轨迹回放响应（08 §5.29 G21：订单维度 GPS 坐标序列 + 速度 + 时间戳 + 里程）。
 *
 * <p>数据源 order_track 有坐标点（1 出发 / 2 到达 / 9 报警态）；
 * 速度 = 相邻点大圆距离 ÷ 时间差（km/h），totalDistanceKm = Haversine 累计里程。
 * M1 轨迹点稀疏（状态事件驱动），连续轨迹密度随技师端上报频率提升（M2）。
 *
 * @param orderNo         订单编号
 * @param points          轨迹点序列（createdAt 升序）
 * @param totalDistanceKm 总里程（km）
 * @param pointCount      点数量
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record GpsTrailResp(
        String orderNo,
        List<GpsTrailPoint> points,
        BigDecimal totalDistanceKm,
        Integer pointCount
) {
}
