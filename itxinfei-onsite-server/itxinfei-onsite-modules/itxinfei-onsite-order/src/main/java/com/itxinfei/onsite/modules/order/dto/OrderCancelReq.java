/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：取消订单请求（08 §2.5 `POST /api/v1/user/order/{orderNo}/cancel`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.Size;

/**
 * 取消订单请求（08 §2.5 `POST /api/v1/user/order/{orderNo}/cancel`）。
 *
 * @param reason 取消原因（可选）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OrderCancelReq(

        @Size(max = 256) String reason
) {
}