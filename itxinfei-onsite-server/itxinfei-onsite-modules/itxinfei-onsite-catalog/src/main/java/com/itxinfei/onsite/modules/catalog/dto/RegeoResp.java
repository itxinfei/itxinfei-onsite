/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：逆地理编码响应（08 §6.4 common/location/regeo，M1 Mock）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.math.BigDecimal;

/**
 * 逆地理编码响应（08 §6.4 common/location/regeo）。
 *
 * <p>M1 Mock 口径：无地图 SDK（腾讯位置服务 M2，11 §10 外部依赖），
 * 返回占位行政区划 + 坐标回显；M2 接真实逆地理后字段口径不变。
 *
 * @param province  省
 * @param city      市
 * @param district  区县
 * @param address   详细地址
 * @param longitude 经度（入参回显）
 * @param latitude  纬度（入参回显）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record RegeoResp(
        String province,
        String city,
        String district,
        String address,
        BigDecimal longitude,
        BigDecimal latitude
) {
}
