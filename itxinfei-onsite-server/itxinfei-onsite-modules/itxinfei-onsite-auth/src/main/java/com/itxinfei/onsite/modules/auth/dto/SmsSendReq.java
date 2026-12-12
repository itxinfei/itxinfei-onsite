/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：发送短信验证码入参（08 §2.1 `POST /api/v1/user/auth/sms-send`）。
 */
package com.itxinfei.onsite.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 发送短信验证码入参（08 §2.1 `POST /api/v1/user/auth/sms-send`）。
 *
 * @param mobile 手机号
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SmsSendReq(
        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确") String mobile
) {
}
