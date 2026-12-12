/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师紧急联系人契约 DTO（服务端内部短信用途，08 §5.28 技师端）。
 */
package com.itxinfei.onsite.modules.therapist.api.dto;

/**
 * 技师紧急联系人契约 DTO（服务端内部用途：sos-alert 短信通知 / share-trip 默认联系人，
 * 08 §5.28；O-115 乙案契约仅暴露 DTO）。
 *
 * <p>⚠️ {@code contactMobile} 为解密明文手机号，仅供服务端短信/呼叫链路使用，
 * 禁止经任何 HTTP 出参透传（明文永不出参，13 安全负面清单）。
 *
 * @param id            联系人 ID
 * @param contactName   联系人姓名
 * @param relationship  关系（14 relationship 字典）
 * @param contactMobile 手机号明文（服务端内部用途）
 * @param isDefault     是否默认：0 否 / 1 是
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistEmergencyContactDTO(
        Long id,
        String contactName,
        Integer relationship,
        String contactMobile,
        Integer isDefault
) {
}
