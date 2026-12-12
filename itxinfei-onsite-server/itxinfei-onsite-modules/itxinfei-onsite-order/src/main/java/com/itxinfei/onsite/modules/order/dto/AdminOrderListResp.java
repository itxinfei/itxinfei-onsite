/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端全量订单列表项响应（08 §5.6 GET /api/v1/admin/order/list）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 运营端全量订单列表项响应（08 §5.6 GET /api/v1/admin/order/list）。
 *
 * <p>字段投影自 07 §2 `order` 表列；金额分制出参 String、Long ID 出参 String（10 §1/§2）。
 * 不输出 user_mobile 明文（13 安全负面清单 PII 脱敏）。
 *
 * @param orderNo     订单编号
 * @param userId      下单用户 ID
 * @param therapistId 接单技师 ID（未派单为 null）
 * @param merchantId  接单商户 ID
 * @param status      状态值（0-13，25 §1.1）
 * @param statusLabel 状态中文
 * @param payAmount   实付金额（分，String）
 * @param appointTime 预约时间
 * @param createdAt   创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminOrderListResp(

        String orderNo,

        String userId,

        String therapistId,

        String merchantId,

        Integer status,

        String statusLabel,

        String payAmount,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime appointTime,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}
