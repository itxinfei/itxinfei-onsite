/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：通知列表项出参（08 §2.9 `GET /user/notification/list`）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.time.LocalDateTime;

/**
 * 通知列表项出参（08 §2.9 `GET /user/notification/list`）。
 *
 * <p>含类型/标题/正文/已读状态/跳转链接（G14 契约字段）；ID 出参转 String（AGENTS §3.8）。
 *
 * @param id        通知 ID（String，前端精度安全）
 * @param type      通知类型：1=售后/2=系统/3=活动/4=工单/5=退款
 * @param title     标题
 * @param body      正文
 * @param link      跳转路径（可空）
 * @param isRead    已读状态：0未读/1已读
 * @param readAt    已读时间（可空）
 * @param createdAt 创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record NotificationResp(
        String id,
        Integer type,
        String title,
        String body,
        String link,
        Integer isRead,
        LocalDateTime readAt,
        LocalDateTime createdAt) {
}
