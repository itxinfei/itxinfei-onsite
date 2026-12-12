/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：实名认证入参（08 §2.1 `POST /api/v1/user/auth/real-name`）。
 */
package com.itxinfei.onsite.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 实名认证入参（08 §2.1 `POST /api/v1/user/auth/real-name`）。
 *
 * @param realName 姓名
 * @param idCardNo 身份证号（18 位）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record RealNameReq(
        @NotBlank(message = "姓名不能为空") String realName,
        @NotBlank(message = "身份证号不能为空")
        @Pattern(regexp = "^\\d{17}[\\dXx]$", message = "身份证号格式不正确") String idCardNo
) {
}
