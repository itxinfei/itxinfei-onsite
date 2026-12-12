/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：Mock 支付回调请求（08 §6.1 Mock 模式：复用同一幂等/状态推进代码路径）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Mock 支付回调请求（08 §6.1 Mock 模式：复用同一幂等/状态推进代码路径）。
 *
 * <p>M1 跳过验签，M2 切换为标准微信支付回调格式后本 DTO 整体替换（15 §8）。
 *
 * @param orderNo 订单编号
 * @param payNo   Mock 支付流水号（幂等键，同 MockPayResp.payNo）
 * @param amount  支付金额（分，与订单 payAmount 比对）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record PayCallbackMockReq(

        @NotBlank String orderNo,

        @NotBlank String payNo,

        @NotNull Long amount
) {
}