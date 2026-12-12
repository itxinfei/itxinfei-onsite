/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：微信授权绑定入参（08 §2.1 `POST /api/v1/user/auth/wechat-bind`）。
 */
package com.itxinfei.onsite.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 微信授权绑定入参（08 §2.1 `POST /api/v1/user/auth/wechat-bind`）。
 *
 * @param code 微信授权 code（M1 Mock：派生 openid 绑到当前登录用户）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record WechatBindReq(
        @NotBlank(message = "code 不能为空") String code
) {
}
