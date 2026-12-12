/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端手机号 + 验证码登录入参（08 §3.1 `POST /api/v1/therapist/auth/login`）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 技师端手机号 + 验证码登录入参（08 §3.1 `POST /api/v1/therapist/auth/login`）。
 *
 * @param mobile 手机号
 * @param code   短信验证码
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistLoginReq(
        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确") String mobile,
        @NotBlank(message = "验证码不能为空") String code
) {
}
