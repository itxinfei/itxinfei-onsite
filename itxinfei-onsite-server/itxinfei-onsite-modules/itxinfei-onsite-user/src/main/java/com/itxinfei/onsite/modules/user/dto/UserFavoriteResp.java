/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：我的收藏技师视图对象（08 §2.9 GET /api/v1/user/favorite/list）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.time.LocalDateTime;

/**
 * 我的收藏技师视图对象（08 §2.9 {@code GET /api/v1/user/favorite/list}）。
 *
 * <p>仅返回收藏记录本体（收藏 ID + 技师 ID + 收藏时间），技师详情（头像/姓名/价格等）
 * 由前端按需批量取技师域，本接口不跨模块关联（AGENTS §6.1 跨模块只走接口）。
 * ID 转 String（AGENTS §3.8，前端精度安全）。
 *
 * @param id           收藏 ID
 * @param therapistId  被收藏技师 ID
 * @param createdAt    收藏时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record UserFavoriteResp(

        String id,

        String therapistId,

        LocalDateTime createdAt

) {
}
