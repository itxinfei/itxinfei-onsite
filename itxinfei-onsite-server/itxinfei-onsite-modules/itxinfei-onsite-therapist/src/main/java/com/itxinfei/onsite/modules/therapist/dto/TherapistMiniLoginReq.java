/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端小程序微信一键登录入参（08 §3.1 `POST /api/v1/therapist/auth/mini-login`）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 技师端小程序微信一键登录入参（08 §3.1 `POST /api/v1/therapist/auth/mini-login`）。
 *
 * @param code     微信 js_code（M1 Mock：直接派生 openid，不调真实微信 API）
 * @param nickname 昵称
 * @param avatar   头像 URL
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistMiniLoginReq(
        @NotBlank(message = "code 不能为空") String code,
        String nickname,
        String avatar
) {
}
