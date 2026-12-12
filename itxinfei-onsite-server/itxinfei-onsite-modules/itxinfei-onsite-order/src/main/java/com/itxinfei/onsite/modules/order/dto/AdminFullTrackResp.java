/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端完整履约轨迹响应（08 §5.6 GET /api/v1/admin/order/{orderNo}/full-track）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 运营端完整履约轨迹响应（08 §5.6 GET /api/v1/admin/order/{orderNo}/full-track）。
 *
 * <p>在 C 端 track（08 §2.7）基础上补齐 order_status_log 状态变更留痕（25 §5.1 纪律），
 * 字段投影自 07 §2 `order_track` / `order_status_log` 表列。
 *
 * @param orderNo    订单编号
 * @param status     当前状态值（0-13）
 * @param tracks     履约轨迹点（按创建时间升序）
 * @param statusLogs 状态变更日志（按创建时间升序）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminFullTrackResp(

        String orderNo,

        Integer status,

        List<TrackPointResp> tracks,

        List<StatusLogItem> statusLogs
) {

    /**
     * 状态变更日志项（07 §2 `order_status_log` 列投影）。
     *
     * @param fromStatus   迁移前状态（首次创建为 null）
     * @param toStatus     迁移后状态
     * @param event        转换事件名（OrderEvent#getLogName）
     * @param operatorType 操作方类型：1 用户 / 2 商户 / 3 技师 / 4 运营 / 5 系统
     * @param operatorId   操作方 ID
     * @param reason       原因/备注
     * @param createdAt    记录时间
     */
    public record StatusLogItem(
            Integer fromStatus,
            Integer toStatus,
            String event,
            Integer operatorType,
            String operatorId,
            String reason,
            @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
    ) {
    }
}
