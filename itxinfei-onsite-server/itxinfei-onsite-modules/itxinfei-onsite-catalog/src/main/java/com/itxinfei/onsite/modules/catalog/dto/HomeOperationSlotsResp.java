package com.itxinfei.onsite.modules.catalog.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "首页运营位配置")
public record HomeOperationSlotsResp(
        @Schema(description = "服务入口") List<KingkongSlotResp> kingkongSlots,
        @Schema(description = "场景运营位") List<SceneSlotResp> sceneSlots
) {
}
