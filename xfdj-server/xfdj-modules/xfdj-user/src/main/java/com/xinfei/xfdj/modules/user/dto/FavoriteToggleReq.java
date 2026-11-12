package com.xinfei.xfdj.modules.user.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 收藏/取消收藏技师请求（08 §2.9 {@code POST /api/v1/user/favorite/toggle}）。
 *
 * @param therapistId 目标技师 ID
 * @author xfdj
 * @since 1.0.0
 */
public record FavoriteToggleReq(

        @NotNull Long therapistId

) {
}
