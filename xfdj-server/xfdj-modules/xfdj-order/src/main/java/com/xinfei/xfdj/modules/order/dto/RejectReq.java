package com.xinfei.xfdj.modules.order.dto;

import jakarta.validation.constraints.Size;

/**
 * 拒单请求（08 §4.4 商户拒单 / §3.4 技师拒单）。
 *
 * @param reason 拒单原因
 * @author xfdj
 * @since 1.0.0
 */
public record RejectReq(

        @Size(max = 512) String reason
) {
}