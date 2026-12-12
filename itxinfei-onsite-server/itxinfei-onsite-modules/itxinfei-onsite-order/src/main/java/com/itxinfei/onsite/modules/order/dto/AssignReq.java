/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：指派/改派技师请求（08 §4.4 `POST /api/v1/merchant/order/{orderNo}/assign` / `reassign`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 指派/改派技师请求（08 §4.4 `POST /api/v1/merchant/order/{orderNo}/assign` / `reassign`）。
 *
 * @param therapistId 技师 ID
 * @param remark      派单备注（可选）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AssignReq(

        @NotNull Long therapistId,

        @Size(max = 256) String remark
) {
}