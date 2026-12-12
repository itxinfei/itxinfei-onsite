/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师最新坐标契约 DTO（G21 偏离巡检，08 §5.29）。
 */
package com.itxinfei.onsite.modules.therapist.api.dto;

import java.math.BigDecimal;

/**
 * 技师最新坐标契约 DTO（G21 偏离巡检用，08 §5.29 off-route-alert）。
 *
 * <p>数据源 Redis GEO {@code itxinfei-onsite:therapist:geo}（location/report GEOADD，M1 Mock 无 MySQL 双写）；
 * 技师从未上报时返回 null（调用方跳过该单，不误报）。
 *
 * @param longitude 经度
 * @param latitude  纬度
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record LocationPointDTO(
        BigDecimal longitude,
        BigDecimal latitude
) {
}
