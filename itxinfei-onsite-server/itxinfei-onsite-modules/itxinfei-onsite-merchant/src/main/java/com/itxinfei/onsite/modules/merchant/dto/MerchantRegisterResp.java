/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户入驻申请响应（08 §4.1）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

/**
 * 商户入驻申请响应（08 §4.1）。
 *
 * @param merchantId 商户 ID（转 String 防前端 Long 精度丢失）
 * @param status     商户状态：0 待审核（08 §4.1 响应约定）
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantRegisterResp(
        String merchantId,
        Integer status
) {
}