/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：进行中订单契约 DTO（C 端 sos-alert 族 / 行程分享面板用，08 §5.28）。
 */
package com.itxinfei.onsite.modules.order.api.dto;

import java.time.LocalDateTime;

/**
 * 进行中订单契约 DTO（C 端 sos-alert 族 / 行程分享面板用，08 §5.28）。
 *
 * @param orderId         订单 ID
 * @param orderNo         订单编号
 * @param userId          用户 ID（G21 偏离巡检工单/安全事件归属，08 §5.29）
 * @param status          订单状态值（2/3/4/5）
 * @param appointTime     预约/期望服务时间（行程分享 ETA 口径）
 * @param addressSnapshot 地址快照（下单时固化）
 * @param therapistId     技师 ID
 * @param serviceId       服务项 ID
 * @param serviceName     服务项名称（CatalogApi 富化）
 * @param therapistName   技师姓名（TherapistApi 富化）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ActiveOrderDTO(
        Long orderId,
        String orderNo,
        Long userId,
        Integer status,
        LocalDateTime appointTime,
        String addressSnapshot,
        Long therapistId,
        Long serviceId,
        String serviceName,
        String therapistName
) {
}
