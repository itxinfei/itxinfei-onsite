/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：轨迹点契约 DTO（sos-alert 证据包 track_snapshot，44 §8.3）。
 */
package com.itxinfei.onsite.modules.order.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 轨迹点契约 DTO（sos-alert 证据包 track_snapshot：{lng, lat, ts}，44 §8.3）。
 *
 * @param longitude 经度
 * @param latitude  纬度
 * @param createdAt 轨迹写入时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TrackPointDTO(
        BigDecimal longitude,
        BigDecimal latitude,
        LocalDateTime createdAt
) {
}
