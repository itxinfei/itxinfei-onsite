/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营认证服务单测（08 §5.1；O-67 凭证错误码 20001 兜底＋防账号枚举）。
 */
package com.itxinfei.onsite.modules.admin.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.security.crypto.bcrypt.BCrypt;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.admin.dto.AdminLoginReq;
import com.itxinfei.onsite.modules.admin.dto.AdminLoginResp;
import com.itxinfei.onsite.modules.admin.dto.AdminPermissionResp;
import com.itxinfei.onsite.modules.admin.entity.SysPermission;
import com.itxinfei.onsite.modules.admin.entity.SysRole;
import com.itxinfei.onsite.modules.admin.entity.SysRolePermission;
import com.itxinfei.onsite.modules.admin.entity.SysUser;
import com.itxinfei.onsite.modules.admin.entity.SysUserRole;
import com.itxinfei.onsite.modules.admin.mapper.SysPermissionMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRoleMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRolePermissionMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysUserMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysUserRoleMapper;
import com.itxinfei.onsite.starter.satoken.StpAdminUtil;

/**
 * 运营认证服务单测（08 §5.1；O-67 凭证错误码 20001 兜底＋防账号枚举）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminAuthServiceImplTest {

    private SysUserMapper sysUserMapper;
    private SysUserRoleMapper sysUserRoleMapper;
    private SysRoleMapper sysRoleMapper;
    private SysRolePermissionMapper sysRolePermissionMapper;
    private SysPermissionMapper sysPermissionMapper;
    private AdminAuthServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, SysUser.class);
        TableInfoHelper.initTableInfo(assistant, SysUserRole.class);
        TableInfoHelper.initTableInfo(assistant, SysRole.class);
        TableInfoHelper.initTableInfo(assistant, SysRolePermission.class);
        TableInfoHelper.initTableInfo(assistant, SysPermission.class);
    }

    @BeforeEach
    void setUp() {
        sysUserMapper = mock(SysUserMapper.class);
        sysUserRoleMapper = mock(SysUserRoleMapper.class);
        sysRoleMapper = mock(SysRoleMapper.class);
        sysRolePermissionMapper = mock(SysRolePermissionMapper.class);
        sysPermissionMapper = mock(SysPermissionMapper.class);
        service = new AdminAuthServiceImpl(sysUserMapper, sysUserRoleMapper, sysRoleMapper,
                sysRolePermissionMapper, sysPermissionMapper);
    }

    private SysUser user(int status, String rawPassword) {
        SysUser u = new SysUser();
        u.setId(1L);
        u.setUsername("admin");
        u.setRealName("超级管理员");
        u.setPasswordHash(BCrypt.hashpw(rawPassword, BCrypt.gensalt(10)));
        u.setStatus(status);
        return u;
    }

    @Test
    void loginSuccessReturnsTokenAndRoles() {
        when(sysUserMapper.selectOne(any())).thenReturn(user(1, "admin123"));
        when(sysUserMapper.update(isNull(), any())).thenReturn(1);
        SysUserRole ur = new SysUserRole();
        ur.setUserId(1L);
        ur.setRoleId(10L);
        when(sysUserRoleMapper.selectList(any())).thenReturn(List.of(ur));
        SysRole role = new SysRole();
        role.setId(10L);
        role.setRoleCode("SUPER_ADMIN");
        when(sysRoleMapper.selectList(any())).thenReturn(List.of(role));

        try (MockedStatic<StpAdminUtil> mocked = mockStatic(StpAdminUtil.class)) {
            mocked.when(StpAdminUtil::getTokenValue).thenReturn("token-abc");
            mocked.when(StpAdminUtil::getTokenTimeout).thenReturn(7200L);

            AdminLoginResp resp = service.login(new AdminLoginReq("admin", "admin123"));

            assertThat(resp.token()).isEqualTo("token-abc");
            assertThat(resp.expiresIn()).isEqualTo(7200L);
            assertThat(resp.userId()).isEqualTo("1");
            assertThat(resp.roles()).containsExactly("SUPER_ADMIN");
            mocked.verify(() -> StpAdminUtil.login(1L));
        }
    }

    @Test
    void loginWrongPasswordThrows20001() {
        when(sysUserMapper.selectOne(any())).thenReturn(user(1, "other-pass"));
        assertThatThrownBy(() -> service.login(new AdminLoginReq("admin", "admin123")))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> {
                    BusinessException be = (BusinessException) e;
                    assertThat(be.getErrorCode().getCode()).isEqualTo(20001);
                    assertThat(be.getMessage()).isEqualTo("账号或密码错误");
                });
    }

    @Test
    void loginUserNotFoundThrowsSameMessage() {
        when(sysUserMapper.selectOne(any())).thenReturn(null);
        assertThatThrownBy(() -> service.login(new AdminLoginReq("ghost", "admin123")))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getMessage()).isEqualTo("账号或密码错误"));
    }

    @Test
    void loginDisabledThrows20001() {
        when(sysUserMapper.selectOne(any())).thenReturn(user(0, "admin123"));
        assertThatThrownBy(() -> service.login(new AdminLoginReq("admin", "admin123")))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getMessage()).isEqualTo("账号已禁用，请联系超级管理员"));
    }

    private SysPermission perm(long id, long parentId, String code, int sort) {
        SysPermission p = new SysPermission();
        p.setId(id);
        p.setParentId(parentId);
        p.setPermCode(code);
        p.setPermName(code);
        p.setType(1);
        p.setSortOrder(sort);
        p.setIsActive(1);
        return p;
    }

    private void stubRolePermChain() {
        SysUserRole ur = new SysUserRole();
        ur.setUserId(1L);
        ur.setRoleId(10L);
        when(sysUserRoleMapper.selectList(any())).thenReturn(List.of(ur));
        SysRolePermission rp1 = new SysRolePermission();
        rp1.setRoleId(10L);
        rp1.setPermissionId(1L);
        SysRolePermission rp2 = new SysRolePermission();
        rp2.setRoleId(10L);
        rp2.setPermissionId(2L);
        when(sysRolePermissionMapper.selectList(any())).thenReturn(List.of(rp1, rp2));
    }

    @Test
    void permissionsBuildsParentChildTree() {
        stubRolePermChain();
        when(sysPermissionMapper.selectList(any())).thenReturn(List.of(
                perm(1L, 0L, "menu:system", 1), perm(2L, 1L, "system:role", 1)));
        try (MockedStatic<StpAdminUtil> mocked = mockStatic(StpAdminUtil.class)) {
            mocked.when(StpAdminUtil::getLoginIdAsLong).thenReturn(1L);

            List<AdminPermissionResp> tree = service.permissions();

            assertThat(tree).hasSize(1);
            assertThat(tree.get(0).id()).isEqualTo("1");
            assertThat(tree.get(0).children()).hasSize(1);
            assertThat(tree.get(0).children().get(0).id()).isEqualTo("2");
        }
    }

    @Test
    void permissionsPromotesOrphanToRoot() {
        stubRolePermChain();
        // parent_id=99 不在已授权集合 → 提升为根，避免孤儿子树被丢弃
        when(sysPermissionMapper.selectList(any())).thenReturn(List.of(perm(2L, 99L, "system:role", 1)));
        try (MockedStatic<StpAdminUtil> mocked = mockStatic(StpAdminUtil.class)) {
            mocked.when(StpAdminUtil::getLoginIdAsLong).thenReturn(1L);

            List<AdminPermissionResp> tree = service.permissions();

            assertThat(tree).hasSize(1);
            assertThat(tree.get(0).id()).isEqualTo("2");
            assertThat(tree.get(0).parentId()).isEqualTo("99");
        }
    }

    @Test
    void permissionsNoRolesReturnsEmpty() {
        when(sysUserRoleMapper.selectList(any())).thenReturn(List.of());
        try (MockedStatic<StpAdminUtil> mocked = mockStatic(StpAdminUtil.class)) {
            mocked.when(StpAdminUtil::getLoginIdAsLong).thenReturn(1L);
            assertThat(service.permissions()).isEmpty();
        }
    }
}