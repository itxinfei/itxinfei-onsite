/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师入驻进度查询响应（08 §3.2 GET /api/v1/therapist/onboarding/status）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

/**
 * 技师入驻进度查询响应（08 §3.2 GET /api/v1/therapist/onboarding/status）。
 *
 * <p>聚合技师基本信息 + 挂靠资质审核明细，供技师端展示「审核中/已通过/驳回」。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "技师入驻进度查询响应")
public record OnboardingStatusResp(
        @Schema(description = "技师 ID")
        String therapistId,

        @Schema(description = "技师姓名")
        String name,

        @Schema(description = "联系电话")
        String mobile,

        @Schema(description = "服务城市 ID")
        Integer cityId,

        @JsonSerialize(using = ToStringSerializer.class)
        @Schema(description = "所属商户 ID；个体为 null")
        Long merchantId,

        @Schema(description = "入驻状态：0 待审核 / 1 上岗 / 2 休息 / 3 下线 / 4 冻结")
        Integer status,

        @Schema(description = "审核备注（驳回原因）")
        String auditRemark,

        @Schema(description = "提交时间")
        String createdAt,

        @Schema(description = "资质审核明细")
        List<QualificationItem> qualifications
) {

    /**
     * 资质条目摘要。
     *
     * @param id          资质记录 ID
     * @param qualType    资质类型：1 健康证 / 2 技能证 / 3 身份证 / 4 培训合格
     * @param auditStatus 审核状态：0 待审核 / 1 通过 / 2 驳回
     * @param validUntil  有效期截止
     */
    @Schema(description = "资质条目摘要")
    public record QualificationItem(
            @Schema(description = "资质记录 ID")
            String id,

            @Schema(description = "资质类型：1 健康证 / 2 技能证 / 3 身份证 / 4 培训合格")
            Integer qualType,

            @Schema(description = "审核状态：0 待审核 / 1 通过 / 2 驳回")
            Integer auditStatus,

            @Schema(description = "有效期截止")
            String validUntil
    ) {
    }
}