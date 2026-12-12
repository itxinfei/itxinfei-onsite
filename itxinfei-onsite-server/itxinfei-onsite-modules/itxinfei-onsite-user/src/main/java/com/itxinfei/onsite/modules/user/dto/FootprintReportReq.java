/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：足迹上报请求（08 §2.9 POST /api/v1/user/footprint）。
 */
package com.itxinfei.onsite.modules.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 足迹上报请求（08 §2.9 {@code POST /api/v1/user/footprint}）。
 *
 * <p>幂等键 {@code userId+type+targetId+date}，同日重复上报同一对象不重复建行（Service 层实现）。
 *
 * @param type         浏览对象类型：1=项目 / 2=技师
 * @param targetId     浏览对象 ID（项目 ID 或技师 ID）
 * @param viewDuration 浏览时长（秒）
 * @param source       浏览来源：1=搜索 2=运营位 3=分享 4=复购
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record FootprintReportReq(

        @NotNull @Min(1) @Max(2) Integer type,

        @NotNull Long targetId,

        @NotNull @Min(0) Integer viewDuration,

        @NotNull @Min(1) @Max(4) Integer source

) {
}
