/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营账号管理服务实现（08 §5.11 /sys/user/list、/sys/user/create）。
 */
package com.itxinfei.onsite.modules.admin.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.admin.dto.SysUserCreateReq;
import com.itxinfei.onsite.modules.admin.dto.SysUserListResp;
import com.itxinfei.onsite.modules.admin.entity.SysRole;
import com.itxinfei.onsite.modules.admin.entity.SysUser;
import com.itxinfei.onsite.modules.admin.entity.SysUserRole;
import com.itxinfei.onsite.modules.admin.mapper.SysRoleMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysUserMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysUserRoleMapper;
import com.itxinfei.onsite.modules.admin.service.AuditLogService;
import com.itxinfei.onsite.modules.admin.service.SysUserService;

import lombok.RequiredArgsConstructor;

/**
 * 运营账号管理服务实现（08 §5.11 /sys/user/list、/sys/user/create）。
 *
 * <p>create：BCrypt 摘要落 password_hash（33 §1.1.1 禁明文）＋角色绑定；username 撞 uk_username
 * 由全局处理器归 10002「数据已存在」，不做冗余前置查询。审计留痕脱敏（禁含 password/mobile/email）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final AuditLogService auditLogService;

    @Override
    public PageResult<SysUserListResp> list(String keyword, Integer status, int page, int pageSize) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(status != null, SysUser::getStatus, status)
                .and(keyword != null && !keyword.isBlank(), w -> w
                        .like(SysUser::getUsername, keyword)
                        .or().like(SysUser::getRealName, keyword)
                        .or().like(SysUser::getMobile, keyword))
                .orderByDesc(SysUser::getCreatedAt);
        Page<SysUser> result = sysUserMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<SysUser> users = result.getRecords();
        Map<Long, List<String>> rolesByUser = loadRolesByUser(users.stream().map(SysUser::getId).toList());
        List<SysUserListResp> list = users.stream()
                .map(u -> new SysUserListResp(
                        String.valueOf(u.getId()),
                        u.getUsername(),
                        u.getRealName(),
                        u.getMobile(),
                        u.getEmail(),
                        u.getStatus(),
                        rolesByUser.getOrDefault(u.getId(), List.of()),
                        u.getLastLoginAt(),
                        u.getCreatedAt()))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(SysUserCreateReq req, String ip, String userAgent) {
        List<Long> roleIds = req.roleIds() == null ? List.of()
                : req.roleIds().stream().distinct().toList();
        if (!roleIds.isEmpty()) {
            long existCount = sysRoleMapper.selectCount(new LambdaQueryWrapper<SysRole>()
                    .in(SysRole::getId, roleIds));
            if (existCount != roleIds.size()) {
                throw new ParamException("存在非法角色 ID");
            }
        }
        int status = req.status() == null ? 1 : req.status();
        if (status != 0 && status != 1) {
            throw new ParamException("账号状态非法（仅 0 禁用 / 1 启用）");
        }

        SysUser user = new SysUser();
        user.setUsername(req.username());
        user.setPasswordHash(BCrypt.hashpw(req.password(), BCrypt.gensalt(10)));
        user.setRealName(req.realName());
        user.setMobile(req.mobile());
        user.setEmail(req.email());
        user.setStatus(status);
        sysUserMapper.insert(user);

        for (Long roleId : roleIds) {
            SysUserRole binding = new SysUserRole();
            binding.setUserId(user.getId());
            binding.setRoleId(roleId);
            sysUserRoleMapper.insert(binding);
        }

        // 审计脱敏：仅留账号标识/角色/状态，禁含 password/mobile/email（13 安全负面清单 + 19 数据分级）
        Map<String, Object> auditBody = new LinkedHashMap<>();
        auditBody.put("username", req.username());
        auditBody.put("realName", req.realName());
        auditBody.put("roleIds", roleIds);
        auditBody.put("status", status);
        auditLogService.record("CREATE_SYS_USER", "SYS_USER", String.valueOf(user.getId()), auditBody, ip, userAgent);

        return String.valueOf(user.getId());
    }

    /** 批量加载账号→角色编码（两次 IN 查询，避免 N+1）。 */
    private Map<Long, List<String>> loadRolesByUser(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        List<SysUserRole> bindings = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                .in(SysUserRole::getUserId, userIds));
        if (bindings.isEmpty()) {
            return Map.of();
        }
        List<Long> roleIds = bindings.stream().map(SysUserRole::getRoleId).distinct().toList();
        Map<Long, String> codeById = sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
                        .in(SysRole::getId, roleIds))
                .stream().collect(Collectors.toMap(SysRole::getId, SysRole::getRoleCode));
        Map<Long, List<String>> rolesByUser = new HashMap<>();
        for (SysUserRole b : bindings) {
            String code = codeById.get(b.getRoleId());
            if (code != null) {
                rolesByUser.computeIfAbsent(b.getUserId(), k -> new ArrayList<>()).add(code);
            }
        }
        return rolesByUser;
    }
}