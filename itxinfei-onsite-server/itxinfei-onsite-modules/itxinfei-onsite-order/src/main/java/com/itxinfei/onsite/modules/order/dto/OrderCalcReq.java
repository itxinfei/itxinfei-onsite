/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：费用试算请求（08 §2.5 `POST /api/v1/user/order/calc`，不下单）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotNull;

/**
 * 费用试算请求（08 §2.5 `POST /api/v1/user/order/calc`，不下单）。
 *
 * @param serviceId       服务项目 ID
 * @param therapistId     指定技师 ID（可选）
 * @param appointTime     预约时间
 * @param addressId       用户地址 ID（算出行费用）
 * @param couponId        优惠券 ID（可选）
 * @param durationMinutes 时长分钟（可选，从 service.durations JSON 档位中选）
 * @param sceneType       服务场景（可选：1 家庭/2 酒店/3 写字楼/4 医院/5 其他，影响出行费加价）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OrderCalcReq(

        @NotNull Long serviceId,

        Long therapistId,

        @NotNull @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime appointTime,

        @NotNull Long addressId,

        Long couponId,

        Integer durationMinutes,

        Integer sceneType
) {
}