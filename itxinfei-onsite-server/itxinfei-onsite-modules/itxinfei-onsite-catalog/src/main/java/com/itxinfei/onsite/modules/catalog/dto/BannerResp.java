/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：首页 Banner 响应（08 §2.2 GET /api/v1/user/home/banners）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 首页 Banner 响应（08 §2.2 GET /api/v1/user/home/banners）。
 *
 * <p>数据源 marketing_activity（status=1 进行中且 banner 非空，36 §3.1）；
 * linkUrl 从 rule_json 的 {@code link_url} 字段解析，解析失败返回 null
 * （前端兜底跳转 /pkg/pages/activity/index，36 §2.2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "首页 Banner")
public record BannerResp(
        @Schema(description = "活动 ID（String 传输）")
        String id,

        @Schema(description = "Banner 图 URL（750×280px）")
        String imageUrl,

        @Schema(description = "活动名称")
        String name,

        @Schema(description = "点击跳转 URL；null=前端兜底跳转")
        String linkUrl
) {
}