/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端人脸核身响应（08 §3.1 face-verify）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

/**
 * 技师端人脸核身响应（08 §3.1 face-verify）。
 *
 * @param isVerified 是否通过
 * @param verifyType 核身类型：2=二要素通过（复用 08 §2.1 real-name 口径）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistFaceVerifyResp(
        boolean isVerified,
        int verifyType
) {
}
