/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户子账号登录请求（08 §4.1 POST /api/v1/merchant/auth/login）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 商户子账号登录请求（08 §4.1 POST /api/v1/merchant/auth/login）。
 *
 * <p>loginId = merchant_staff.id（StpMerchantUtil 多账号体系）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantLoginReq(
        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
        String mobile,

        @NotBlank(message = "密码不能为空")
        @Size(min = 6, max = 32, message = "密码长度须为 6-32 位")
        String password
) {
}