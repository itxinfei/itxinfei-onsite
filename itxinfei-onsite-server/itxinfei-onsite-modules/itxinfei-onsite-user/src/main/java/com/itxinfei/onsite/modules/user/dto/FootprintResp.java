/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：足迹列表视图对象（08 §2.9 GET /api/v1/user/footprint/list）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.time.LocalDateTime;

/**
 * 足迹列表视图对象（08 §2.9 {@code GET /api/v1/user/footprint/list}）。
 *
 * <p>ID 转 String（AGENTS §3.8，前端精度安全）。浏览对象详情（项目名/技师头像等）
 * 由前端按需批量取对应域，本接口不跨模块关联（AGENTS §6.1）。
 *
 * @param id           足迹 ID
 * @param type         浏览对象类型：1=项目 / 2=技师
 * @param targetId     浏览对象 ID
 * @param viewDuration 浏览时长（秒）
 * @param source       浏览来源：1=搜索 2=运营位 3=分享 4=复购
 * @param viewedAt     浏览时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record FootprintResp(

        String id,

        Integer type,

        String targetId,

        Integer viewDuration,

        Integer source,

        LocalDateTime viewedAt

) {
}
