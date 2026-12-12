/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：新增技师紧急联系人入参（08 §5.28 `POST /therapist/safety/emergency-contacts`）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 新增技师紧急联系人入参（08 §5.28 {@code POST /api/v1/therapist/safety/emergency-contacts}）。
 *
 * <p>上限 3 条（超限走 10002 兜底，O-63 登记待补码）；手机号服务端 AES-256-GCM 加密存储。
 *
 * @param contactName  联系人姓名（≤32）
 * @param relationship 关系：0其他/1父母/2配偶/3子女/4兄弟姐妹/5朋友
 * @param contactMobile 联系人手机号（明文入参，存储前加密）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistEmergencyContactCreateReq(
        @NotBlank @Size(max = 32) String contactName,
        Integer relationship,
        @NotBlank @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确") String contactMobile) {
}
