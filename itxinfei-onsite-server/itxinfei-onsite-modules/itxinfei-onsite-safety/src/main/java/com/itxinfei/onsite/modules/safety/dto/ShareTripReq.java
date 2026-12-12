/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端行程分享请求（08 §5.28 user/safety/share-trip）。
 */
package com.itxinfei.onsite.modules.safety.dto;

import java.math.BigDecimal;

/**
 * C 端行程分享请求（08 §5.28 user/safety/share-trip）。
 *
 * <p>GPS 可空：分享短信的实时位置回退取最近轨迹点，仍无则仅分享姓名+ETA。
 *
 * @param longitude 当前经度（可空）
 * @param latitude  当前纬度（可空）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ShareTripReq(
        BigDecimal longitude,
        BigDecimal latitude
) {
}
