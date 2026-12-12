/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师绑定服务项目请求（08 §3.8 POST /api/v1/therapist/services/bind）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

/**
 * 技师绑定服务项目请求（08 §3.8 POST /api/v1/therapist/services/bind）。
 *
 * <p>批量绑定：serviceIds 逐条校验存在且上架（30010），
 * 已绑定记录幂等跳过（30004 仅在显式重复绑定时抛出，
 * 批量场景跳过已存在项以保原子性）。customPrice 为空则沿用项目默认价。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ServiceBindReq(
        @NotEmpty(message = "服务项目列表不能为空")
        List<@Positive(message = "项目 ID 须为正整数") Long> serviceIds,

        /** 自定义价格（分）；null=沿用项目默认价。 */
        @Positive(message = "自定义价格须为正数")
        Long customPrice
) {
}