/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户审核技师请求（08 §4.2 POST /api/v1/merchant/therapist/{id}/audit）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 商户审核技师请求（08 §4.2 POST /api/v1/merchant/therapist/{id}/audit）。
 *
 * <p>approved=true → status 0→1（上岗）；false → status 0→3（下线驳回）。
 * auditRemark 驳回时必填（Service 层强校验），通过时可选。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistAuditReq(
        @NotNull(message = "审核结论不能为空")
        Boolean approved,

        @Size(max = 200, message = "审核备注长度不能超过 200")
        String auditRemark
) {
}