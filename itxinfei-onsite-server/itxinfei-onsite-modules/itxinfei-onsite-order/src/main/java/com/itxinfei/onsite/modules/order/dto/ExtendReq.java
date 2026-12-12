/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师发起加钟（补差价单）入参（08 §3.5 POST /api/v1/therapist/order/{orderNo}/extend）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 技师发起加钟（补差价单）入参（08 §3.5 POST /api/v1/therapist/order/{orderNo}/extend）。
 *
 * <p>加钟差价按原服务项目单价折算（38 §3.4 / 37 v1.1 判例：无 add-time 接口、
 * 无独立加钟配置键），因此入参只需追加分钟数。
 *
 * @param addMinutes 追加服务时长（分钟，15 的整数倍，15–180）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ExtendReq(
        @NotNull(message = "加钟时长不能为空")
        @Min(value = 15, message = "加钟时长不得少于 15 分钟")
        @Max(value = 180, message = "加钟时长不得超过 180 分钟")
        Integer addMinutes
) {
}
