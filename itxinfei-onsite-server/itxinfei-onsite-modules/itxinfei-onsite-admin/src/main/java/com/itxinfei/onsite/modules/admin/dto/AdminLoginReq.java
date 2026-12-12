/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营账号登录请求（08 §5.1 POST /api/v1/admin/auth/login）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 运营账号登录请求（08 §5.1 POST /api/v1/admin/auth/login）。
 *
 * <p>loginId = sys_user.id（StpAdminUtil 多账号体系）；密码服务端 BCrypt 校验（33 §1.1.1）。
 * M1 仅账号密码登录，短信/企微/2FA 属 M2（33 §1.1.1 注、08 无对应契约）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminLoginReq(
        @NotBlank(message = "账号不能为空")
        @Size(max = 64, message = "账号长度不能超过 64 位")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 32, message = "密码长度须为 6-32 位")
        String password
) {
}