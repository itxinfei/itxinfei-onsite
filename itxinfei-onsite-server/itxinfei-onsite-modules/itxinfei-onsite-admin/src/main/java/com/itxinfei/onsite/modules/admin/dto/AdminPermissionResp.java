/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：当前账号权限菜单树节点（08 §5.1 GET /api/v1/admin/auth/permissions）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import java.util.List;

/**
 * 当前账号权限菜单树节点（08 §5.1 GET /api/v1/admin/auth/permissions）。
 *
 * <p>承载 sys_permission（type：1 菜单 / 2 按钮 / 3 接口），按 parent_id 组装为树；
 * ID 出参序列化为 String（10 §2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminPermissionResp(
        String id,
        String parentId,
        String permCode,
        String permName,
        String path,
        String method,
        Integer type,
        Integer sortOrder,
        List<AdminPermissionResp> children
) {
}