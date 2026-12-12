/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：已开通城市响应（08 §2.2 GET /api/v1/user/home/cities）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 已开通城市响应（08 §2.2 GET /api/v1/user/home/cities）。
 *
 * <p>数据源 city_open（open_status=1）join region 取城市名（07 §2.12）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "已开通城市")
public record CityResp(
        @Schema(description = "城市 ID（国标行政区划码）")
        Integer cityId,

        @Schema(description = "城市名称")
        String cityName,

        @Schema(description = "商户数")
        Integer merchantCount,

        @Schema(description = "技师数")
        Integer therapistCount
) {
}