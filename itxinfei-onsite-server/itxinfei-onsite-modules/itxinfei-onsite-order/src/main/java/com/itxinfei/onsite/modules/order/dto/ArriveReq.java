/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师到达请求（08 §3.5 `POST /api/v1/therapist/order/{orderNo}/arrive`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

/**
 * 技师到达请求（08 §3.5 `POST /api/v1/therapist/order/{orderNo}/arrive`）。
 *
 * <p>25 §4 校验：GPS 距离≤300m（01 §4.3）+ 拍照；M1 距离校验后置（M2 接腾讯地图）。
 *
 * @param longitude 经度
 * @param latitude  纬度
 * @param image     到达拍照凭证（URL）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ArriveReq(

        @NotNull BigDecimal longitude,

        @NotNull BigDecimal latitude,

        String image
) {
}