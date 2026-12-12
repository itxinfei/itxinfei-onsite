/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户子账号登录响应（08 §4.1）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 商户子账号登录响应（08 §4.1）。
 *
 * @param token        Sa-Token 值（type=merchant 账号体系）
 * @param tokenTimeout token 剩余有效期（秒）
 * @param staffId      子账号 ID（转 String）
 * @param merchantId   所属商户 ID（转 String）
 * @param name         子账号姓名
 * @param role         角色：1 店长 / 2 前台 / 3 财务
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantLoginResp(
        String token,
        @JsonSerialize(using = ToStringSerializer.class)
        Long tokenTimeout,
        String staffId,
        String merchantId,
        String name,
        Integer role
) {
}