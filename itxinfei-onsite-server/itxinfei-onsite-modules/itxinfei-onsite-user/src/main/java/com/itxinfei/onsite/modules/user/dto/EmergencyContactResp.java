/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：紧急联系人出参（08 §5.28 列表/编辑返回）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.time.LocalDateTime;

/**
 * 紧急联系人出参（08 §5.28 列表/编辑返回）。
 *
 * <p>展示口径 = 姓名 + 关系 + 手机号尾号脱敏（08 行1096 引 31 §7.1），
 * 明文手机号永不出参（07 contact_mobile_enc 禁止明文）。ID 出参转 String（AGENTS §3.8）。
 *
 * @param id           联系人 ID（String）
 * @param contactName  姓名
 * @param relationship 关系 0-5
 * @param mobileMasked 脱敏手机号（如 138****1234）
 * @param isDefault    是否默认联系人：0否/1是
 * @param createdAt    创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record EmergencyContactResp(
        String id,
        String contactName,
        Integer relationship,
        String mobileMasked,
        Integer isDefault,
        LocalDateTime createdAt) {
}
