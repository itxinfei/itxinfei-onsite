/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单执行裁决请求（08 §5.27 `PUT /api/v1/admin/cs/tickets/{id}/execute`）。
 */
package com.itxinfei.onsite.modules.ticket.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * 工单执行裁决请求（08 §5.27 `PUT /api/v1/admin/cs/tickets/{id}/execute`）。
 *
 * @param refundAmount      退款金额（分，resolutionType=1 时填）
 * @param compensationAmount 赔付金额（分，resolutionType=2 时填）
 * @param executeNote       执行备注
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TicketExecuteReq(

        /** 退款金额上限：100 万元（分），防超大金额误录（P0 安全审查）。 */
        @Positive @Max(100_000_000L) Long refundAmount,

        /** 赔付金额上限：100 万元（分），防超大金额误录（P0 安全审查）。 */
        @Positive @Max(100_000_000L) Long compensationAmount,

        @Size(max = 1024) String executeNote
) {
}