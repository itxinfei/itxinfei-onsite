/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：创建订单响应（08 §2.5 create 出参）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 创建订单响应（08 §2.5 create 出参）。
 *
 * <p>金额单位均为分，BIGINT 出参序列化为 String（10 §1）。
 *
 * @param orderNo        订单编号
 * @param amount         订单金额（分）
 * @param travelFee      出行费（分）
 * @param discountAmount 优惠抵扣（分）
 * @param payAmount      实付金额（分）
 * @param status         订单状态（创建后为 0 待支付）
 * @param payDeadline    支付截止时间（创建后 +15min，25 §1.1）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OrderCreateResp(

        String orderNo,

        String amount,

        String travelFee,

        String discountAmount,

        String payAmount,

        Integer status,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSS") LocalDateTime payDeadline
) {
}