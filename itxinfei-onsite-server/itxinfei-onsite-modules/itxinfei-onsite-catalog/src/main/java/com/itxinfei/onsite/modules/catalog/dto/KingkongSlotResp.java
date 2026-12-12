package com.itxinfei.onsite.modules.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "首页服务入口")
public record KingkongSlotResp(
        @Schema(description = "配置项 ID") Integer id,
        @Schema(description = "图标文案键") String icon,
        @Schema(description = "角标文案") String badge,
        @Schema(description = "入口标题") String title,
        @Schema(description = "入口副标题") String subtitle,
        @Schema(description = "小程序页面路径") String route
) {
}
