/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：Mock 支付请求（08 §2.6 M1 Mock 通道终裁：模拟微信 JSAPI 下单）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Mock 支付请求（08 §2.6 M1 Mock 通道终裁：模拟微信 JSAPI 下单）。
 *
 * <p>M1 返回 Mock 收银台跳转参数；M2 切换真实微信收付通（15 §8）。
 *
 * @param orderNo 订单编号
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MockPayReq(

        @NotBlank String orderNo
) {
}