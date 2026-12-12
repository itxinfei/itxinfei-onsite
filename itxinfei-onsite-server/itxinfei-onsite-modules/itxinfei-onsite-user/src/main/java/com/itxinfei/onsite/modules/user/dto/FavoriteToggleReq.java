/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：收藏/取消收藏技师请求（08 §2.9 POST /api/v1/user/favorite/toggle）。
 */
package com.itxinfei.onsite.modules.user.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 收藏/取消收藏技师请求（08 §2.9 {@code POST /api/v1/user/favorite/toggle}）。
 *
 * @param therapistId 目标技师 ID
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record FavoriteToggleReq(

        @NotNull Long therapistId

) {
}
