/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端一键报警请求（08 §5.28 user/safety/sos-alert）。
 */
package com.itxinfei.onsite.modules.safety.dto;

import java.math.BigDecimal;

/**
 * C 端一键报警请求（08 §5.28 user/safety/sos-alert，44 §8.3 SOP）。
 *
 * <p>GPS 可空：客户端定位失败时由服务端回退取最近轨迹点，仍无则快照置空（不阻断报警）。
 *
 * @param longitude 当前经度（可空）
 * @param latitude  当前纬度（可空）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SosAlertReq(
        BigDecimal longitude,
        BigDecimal latitude
) {
}
