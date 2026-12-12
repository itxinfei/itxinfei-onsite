/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端强制取消请求（08 §5.5 admin/order/{orderNo}/cancel）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 运营端强制取消请求（08 §5.5：0/1/2→12，25 §2.1）。
 *
 * @param reason 取消原因（必填，写入 cancel_reason + order_status_log 留痕）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminOrderCancelReq(
        @NotBlank(message = "取消原因不能为空")
        @Size(max = 200, message = "取消原因过长")
        String reason
) {
}
