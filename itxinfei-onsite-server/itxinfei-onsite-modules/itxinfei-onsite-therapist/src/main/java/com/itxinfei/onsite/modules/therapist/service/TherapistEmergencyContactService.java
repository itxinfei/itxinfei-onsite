/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师紧急联系人服务（08 §5.28 技师端 5 接口 · O-115 乙案）。
 */
package com.itxinfei.onsite.modules.therapist.service;

import java.util.List;

import com.itxinfei.onsite.modules.therapist.dto.TherapistEmergencyContactCreateReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistEmergencyContactResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistEmergencyContactUpdateReq;

/**
 * 技师紧急联系人服务（08 §5.28 {@code /api/v1/therapist/safety/emergency-contacts*} 5 接口）。
 *
 * <p>与 C 端 {@code EmergencyContactService} 同构：每技师最多 3 条、默认唯一、
 * 手机号加密存储、出参仅姓名+关系+尾号脱敏；首条联系人自动设为默认。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistEmergencyContactService {

    /**
     * 新增联系人（上限 3 条，超限 10002 兜底；首条自动设默认）。
     *
     * @param therapistId 技师 ID（登录态本人）
     * @param req          入参
     * @return 新联系人 ID
     */
    Long create(Long therapistId, TherapistEmergencyContactCreateReq req);

    /**
     * 查询本人有效联系人列表（默认优先、创建时间倒序）。
     *
     * @param therapistId 技师 ID（登录态本人）
     * @return 出参列表（尾号脱敏）
     */
    List<TherapistEmergencyContactResp> list(Long therapistId);

    /**
     * 编辑联系人（仅本人有效行；非空字段更新）。
     *
     * @param therapistId 技师 ID（登录态本人）
     * @param id          联系人 ID
     * @param req          入参
     */
    void update(Long therapistId, Long id, TherapistEmergencyContactUpdateReq req);

    /**
     * 删除联系人（软删并清默认标记，避免唯一键冲突）。
     *
     * @param therapistId 技师 ID（登录态本人）
     * @param id          联系人 ID
     */
    void delete(Long therapistId, Long id);

    /**
     * 设为默认联系人（先清原默认再置新默认，保证每技师最多 1 条默认）。
     *
     * @param therapistId 技师 ID（登录态本人）
     * @param id          联系人 ID
     */
    void setDefault(Long therapistId, Long id);
}
