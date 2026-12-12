/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端登录响应（08 §3.1 login / mini-login 共用出参结构）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

/**
 * 技师端登录响应（08 §3.1 login / mini-login 共用出参结构）。
 *
 * @param token       Sa-Token 令牌
 * @param expiresIn   token 剩余有效秒数（O-38①：StpLogic.getTokenTimeout() 动态回填，禁硬编码）
 * @param isNew       是否新创建技师草稿
 * @param therapistId 技师 ID（雪花，出参序列化为 String，10 §2）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistLoginResp(
        String token,
        Long expiresIn,
        Boolean isNew,
        String therapistId
) {
}
