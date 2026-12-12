/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：T+1 分账触发响应（08 §5.12 admin/order/{orderNo}/trigger-split）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

/**
 * T+1 分账触发成功响应（08 §5.12 成功响应样例字段）。
 *
 * @param orderNo            订单编号
 * @param status             订单状态值（成功=13 已分账）
 * @param channelSerialNo    通道流水号（channelTxnId；M1 Mock 生成）
 * @param splitAmount        分账金额（分，佣金基数，String 出参，10 §1）
 * @param platformCommission 平台佣金（分，String 出参，10 §1）
 * @param splitTime          分账完成时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SplitTriggerResp(
        String orderNo,
        Integer status,
        String channelSerialNo,
        String splitAmount,
        String platformCommission,
        LocalDateTime splitTime
) {
}
