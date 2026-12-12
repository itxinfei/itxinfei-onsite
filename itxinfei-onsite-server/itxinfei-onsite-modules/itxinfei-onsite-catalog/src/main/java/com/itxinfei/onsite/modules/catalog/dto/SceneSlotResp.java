package com.itxinfei.onsite.modules.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "首页场景运营位")
public record SceneSlotResp(
        @Schema(description = "配置项 ID") Integer id,
        @Schema(description = "场景类型：solar_term/audience") String type,
        @Schema(description = "场景标签") String label,
        @Schema(description = "场景标题") String title,
        @Schema(description = "行动按钮文案") String cta,
        @Schema(description = "小程序页面路径") String route
) {
}
