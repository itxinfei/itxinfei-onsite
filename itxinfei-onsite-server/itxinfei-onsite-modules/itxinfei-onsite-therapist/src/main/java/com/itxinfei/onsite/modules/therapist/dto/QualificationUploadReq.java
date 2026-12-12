/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：资质上传请求（08 §3.2 POST /api/v1/therapist/onboarding/qualification/{qualType}）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 资质上传请求（08 §3.2 POST /api/v1/therapist/onboarding/qualification/{qualType}）。
 *
 * <p>qualType 由路径传入（1 健康证 / 2 技能证 / 3 身份证 / 4 培训合格）。
 * certImage M1 接 URL 字符串（starter 暂无 MinIO 组件），M2 切对象存储托管。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record QualificationUploadReq(
        @NotBlank(message = "证件编号不能为空")
        @Size(max = 64, message = "证件编号长度不能超过 64")
        String certNo,

        @NotBlank(message = "证件图片不能为空")
        @Pattern(regexp = "^https?://\\S+$", message = "证件图片须为合法 URL")
        @Size(max = 512, message = "证件图片 URL 长度不能超过 512")
        String certImage,

        @NotBlank(message = "有效期起始不能为空")
        @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "有效期起始须为 yyyy-MM-dd")
        String validFrom,

        @NotBlank(message = "有效期截止不能为空")
        @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "有效期截止须为 yyyy-MM-dd")
        String validUntil
) {
}