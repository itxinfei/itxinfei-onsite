/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：紧急联系人域对外 API（Spring Modulith 跨模块契约，13 §16.1）。
 */
package com.itxinfei.onsite.modules.user.api;

import java.util.List;

import com.itxinfei.onsite.modules.user.api.dto.EmergencyContactDTO;

/**
 * 紧急联系人域对外 API（Spring Modulith 跨模块契约，13 §16.1：api = 接口 + DTO）。
 *
 * <p>归 itxinfei-onsite-user 模块暴露；itxinfei-onsite-safety 等模块须经本接口取联系人（O-64：
 * sos-alert 短信通知所有联系人 / share-trip 取默认联系人），
 * 不得直接注入 {@code EmergencyContactMapper}（AGENTS.md §6.1 模块所有权）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface EmergencyContactApi {

    /**
     * 查询用户全部有效联系人（sos-alert 短信通知所有联系人，44 §8.3 SOP）。
     *
     * @param userId 用户 ID
     * @return 联系人 DTO 列表，空返回空列表
     */
    List<EmergencyContactDTO> listContacts(Long userId);

    /**
     * 查询用户默认联系人（share-trip 推送目标，08 §5.28「无默认不可用」）。
     *
     * @param userId 用户 ID
     * @return 默认联系人 DTO；无默认联系人返回 null
     */
    EmergencyContactDTO getDefaultContact(Long userId);
}
