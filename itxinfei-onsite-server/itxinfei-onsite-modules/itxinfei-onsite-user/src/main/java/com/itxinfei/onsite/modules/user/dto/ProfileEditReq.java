/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：个人资料更正请求（08 §2.9 POST /api/v1/user/privacy/profile-edit-request）。
 */
package com.itxinfei.onsite.modules.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 个人资料更正请求（08 §2.9 {@code POST /api/v1/user/privacy/profile-edit-request}）。
 *
 * <p>写 {@code audit_queue} 人工审核，3 工作日处置（19 §7 更正权）；
 * 手机号/姓名变更需重新人脸核（M1 人脸核 Mock 通道，faceVerifyToken 仅透传不校验）。
 * 地址修改走 §2.3 address PUT，不走本接口。
 *
 * @param requestType      更正类型：1=手机号 / 2=姓名 / 3=其他资料（07 v1.24）
 * @param oldValue         原值
 * @param newValue         新值
 * @param faceVerifyToken  人脸核身凭证（requestType=1/2 时必填；M1 Mock 忽略）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ProfileEditReq(

        @NotNull @Min(1) @Max(3) Integer requestType,

        @NotBlank @Size(max = 64) String oldValue,

        @NotBlank @Size(max = 64) String newValue,

        String faceVerifyToken

) {
}