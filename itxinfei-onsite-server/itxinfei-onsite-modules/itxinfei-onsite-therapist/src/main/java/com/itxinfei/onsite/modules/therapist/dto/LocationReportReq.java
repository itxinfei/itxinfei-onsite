/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师 GPS 位置上报请求（08 §3.5 / §7.1 POST /api/v1/therapist/location/report）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * 技师 GPS 位置上报请求（08 §3.5 / §7.1 POST /api/v1/therapist/location/report）。
 *
 * <p>每 30s 后台定时上报；orderNo 可选（履约伴随上报时携带，
 * M2 用于历史轨迹关联订单）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record LocationReportReq(
        @NotNull(message = "经度不能为空")
        @DecimalMin(value = "-180.0", message = "经度范围 -180~180")
        @DecimalMax(value = "180.0", message = "经度范围 -180~180")
        BigDecimal longitude,

        @NotNull(message = "纬度不能为空")
        @DecimalMin(value = "-90.0", message = "纬度范围 -90~90")
        @DecimalMax(value = "90.0", message = "纬度范围 -90~90")
        BigDecimal latitude,

        /** 关联订单号（可选；履约伴随上报时携带，M2 历史轨迹关联）。 */
        String orderNo
) {
}