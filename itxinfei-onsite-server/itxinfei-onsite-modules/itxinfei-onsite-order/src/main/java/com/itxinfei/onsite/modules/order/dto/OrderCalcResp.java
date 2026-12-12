/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：费用试算响应（08 §2.5 calc 出参）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 费用试算响应（08 §2.5 calc 出参）。
 *
 * <p>金额单位均为分，BIGINT 出参序列化为 String（10 §1）。
 *
 * @param amount         订单金额（项目原价）
 * @param travelFee      出行费
 * @param discountAmount 优惠抵扣
 * @param payAmount      实付金额（amount + travelFee - discountAmount）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OrderCalcResp(

        String amount,

        String travelFee,

        String discountAmount,

        String payAmount
) {
}