/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户子账号新增/编辑请求（08 §4.7 POST/PUT /api/v1/merchant/staff）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 商户子账号新增/编辑请求（08 §4.7 POST/PUT /api/v1/merchant/staff）。
 *
 * <p>新增（create）：password 必填，Service 层校验非空。
 * 编辑（update）：password 传 null 表示不修改密码。
 *
 * <p>密码口径（O-113）：新增/修改经 BCrypt.hashpw（强度 10）落库，与 admin 侧一致（26 §1.2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record StaffSaveReq(
        @NotBlank(message = "姓名不能为空")
        @Size(max = 32, message = "姓名长度不能超过 32")
        String name,

        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String mobile,

        @NotNull(message = "角色不能为空")
        @Min(value = 1, message = "角色取值非法")
        @Max(value = 3, message = "角色取值非法")
        Integer role,

        /** 新增必填（Service 校验）；编辑 null=不改密码。 */
        @Size(min = 6, max = 32, message = "密码长度须为 6-32 位")
        String password,

        /** 状态：0 禁用 / 1 正常；新增时 null 默认 1。 */
        @Min(value = 0, message = "状态取值非法")
        @Max(value = 1, message = "状态取值非法")
        Integer status
) {
}