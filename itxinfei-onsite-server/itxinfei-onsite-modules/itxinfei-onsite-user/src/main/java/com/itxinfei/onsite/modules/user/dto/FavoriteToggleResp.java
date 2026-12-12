/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：收藏/取消收藏结果（08 §2.9 toggle 出参）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.time.LocalDateTime;

/**
 * 收藏/取消收藏结果（08 §2.9 toggle 出参）。
 *
 * <p>返回切换后的收藏态，前端据此渲染实心/空心星星。
 *
 * @param therapistId 目标技师 ID
 * @param favorited   切换后是否已收藏（true=已收藏，false=已取消）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record FavoriteToggleResp(

        String therapistId,

        boolean favorited

) {
}
