/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：退款申请响应（08 §2.5 `POST /api/v1/user/order/{orderNo}/refund-apply`）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 退款申请响应（08 §2.5 `POST /api/v1/user/order/{orderNo}/refund-apply`）。
 *
 * @param refundNo     退款单号（RF + yyMMdd + 6 位日序列）
 * @param refundAmount 退款金额试算（分，String 出参，10 §1）
 * @param status       退款单状态（0 申请，07 order_refund.status）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record RefundApplyResp(

        String refundNo,

        String refundAmount,

        Integer status
) {
}