/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师发起加钟（补差价单）出参（08 §3.5）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 技师发起加钟（补差价单）出参（08 §3.5）。
 *
 * <p>补差价单创建后处于待支付，需用户 C 端
 * {@code POST /api/v1/user/order/{orderNo}/extend-confirm} 确认支付后生效（5→5 自环）。
 *
 * @param orderNo    订单编号
 * @param addMinutes 追加时长（分钟）
 * @param amount     补差价金额（分，String 出参，10 §1）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ExtendResp(
        String orderNo,
        Integer addMinutes,
        String amount
) {
}
