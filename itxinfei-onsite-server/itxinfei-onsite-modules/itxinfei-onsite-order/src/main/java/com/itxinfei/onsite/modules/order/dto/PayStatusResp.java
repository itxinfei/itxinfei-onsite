/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：支付状态查询出参（08 §2.6 GET /api/v1/user/pay/status）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 支付状态查询出参（08 §2.6 GET /api/v1/user/pay/status）。
 *
 * <p>M1 简化：payStatus 由订单状态机推导（status=0 待支付 → UNPAID，status≥1 → PAID）；
 * M2 接微信支付订单查询接口后以通道侧状态为准（15 §8）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record PayStatusResp(
        /** 订单编号。 */
        String orderNo,
        /** 支付状态：UNPAID 未支付 / PAID 已支付。 */
        String payStatus,
        /** 支付完成时间（yyyy-MM-dd HH:mm:ss，未支付为 null）。 */
        String payTime
) {
}