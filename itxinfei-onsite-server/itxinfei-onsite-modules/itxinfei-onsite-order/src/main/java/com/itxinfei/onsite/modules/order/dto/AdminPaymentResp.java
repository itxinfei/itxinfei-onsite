/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端支付流水响应（08 §5.7 GET /api/v1/admin/finance/payments）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 运营端支付流水响应（08 §5.7 GET /api/v1/admin/finance/payments）。
 *
 * <p>字段投影自 07 §2.6 `pay_record` 表列；金额分制出参 String、Long ID 出参 String（10 §1/§2）。
 *
 * @param id          记录 ID
 * @param payNo       本地支付流水
 * @param orderNo     订单编号
 * @param payAmount   支付金额（分，String）
 * @param payType     支付类型：1 微信支付
 * @param payStatus   支付状态：0 待支付 / 1 支付中 / 2 成功 / 3 失败 / 4 关闭
 * @param thirdPayNo  第三方流水号
 * @param paidAt      支付完成时间
 * @param createdAt   创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminPaymentResp(

        String id,

        String payNo,

        String orderNo,

        String payAmount,

        Integer payType,

        Integer payStatus,

        String thirdPayNo,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime paidAt,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}
