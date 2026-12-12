/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：GPS 轨迹点（08 §5.29 G21 gps-trail）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * GPS 轨迹点（08 §5.29 G21：坐标序列 + 速度 + 时间戳）。
 *
 * <p>ID 出参 String（10 §1 精度安全）；speedKmh / distanceFromPrevKm 由相邻点
 * Haversine 大圆距离推算（首个点速度/距离为 0）。
 *
 * @param id                 order_track 行 ID
 * @param eventType          事件类型（07 order_track.event_type：1 出发 / 2 到达 / 9 报警态）
 * @param longitude          经度
 * @param latitude           纬度
 * @param speedKmh           自上一点的平均速度（km/h）
 * @param distanceFromPrevKm 自上一点的距离（km）
 * @param timestamp          上报时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record GpsTrailPoint(
        String id,
        Integer eventType,
        BigDecimal longitude,
        BigDecimal latitude,
        BigDecimal speedKmh,
        BigDecimal distanceFromPrevKm,
        LocalDateTime timestamp
) {
}
