/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：角色管理服务（08 §5.11 /sys/role/list、/sys/role/{id}/permissions）。
 */
package com.itxinfei.onsite.modules.admin.service;

import java.util.List;

import com.itxinfei.onsite.modules.admin.dto.RolePermissionAssignReq;
import com.itxinfei.onsite.modules.admin.dto.SysRoleListResp;

/**
 * 角色管理服务（08 §5.11 /sys/role/list、/sys/role/{id}/permissions）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface SysRoleService {

    /** 角色列表（含各角色已绑权限 ID，供权限树回显）。 */
    List<SysRoleListResp> list();

    /** 全量覆盖式分配角色权限（先清后插，请求内重复 ID 归 40005）。 */
    void assignPermissions(Long roleId, RolePermissionAssignReq req, String ip, String userAgent);
}