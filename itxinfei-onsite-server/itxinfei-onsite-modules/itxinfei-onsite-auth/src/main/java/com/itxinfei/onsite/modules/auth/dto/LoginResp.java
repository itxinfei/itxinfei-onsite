/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：登录响应（08 §2.1 mini-login / mobile-login 共用出参结构）。
 */
package com.itxinfei.onsite.modules.auth.dto;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 登录响应（08 §2.1 mini-login / mobile-login 共用出参结构）。
 *
 * @param token       Sa-Token 令牌
 * @param expiresIn   token 剩余有效秒数（O-38①：StpLogic.getTokenTimeout() 动态回填，禁硬编码）
 * @param isNewUser   是否新注册用户
 * @param userId      用户 ID（雪花，出参序列化为 String，10 §2）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record LoginResp(
        String token,
        @JsonSerialize(using = ToStringSerializer.class)
        Long expiresIn,
        Boolean isNewUser,
        String userId
) {
}
