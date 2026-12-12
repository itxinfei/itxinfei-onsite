/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端入驻审核请求（08 §5.2 POST /admin/{merchant|therapist}/{id}/audit）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 运营端入驻审核请求（08 §5.2）。
 *
 * <p>approved=true 通过（主表 status→1），false 驳回（主表维持待审核）；
 * 审核备注写入资质表 audit_remark，驳回时建议填写。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminAuditReq(
        @NotNull(message = "审核结论不能为空")
        Boolean approved,
        @Size(max = 200, message = "审核备注长度不能超过 200")
        String auditRemark
) {
}
