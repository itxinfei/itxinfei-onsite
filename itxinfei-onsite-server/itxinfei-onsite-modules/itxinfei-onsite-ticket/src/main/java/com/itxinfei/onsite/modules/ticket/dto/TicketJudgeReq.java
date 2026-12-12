/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单裁决请求（08 §5.27 `PUT /api/v1/admin/cs/tickets/{id}/judge`）。
 */
package com.itxinfei.onsite.modules.ticket.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 工单裁决请求（08 §5.27 `PUT /api/v1/admin/cs/tickets/{id}/judge`）。
 *
 * <p>裁决结果决定后续路径：需执行（退款/扣分/暂停）→ execute 接口；维持/撤回 → close 接口。
 *
 * @param resolutionType 裁决结果：1=退款 2=赔付 3=道歉 4=解释 5=处罚 6=无需 7=撤诉
 * @param resolutionNote 裁决备注
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TicketJudgeReq(

        @NotNull Integer resolutionType,

        @Size(max = 1024) String resolutionNote
) {
}