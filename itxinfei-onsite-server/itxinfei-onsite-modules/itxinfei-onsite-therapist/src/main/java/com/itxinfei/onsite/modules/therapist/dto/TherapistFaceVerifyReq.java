/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端人脸核身入参（08 §3.1 `POST /api/v1/therapist/auth/face-verify`）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 技师端人脸核身入参（08 §3.1 `POST /api/v1/therapist/auth/face-verify`）。
 *
 * <p>字段复用 08 §2.1 real-name 二要素口径（M1 Mock 直接通过）。
 *
 * @param realName 真实姓名
 * @param idCardNo 身份证号
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistFaceVerifyReq(
        @NotBlank(message = "姓名不能为空") String realName,
        @NotBlank(message = "身份证号不能为空") String idCardNo
) {
}
