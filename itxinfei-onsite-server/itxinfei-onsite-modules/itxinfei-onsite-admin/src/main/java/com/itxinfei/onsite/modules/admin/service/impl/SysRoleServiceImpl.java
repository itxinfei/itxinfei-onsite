/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：角色管理服务实现（08 §5.11 /sys/role/list、/sys/role/{id}/permissions）。
 */
package com.itxinfei.onsite.modules.admin.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.admin.dto.RolePermissionAssignReq;
import com.itxinfei.onsite.modules.admin.dto.SysRoleListResp;
import com.itxinfei.onsite.modules.admin.entity.SysPermission;
import com.itxinfei.onsite.modules.admin.entity.SysRole;
import com.itxinfei.onsite.modules.admin.entity.SysRolePermission;
import com.itxinfei.onsite.modules.admin.error.AdminErrorCode;
import com.itxinfei.onsite.modules.admin.mapper.SysPermissionMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRoleMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRolePermissionMapper;
import com.itxinfei.onsite.modules.admin.service.AuditLogService;
import com.itxinfei.onsite.modules.admin.service.SysRoleService;

import lombok.RequiredArgsConstructor;

/**
 * 角色管理服务实现（08 §5.11 /sys/role/list、/sys/role/{id}/permissions）。
 *
 * <p>assignPermissions 全量覆盖：先清后插；请求内重复 ID 归 40005，非法/禁用权限 ID 归 10002；
 * 空列表＝清空该角色权限。角色本身增删改不在 S1 范围（无对应 08 端点）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleMapper sysRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final AuditLogService auditLogService;

    @Override
    public List<SysRoleListResp> list() {
        List<SysRole> roles = sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                .orderByAsc(SysRole::getId));
        if (roles.isEmpty()) {
            return List.of();
        }
        List<Long> roleIds = roles.stream().map(SysRole::getId).toList();
        List<SysRolePermission> bindings = sysRolePermissionMapper.selectList(
                new LambdaQueryWrapper<SysRolePermission>().in(SysRolePermission::getRoleId, roleIds));
        Map<Long, List<String>> permIdsByRole = new HashMap<>();
        for (SysRolePermission b : bindings) {
            permIdsByRole.computeIfAbsent(b.getRoleId(), k -> new ArrayList<>())
                    .add(String.valueOf(b.getPermissionId()));
        }
        return roles.stream()
                .map(r -> new SysRoleListResp(
                        String.valueOf(r.getId()),
                        r.getRoleCode(),
                        r.getRoleName(),
                        r.getIsSystem(),
                        permIdsByRole.getOrDefault(r.getId(), List.of()),
                        r.getCreatedAt()))
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, RolePermissionAssignReq req, String ip, String userAgent) {
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            throw new ParamException("角色不存在");
        }
        List<Long> permIds = req.permissionIds();
        List<Long> distinct = permIds.stream().distinct().toList();
        if (distinct.size() != permIds.size()) {
            throw new BusinessException(AdminErrorCode.ROLE_PERMISSION_DUPLICATE);
        }
        if (!distinct.isEmpty()) {
            long existCount = sysPermissionMapper.selectCount(new LambdaQueryWrapper<SysPermission>()
                    .in(SysPermission::getId, distinct)
                    .eq(SysPermission::getIsActive, 1));
            if (existCount != distinct.size()) {
                throw new ParamException("存在非法或已禁用权限 ID");
            }
        }

        sysRolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>()
                .eq(SysRolePermission::getRoleId, roleId));
        for (Long permId : distinct) {
            SysRolePermission binding = new SysRolePermission();
            binding.setRoleId(roleId);
            binding.setPermissionId(permId);
            sysRolePermissionMapper.insert(binding);
        }

        auditLogService.record("ASSIGN_ROLE_PERMISSION", "SYS_ROLE", String.valueOf(roleId),
                Map.of("roleId", String.valueOf(roleId), "permissionIds", distinct), ip, userAgent);
    }
}