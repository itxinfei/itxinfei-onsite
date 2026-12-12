/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：安全事件实体（07 序号 63 `safety_event` 表）。
 */
package com.itxinfei.onsite.modules.safety.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 安全事件实体（07 序号 63 `safety_event` 表，V1 基线已落地）。
 *
 * <p>报警子态 9d 持久化载体（07 表注；20 §6.3 + 25 §1.1 引用）；
 * event_type：0 SOS 一键报警 / 1 GPS 跳帧 / 2 GPS 偏离 / 3 到达超时 / 4 用户投诉安全 / 5 技师异常上报；
 * priority：0 P0 / 1 P1 / 2 P2 / 3 P3；status：0 待处理 / 1 处理中 / 2 已处置 / 3 已归档。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("safety_event")
public class SafetyEvent {

    /** 安全事件 ID（雪花，MP ASSIGN_ID 应用侧生成）。 */
    private Long id;

    /** 关联订单 ID。 */
    private Long orderId;

    /** 触发用户 ID。 */
    private Long userId;

    /** 关联技师 ID。 */
    private Long therapistId;

    /** 事件类型：0 SOS/1 GPS 跳帧/2 GPS 偏离/3 到达超时/4 用户投诉安全/5 技师异常上报。 */
    private Integer eventType;

    /** 优先级：0 P0/1 P1/2 P2/3 P3。 */
    private Integer priority;

    /** 证据包 IM 最近 50 条消息快照（JSON；M1 无 IM 真通道，置 null）。 */
    private String evidenceIm;

    /** 证据包最近 5 张图片 URL（JSON；M1 置 null）。 */
    private String evidenceImages;

    /** GPS 快照 {longitude, latitude, accuracy, speed, timestamp}（JSON）。 */
    private String gpsSnapshot;

    /** 最近 5min 轨迹 [{lng, lat, ts}]（JSON）。 */
    private String trackSnapshot;

    /** 处置状态：0 待处理/1 处理中/2 已处置/3 已归档。 */
    private Integer status;

    /** 处理人（运营 ID）。 */
    private Long handlerId;

    /** 处置时间。 */
    private LocalDateTime handledAt;

    /** 处置结果摘要。 */
    private String handleResult;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 软删标记：0 正常/1 删除。 */
    private Integer deleted;
}
