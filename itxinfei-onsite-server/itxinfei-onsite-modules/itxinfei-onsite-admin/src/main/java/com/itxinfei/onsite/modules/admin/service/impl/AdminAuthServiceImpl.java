/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营认证服务实现（08 §5.1）。
 */
package com.itxinfei.onsite.modules.admin.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.modules.admin.dto.AdminLoginReq;
import com.itxinfei.onsite.modules.admin.dto.AdminLoginResp;
import com.itxinfei.onsite.modules.admin.dto.AdminPermissionResp;
import com.itxinfei.onsite.modules.admin.dto.AdminProfileResp;
import com.itxinfei.onsite.modules.admin.entity.SysPermission;
import com.itxinfei.onsite.modules.admin.entity.SysRole;
import com.itxinfei.onsite.modules.admin.entity.SysRolePermission;
import com.itxinfei.onsite.modules.admin.entity.SysUser;
import com.itxinfei.onsite.modules.admin.entity.SysUserRole;
import com.itxinfei.onsite.modules.admin.error.AdminErrorCode;
import com.itxinfei.onsite.modules.admin.mapper.SysPermissionMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRoleMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRolePermissionMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysUserMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysUserRoleMapper;
import com.itxinfei.onsite.starter.satoken.StpAdminUtil;
import com.itxinfei.onsite.modules.admin.service.AdminAuthService;

import lombok.RequiredArgsConstructor;

/**
 * 运营认证服务实现（08 §5.1）。
 *
 * <p>login：username 查 sys_user → BCrypt 校验 → 状态校验 → StpAdminUtil 多账号登录；
 * 凭证失败统一 message「账号或密码错误」防账号枚举（O-67 兜底码 20001·401）。
 * permissions：sys_user_role → sys_role_permission → sys_permission(is_active=1) 组装菜单树。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysPermissionMapper sysPermissionMapper;

    @Override
    public AdminLoginResp login(AdminLoginReq req) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.username())
                .last("LIMIT 1"));
        // 账号不存在与密码错误统一文案，避免账号枚举（先验密码再验状态，禁用提示仅对持正确密码者可见）
        if (user == null || !BCrypt.checkpw(req.password(), user.getPasswordHash())) {
            throw new BusinessException(AdminErrorCode.LOGIN_FAILED, "账号或密码错误");
        }
        if (Integer.valueOf(0).equals(user.getStatus())) {
            throw new BusinessException(AdminErrorCode.LOGIN_FAILED, "账号已禁用，请联系超级管理员");
        }

        StpAdminUtil.login(user.getId());
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .set(SysUser::getLastLoginAt, LocalDateTime.now())
                .eq(SysUser::getId, user.getId()));

        return new AdminLoginResp(
                StpAdminUtil.getTokenValue(),
                StpAdminUtil.getTokenTimeout(),
                String.valueOf(user.getId()),
                user.getUsername(),
                user.getRealName(),
                loadRoleCodes(user.getId()));
    }

    @Override
    public AdminProfileResp profile() {
        long userId = StpAdminUtil.getLoginIdAsLong();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(SystemErrorCode.PARAM_INVALID, "账号不存在");
        }
        return new AdminProfileResp(
                String.valueOf(user.getId()),
                user.getUsername(),
                user.getRealName(),
                user.getMobile(),
                user.getEmail(),
                user.getStatus(),
                loadRoleCodes(user.getId()),
                user.getLastLoginAt());
    }

    @Override
    public List<AdminPermissionResp> permissions() {
        long userId = StpAdminUtil.getLoginIdAsLong();
        List<Long> roleIds = loadRoleIds(userId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Long> permIds = sysRolePermissionMapper.selectList(new LambdaQueryWrapper<SysRolePermission>()
                        .in(SysRolePermission::getRoleId, roleIds))
                .stream().map(SysRolePermission::getPermissionId).distinct().toList();
        if (permIds.isEmpty()) {
            return List.of();
        }
        List<SysPermission> perms = sysPermissionMapper.selectList(new LambdaQueryWrapper<SysPermission>()
                .in(SysPermission::getId, permIds)
                .eq(SysPermission::getIsActive, 1)
                .orderByAsc(SysPermission::getSortOrder));
        return buildTree(perms);
    }

    private List<Long> loadRoleIds(long userId) {
        return sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId))
                .stream().map(SysUserRole::getRoleId).toList();
    }

    private List<String> loadRoleCodes(long userId) {
        List<Long> roleIds = loadRoleIds(userId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                        .in(SysRole::getId, roleIds))
                .stream().map(SysRole::getRoleCode).toList();
    }

    /**
     * 组装权限树：父节点不在已授权集合内的（含 parent_id=0/null 根）一律提升为根，避免孤儿子树被丢弃。
     */
    private List<AdminPermissionResp> buildTree(List<SysPermission> perms) {
        Set<Long> idSet = perms.stream().map(SysPermission::getId).collect(Collectors.toSet());
        Map<Long, List<SysPermission>> childrenOf = perms.stream()
                .collect(Collectors.groupingBy(p -> p.getParentId() == null ? 0L : p.getParentId()));
        List<AdminPermissionResp> roots = new ArrayList<>();
        for (SysPermission p : perms) {
            long parentId = p.getParentId() == null ? 0L : p.getParentId();
            if (parentId == 0L || !idSet.contains(parentId)) {
                roots.add(assemble(p, childrenOf));
            }
        }
        return roots;
    }

    private AdminPermissionResp assemble(SysPermission p, Map<Long, List<SysPermission>> childrenOf) {
        List<AdminPermissionResp> children = childrenOf.getOrDefault(p.getId(), List.of())
                .stream().map(c -> assemble(c, childrenOf)).toList();
        return new AdminPermissionResp(
                String.valueOf(p.getId()),
                String.valueOf(p.getParentId() == null ? 0L : p.getParentId()),
                p.getPermCode(),
                p.getPermName(),
                p.getPath(),
                p.getMethod(),
                p.getType(),
                p.getSortOrder(),
                children);
    }
}