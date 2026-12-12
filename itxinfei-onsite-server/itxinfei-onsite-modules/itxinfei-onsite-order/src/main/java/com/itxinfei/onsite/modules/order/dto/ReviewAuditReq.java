/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端评价审核请求（08 §5.9 POST /api/v1/admin/review/{id}/audit）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 运营端评价审核请求（08 §5.9 POST /api/v1/admin/review/{id}/audit）。
 *
 * <p>08 §5.9 仅给路径级契约（审核评价：隐藏/删除），无字段详块；
 * 07 `review` 表无 deleted 列且 AGENTS §5 禁止物理删除，故「删除」统一按
 * is_visible=0 隐藏承载（不物理删除、不发明列）。
 *
 * @param visible true=显示（is_visible=1）/ false=隐藏（is_visible=0）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ReviewAuditReq(

        @NotNull(message = "审核结论不能为空") Boolean visible
) {
}
