/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：编辑紧急联系人入参（08 §5.28 `PUT /user/safety/emergency-contacts/{id}`）。
 */
package com.itxinfei.onsite.modules.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 编辑紧急联系人入参（08 §5.28 `PUT /user/safety/emergency-contacts/{id}`）。
 *
 * <p>非空字段更新；relationship 允许为 null 表示不改。
 *
 * @param contactName  联系人姓名（≤32，可空=不改）
 * @param relationship 关系 0-5（可空=不改）
 * @param contactMobile 联系人手机号（可空=不改；传入则重新加密存储）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record EmergencyContactUpdateReq(
        @Size(max = 32) String contactName,
        Integer relationship,
        @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确") String contactMobile) {
}
