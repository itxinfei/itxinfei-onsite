/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：撤回同意请求（08 §2.9 PUT /api/v1/user/privacy/consent-revoke）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

/**
 * 撤回同意请求（08 §2.9 {@code PUT /api/v1/user/privacy/consent-revoke}）。
 *
 * <p>撤回即时生效、不影响基础服务；同步标记 {@code user.consent_status} + 写 {@code consent_log} 审计（19 §7）。
 *
 * @param consentTypes 授权类型列表：1=营销推送 / 2=画像分析 / 3=位置采集（07 v1.24）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ConsentRevokeReq(

        @NotEmpty @Size(max = 3) List<Integer> consentTypes

) {
}