/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：Mock 支付响应（08 §2.6 M1 Mock 通道：返回 Mock 收银台跳转参数）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * Mock 支付响应（08 §2.6 M1 Mock 通道：返回 Mock 收银台跳转参数）。
 *
 * <p>M2 切换真实微信收付通后本 DTO 整体替换为 JSAPI prepay 参数（15 §8）。
 *
 * @param payUrl Mock 收银台跳转 URL
 * @param payNo  Mock 支付流水号（回调幂等键）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MockPayResp(

        String payUrl,

        String payNo
) {
}