/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：实名认证响应（08 §2.1）。
 */
package com.itxinfei.onsite.modules.auth.dto;

/**
 * 实名认证响应（08 §2.1）。
 *
 * @param isVerified 是否已核验
 * @param verifyType 核验类型：2=二要素通过 / 1=待人脸核身补强（敏感场景）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record RealNameResp(
        Boolean isVerified,
        Integer verifyType
) {
}
