package com.xinfei.xfdj.modules.therapist.dto;

/**
 * 技师端人脸核身响应（08 §3.1 face-verify）。
 *
 * @param isVerified 是否通过
 * @param verifyType 核身类型：2=二要素通过（复用 08 §2.1 real-name 口径）
 * @author xfdj
 * @since 1.0.0
 */
public record TherapistFaceVerifyResp(
        boolean isVerified,
        int verifyType
) {
}
