/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师入驻申请请求（08 §3.2 POST /api/v1/therapist/onboarding/submit）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 技师入驻申请请求（08 §3.2 POST /api/v1/therapist/onboarding/submit）。
 *
 * <p>merchantId 非空=企业商户技师绑定（Service 层校验商户归属与状态）；
 * null=个体技师。qualificationIds 为先调 quality 上传拿到的资质记录 ID。
 * idCard M1 明文传输存储，M2 接密钥中心走 AES 加密（26 §3）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OnboardingSubmitReq(
        @NotBlank(message = "技师姓名不能为空")
        @Size(max = 32, message = "技师姓名长度不能超过 32")
        String name,

        @NotNull(message = "性别不能为空")
        @Min(value = 1, message = "性别取值非法")
        @Max(value = 2, message = "性别取值非法")
        Integer gender,

        @NotBlank(message = "联系电话不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String mobile,

        @NotBlank(message = "身份证号不能为空")
        @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$",
                message = "身份证号格式不正确")
        String idCard,

        @NotNull(message = "服务城市不能为空")
        @Min(value = 1, message = "城市 ID 取值非法")
        Integer cityId,

        /** 所属商户 ID；企业商户技师必填，个体为 null。 */
        Long merchantId,

        /** 服务半径（km）。 */
        @Min(value = 1, message = "服务半径取值非法")
        @Max(value = 100, message = "服务半径取值非法")
        Integer serviceRadius,

        @Size(max = 2000, message = "简介长度不能超过 2000")
        String intro,

        @Size(max = 256, message = "专长标签长度不能超过 256")
        String skills,

        /** 已上传资质记录 ID（雪花 ID，String 数组）。 */
        List<String> qualificationIds
) {
}