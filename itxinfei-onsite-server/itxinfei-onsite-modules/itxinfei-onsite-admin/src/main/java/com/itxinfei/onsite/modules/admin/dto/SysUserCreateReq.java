/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：创建运营账号请求（08 §5.11 POST /api/v1/admin/sys/user/create）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 创建运营账号请求（08 §5.11 POST /api/v1/admin/sys/user/create）。
 *
 * <p>password 服务端 BCrypt 摘要落 sys_user.password_hash（33 §1.1.1，禁明文）；
 * username 唯一（uk_username），重复由全局处理器归 10002「数据已存在」。
 * roleIds 为雪花 ID，入参兼容 JSON 数字/字符串（Jackson 强转 Long）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SysUserCreateReq(
        @NotBlank(message = "账号不能为空")
        @Size(max = 64, message = "账号长度不能超过 64 位")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 32, message = "密码长度须为 6-32 位")
        String password,

        @Size(max = 32, message = "姓名长度不能超过 32 位")
        String realName,

        @Size(max = 20, message = "手机号长度不能超过 20 位")
        String mobile,

        @Email(message = "邮箱格式不正确")
        @Size(max = 64, message = "邮箱长度不能超过 64 位")
        String email,

        List<Long> roleIds,

        Integer status
) {
}