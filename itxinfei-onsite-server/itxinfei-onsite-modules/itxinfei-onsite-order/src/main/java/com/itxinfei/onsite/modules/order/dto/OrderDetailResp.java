/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单详情响应（08 §2.5 `GET /api/v1/user/order/{orderNo}`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 订单详情响应（08 §2.5 `GET /api/v1/user/order/{orderNo}`）。
 *
 * <p>ID 转 String、金额转 String（AGENTS §3.8 / 10 §1）。
 * addressSnapshot 为下单时冻结的 JSON 原文，前端自行展开。
 *
 * @param orderNo         订单编号
 * @param status          状态值（0-13）
 * @param statusLabel     状态中文
 * @param confirmStatus   G9 验收子态（0未确认/1用户确认中/2用户已确认/3超时默认通过，07 order.confirm_status；
 *                        null 视为 0。前端「服务验收」页据此渲染三阶段，confirm-start/end 幂等口径见 08 §2.5）
 * @param serviceId       服务项目 ID
 * @param serviceName     项目名（冗余自下单时）
 * @param duration        时长分钟
 * @param amount          订单金额（分）
 * @param travelFee       出行费（分）
 * @param discountAmount  优惠抵扣（分）
 * @param payAmount       实付金额（分）
 * @param appointTime     预约时间
 * @param therapistId     技师 ID（未派单为 null）
 * @param merchantId      商户 ID
 * @param addressSnapshot 地址快照 JSON
 * @param userRemark      用户备注
 * @param cancelReason    取消原因
 * @param payTime         支付时间
 * @param confirmStartTime G9 用户发起验收时间（confirm-start 写入，未发起为 null，07 order.confirm_start_time）
 * @param confirmEndTime   G9 用户确认通过时间（confirm-end / 超时默认通过写入，未完成为 null，07 order.confirm_end_time）
 * @param createdAt       创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OrderDetailResp(

        String orderId,

        String orderNo,

        Integer status,

        String statusLabel,

        Integer confirmStatus,

        String serviceId,

        String serviceName,

        Integer duration,

        String amount,

        String travelFee,

        String discountAmount,

        String payAmount,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime appointTime,

        String therapistId,

        String merchantId,

        String addressSnapshot,

        String userRemark,

        String cancelReason,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime payTime,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime confirmStartTime,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime confirmEndTime,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}