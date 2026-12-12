/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：角色列表项（08 §5.11 GET /api/v1/admin/sys/role/list）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 角色列表项（08 §5.11 GET /api/v1/admin/sys/role/list）。
 *
 * <p>permissionIds 为该角色已绑权限（sys_role_permission），供前端权限树回显勾选；
 * ID 出参序列化为 String（10 §2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SysRoleListResp(
        String id,
        String roleCode,
        String roleName,
        Integer isSystem,
        List<String> permissionIds,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}