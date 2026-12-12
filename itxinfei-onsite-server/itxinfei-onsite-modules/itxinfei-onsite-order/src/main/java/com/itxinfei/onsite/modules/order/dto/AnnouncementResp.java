/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：首页公告响应（08 §2.2 GET /api/v1/user/home/announcements）。
 */
package com.itxinfei.onsite.modules.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 首页公告响应（08 §2.2 GET /api/v1/user/home/announcements）。
 *
 * <p>数据源 notification（type IN 2系统/3活动，14 §3 种子 id121/133），
 * 经 UserApi.listAnnouncements 跨模块获取。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "首页公告")
public record AnnouncementResp(
        @Schema(description = "通知 ID（String 传输）")
        String id,

        @Schema(description = "标题")
        String title,

        @Schema(description = "正文")
        String body,

        @Schema(description = "跳转路径；null=无跳转")
        String link,

        @Schema(description = "发布时间 yyyy-MM-dd HH:mm:ss")
        String time
) {
}