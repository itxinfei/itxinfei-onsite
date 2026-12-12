/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师紧急联系人域对外 API（Spring Modulith 跨模块契约，13 §16.1 · O-115）。
 */
package com.itxinfei.onsite.modules.therapist.api;

import java.util.List;

import com.itxinfei.onsite.modules.therapist.api.dto.TherapistEmergencyContactDTO;

/**
 * 技师紧急联系人域对外 API（Spring Modulith 跨模块契约，13 §16.1：api = 接口 + DTO）。
 *
 * <p>归 itxinfei-onsite-therapist 模块暴露；itxinfei-onsite-safety 技师端 sos-alert 短信通知 /
 * share-trip 取默认联系人须经本接口，不得直接注入 {@code TherapistEmergencyContactMapper}
 * （AGENTS §6.1 模块所有权）。与 C 端 {@code EmergencyContactApi} 同构。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistEmergencyContactApi {

    /**
     * 查询技师全部有效联系人（sos-alert 短信通知所有联系人，44 §8.3 SOP）。
     *
     * @param therapistId 技师 ID
     * @return 联系人 DTO 列表，空返回空列表
     */
    List<TherapistEmergencyContactDTO> listContacts(Long therapistId);

    /**
     * 查询技师默认联系人（share-trip 推送目标，08 §5.28「无默认不可用」）。
     *
     * @param therapistId 技师 ID
     * @return 默认联系人 DTO；无默认联系人返回 null
     */
    TherapistEmergencyContactDTO getDefaultContact(Long therapistId);
}
