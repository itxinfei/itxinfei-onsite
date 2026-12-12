/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师已绑定服务项目响应（08 §3.8 GET /api/v1/therapist/services）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 技师已绑定服务项目响应（08 §3.8 GET /api/v1/therapist/services）。
 *
 * <p>effectivePrice = customPrice 非空 ? customPrice : 项目默认价。
 * 金额一律分转 String 输出（10 §1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "技师已绑定服务项目")
public record TherapistServiceResp(
        @JsonSerialize(using = ToStringSerializer.class)
        @Schema(description = "服务项目 ID")
        Long serviceId,

        @Schema(description = "项目名称")
        String name,

        @Schema(description = "项目默认价格（分，String）")
        String defaultPrice,

        @Schema(description = "技师自定义价格（分，String）；null=沿用默认价")
        String customPrice,

        @Schema(description = "生效价格（分，String）= customPrice ?: defaultPrice")
        String effectivePrice,

        @Schema(description = "项目时长（分钟）")
        Integer durationMin,

        @Schema(description = "是否对 C 端可见：1 可见 / 0 隐藏")
        Integer isVisible
) {
}