/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端退款工单列表项响应（08 §5.6 GET /api/v1/admin/refund/list）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 运营端退款工单列表项响应（08 §5.6 GET /api/v1/admin/refund/list）。
 *
 * <p>字段投影自 07 §2 `order_refund` 表列；金额分制出参 String、Long ID 出参 String（10 §1/§2）。
 *
 * @param id           退款单 ID
 * @param orderNo      订单编号
 * @param refundNo     退款单号
 * @param refundAmount 退款金额（分，String）
 * @param reason       退款原因
 * @param refundType   退款类型：1 全额 / 2 部分
 * @param status       状态：0 申请 / 1 审核通过 / 2 打款中 / 3 退款成功 / 4 驳回
 * @param auditUser    审核人
 * @param createdAt    创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminRefundResp(

        String id,

        String orderNo,

        String refundNo,

        String refundAmount,

        String reason,

        Integer refundType,

        Integer status,

        String auditUser,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}
