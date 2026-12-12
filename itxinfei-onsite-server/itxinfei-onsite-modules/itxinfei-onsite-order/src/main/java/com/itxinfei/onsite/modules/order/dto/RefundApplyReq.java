/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：退款申请请求（08 §2.5 `POST /api/v1/user/order/{orderNo}/refund-apply`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 退款申请请求（08 §2.5 `POST /api/v1/user/order/{orderNo}/refund-apply`）。
 *
 * @param reason 退款原因（必填，售后工单留痕）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record RefundApplyReq(

        @NotBlank(message = "退款原因不能为空")
        @Size(max = 512) String reason
) {
}