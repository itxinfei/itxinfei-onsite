package com.xinfei.xfdj.modules.ticket.dto;

import jakarta.validation.constraints.Size;

/**
 * 工单执行裁决请求（08 §5.27 `PUT /api/v1/admin/cs/tickets/{id}/execute`）。
 *
 * @param refundAmount      退款金额（分，resolutionType=1 时填）
 * @param compensationAmount 赔付金额（分，resolutionType=2 时填）
 * @param executeNote       执行备注
 * @author xfdj
 * @since 1.0.0
 */
public record TicketExecuteReq(

        Long refundAmount,

        Long compensationAmount,

        @Size(max = 1024) String executeNote
) {
}