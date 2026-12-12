/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端技师入驻审核请求（08 §5.2 POST /admin/therapist/{id}/audit）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 运营端技师入驻审核请求（08 §5.2）。
 *
 * <p>approved=true 通过（主表 status 0→1 上岗），false 驳回（主表维持 0 待重新提交）。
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
