/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端 RBAC 权限/角色加载（Sa-Token StpInterface，loginType="admin"）。
 */
package com.itxinfei.onsite.modules.admin.satoken;

import java.util.List;

import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.admin.entity.SysPermission;
import com.itxinfei.onsite.modules.admin.entity.SysRole;
import com.itxinfei.onsite.modules.admin.entity.SysRolePermission;
import com.itxinfei.onsite.modules.admin.entity.SysUserRole;
import com.itxinfei.onsite.modules.admin.mapper.SysPermissionMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRoleMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRolePermissionMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysUserRoleMapper;

import cn.dev33.satoken.stp.StpInterface;
import lombok.RequiredArgsConstructor;

/**
 * 运营端 RBAC 权限/角色加载（Sa-Token {@link StpInterface}，loginType="admin"）。
 *
 * <p>链路：sys_user_role → sys_role_permission → sys_permission（is_active=1）。
 * 非 admin 账号体系返回空列表（C 端/商户端暂不用权限注解，互不影响）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class AdminStpInterfaceImpl implements StpInterface {

    private static final String ADMIN_TYPE = "admin";

    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysPermissionMapper sysPermissionMapper;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        if (!ADMIN_TYPE.equals(loginType)) {
            return List.of();
        }
        List<Long> roleIds = roleIds(loginId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> permIds = sysRolePermissionMapper.selectList(new LambdaQueryWrapper<SysRolePermission>()
                        .in(SysRolePermission::getRoleId, roleIds))
                .stream().map(SysRolePermission::getPermissionId).distinct().toList();
        if (permIds.isEmpty()) {
            return List.of();
        }
        return sysPermissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                        .in(SysPermission::getId, permIds)
                        .eq(SysPermission::getIsActive, 1))
                .stream().map(SysPermission::getPermCode).toList();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        if (!ADMIN_TYPE.equals(loginType)) {
            return List.of();
        }
        List<Long> roleIds = roleIds(loginId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                        .in(SysRole::getId, roleIds))
                .stream().map(SysRole::getRoleCode).toList();
    }

    private List<Long> roleIds(Object loginId) {
        long userId = Long.parseLong(loginId.toString());
        return sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId))
                .stream().map(SysUserRole::getRoleId).toList();
    }
}