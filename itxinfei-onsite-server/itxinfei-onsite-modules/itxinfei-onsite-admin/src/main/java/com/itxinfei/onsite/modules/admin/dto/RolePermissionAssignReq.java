/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：角色分配权限请求（08 §5.11 PUT /api/v1/admin/sys/role/{id}/permissions）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import java.util.List;

import jakarta.validation.constraints.NotNull;

/**
 * 角色分配权限请求（08 §5.11 PUT /api/v1/admin/sys/role/{id}/permissions）。
 *
 * <p>全量覆盖语义：permissionIds 即该角色期望的完整权限集，服务端先清后插；
 * 请求内重复 ID 视为重复赋权（40005）。空列表＝清空该角色权限。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record RolePermissionAssignReq(
        @NotNull(message = "权限 ID 列表不能为空（清空请传空数组）")
        List<Long> permissionIds
) {
}