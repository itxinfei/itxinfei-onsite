/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师收藏服务（08 §2.9 收藏 toggle/list）。
 */
package com.itxinfei.onsite.modules.user.service;

import java.util.List;

import com.itxinfei.onsite.modules.user.dto.FavoriteToggleResp;
import com.itxinfei.onsite.modules.user.dto.UserFavoriteResp;

/**
 * 技师收藏服务（08 §2.9 收藏 toggle/list）。
 *
 * <p>收藏/取消以 {@code uk_user_therapist(user_id, therapist_id)} 唯一键判定，
 * 取消走物理删除（07 {@code user_favorite} 表无取消态/逻辑删除列）。
 * 「技师离线超 30 天自动取消」（30 §9.5）属后台运维域，不在本接口承载（45 §8 O-62 待裁）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface UserFavoriteService {

    /** 收藏/取消收藏技师，返回切换后的收藏态（true=已收藏，false=已取消）。 */
    FavoriteToggleResp toggle(Long userId, Long therapistId);

    /** 我的收藏技师列表（按收藏时间倒序）。 */
    List<UserFavoriteResp> list(Long userId);
}
