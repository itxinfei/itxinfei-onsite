/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：拒单请求（08 §4.4 商户拒单 / §3.4 技师拒单）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.Size;

/**
 * 拒单请求（08 §4.4 商户拒单 / §3.4 技师拒单）。
 *
 * @param reason 拒单原因
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record RejectReq(

        @Size(max = 512) String reason
) {
}