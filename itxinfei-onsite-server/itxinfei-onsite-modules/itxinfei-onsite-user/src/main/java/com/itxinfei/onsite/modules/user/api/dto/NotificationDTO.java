/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：站内通知契约 DTO（13 §16.1：api = 接口 + DTO）。
 */
package com.itxinfei.onsite.modules.user.api.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 站内通知契约 DTO（13 §16.1：api = 接口 + DTO）。
 *
 * <p>{@code UserApi#listAnnouncements} 跨模块载体（首页 announcements，08 §2.2）；
 * 字段投影自 07 v1.23 §2 {@code notification} 表，实体仍归 itxinfei-onsite-user 模块内部。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
public class NotificationDTO {

    /** 通知 ID（雪花）。 */
    private Long id;

    /** 接收方类型：1 用户 / 2 技师 / 3 运营。 */
    private Integer recipientType;

    /** 接收方 ID。 */
    private Long recipientId;

    /** 通知类型：1 售后 / 2 系统 / 3 活动 / 4 工单 / 5 退款。 */
    private Integer type;

    /** 通知标题。 */
    private String title;

    /** 通知正文。 */
    private String body;

    /** 跳转路径（可空）。 */
    private String link;

    /** 已读标记：0 未读 / 1 已读。 */
    private Integer isRead;

    /** 已读时间。 */
    private LocalDateTime readAt;

    /** 创建时间。 */
    private LocalDateTime createdAt;
}
