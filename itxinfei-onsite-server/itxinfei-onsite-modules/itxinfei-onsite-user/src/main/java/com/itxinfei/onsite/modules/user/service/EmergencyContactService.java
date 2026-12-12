/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：紧急联系人服务（08 §5.28 C 端 user/safety/emergency-contacts 5 接口，G2 安全中心）。
 */
package com.itxinfei.onsite.modules.user.service;

import java.util.List;

import com.itxinfei.onsite.modules.user.dto.EmergencyContactCreateReq;
import com.itxinfei.onsite.modules.user.dto.EmergencyContactResp;
import com.itxinfei.onsite.modules.user.dto.EmergencyContactUpdateReq;

/**
 * 紧急联系人服务（08 §5.28 C 端 user/safety/emergency-contacts 5 接口，G2 安全中心）。
 *
 * <p>约束（07 §2.14.4 + 08 行1091）：每用户最多 3 条、默认联系人唯一 1 条（uk_user_default）；
 * 手机号 AES-256-GCM 加密存储、出参仅尾号脱敏（31 §7.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface EmergencyContactService {

    /** 新增联系人（上限 3 条，超限 10002 兜底·O-63 登记待补码）。 */
    Long create(Long userId, EmergencyContactCreateReq req);

    /** 我的联系人列表（默认联系人置顶，展示仅姓名+关系+尾号脱敏）。 */
    List<EmergencyContactResp> list(Long userId);

    /** 编辑联系人（非空字段更新；id 属于本人）。 */
    void update(Long userId, Long id, EmergencyContactUpdateReq req);

    /** 删除联系人（软删；同时清默认标记避免 uk_user_default 残留冲突）。 */
    void delete(Long userId, Long id);

    /** 设为默认联系人（取消原默认 + 本条置默认，每用户最多 1 条默认）。 */
    void setDefault(Long userId, Long id);
}
