/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：站内通知实体（07 v1.23 §2 notification 表）。
 */
package com.itxinfei.onsite.modules.user.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 站内通知实体（07 v1.23 §2 {@code notification} 表）。
 *
 * <p>归 itxinfei-onsite-user 模块所有。G14 消息中心数据载体，五类 Tab 权威真源（07 行900 注）：
 * 1=售后(after_sale)/2=系统(system)/3=活动(activity)/4=工单(ticket)/5=退款(refund)，
 * 与 08 §2.9 通知 3 接口、30 §9.9 通知中心、14 §3 notification_type 种子（id120-124）五类一致。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("notification")
public class Notification {

    /** 通知 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 接收方类型：1用户/2技师/3运营（07 行898）。C 端接口仅消费 recipient_type=1。 */
    private Integer recipientType;

    /** 接收方 ID（用户 ID）。 */
    private Long recipientId;

    /** 通知类型：1=售后/2=系统/3=活动/4=工单/5=退款（G14 五类 Tab 权威真源）。 */
    private Integer type;

    /** 通知标题。 */
    private String title;

    /** 通知正文。 */
    private String body;

    /** 跳转路径（可空）。 */
    private String link;

    /** 已读标记：0未读/1已读。 */
    private Integer isRead;

    /** 已读时间（置已读时回写）。 */
    private LocalDateTime readAt;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}
