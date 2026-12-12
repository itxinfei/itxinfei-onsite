/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端退款审核请求（08 §5.6 POST /api/v1/admin/refund/{id}/audit）。
 */
package com.itxinfei.onsite.modules.order.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 运营端退款审核请求（08 §5.6 POST /api/v1/admin/refund/{id}/audit）。
 *
 * <p>08 §5.6 仅给路径级契约，无字段详块；此处取最小必要入参：
 * approved（true=通过 9→10 / false=驳回 9→7，25 §2.1）+ 审核意见。
 * 不引入新枚举值（通过/驳回直接映射 OrderEvent.APPROVE_REFUND / REJECT_REFUND）。
 *
 * @param approved 是否审核通过
 * @param remark   审核意见（写 order_status_log.reason）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record RefundAuditReq(

        @NotNull(message = "审核结论不能为空") Boolean approved,

        String remark
) {
}
