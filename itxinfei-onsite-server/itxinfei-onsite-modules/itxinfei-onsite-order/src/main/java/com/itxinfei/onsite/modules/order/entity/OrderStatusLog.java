/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单状态变更日志实体（07 §2 `order_status_log` 表）。
 */
package com.itxinfei.onsite.modules.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 订单状态变更日志实体（07 §2 `order_status_log` 表）。
 *
 * <p>每次状态迁移必留痕（25 §5.1 步骤 5）；event 取值对齐
 * {@link com.itxinfei.onsite.modules.order.enums.OrderEvent#getLogName()}。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("order_status_log")
public class OrderStatusLog {

    /** 日志 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单 ID。 */
    private Long orderId;

    /** 迁移前状态（首次创建为 null）。 */
    private Integer fromStatus;

    /** 迁移后状态。 */
    private Integer toStatus;

    /** 转换事件名（pay/assign/grab/depart/arrive/start/complete/confirm_start 等，25 §2.1）。 */
    private String event;

    /** 操作方类型：1 用户 / 2 商户 / 3 技师 / 4 运营 / 5 系统。 */
    private Integer operatorType;

    /** 操作方 ID（系统操作为 null）。 */
    private Long operatorId;

    /** 原因/备注（取消原因、审核意见等）。 */
    private String reason;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private java.time.LocalDateTime createdAt;
}