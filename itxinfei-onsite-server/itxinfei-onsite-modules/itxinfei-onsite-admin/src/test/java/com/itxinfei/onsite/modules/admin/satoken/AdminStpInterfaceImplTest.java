/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端 RBAC 加载单测（Sa-Token StpInterface，loginType 隔离：非 admin 返回空不查库）。
 */
package com.itxinfei.onsite.modules.admin.satoken;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.modules.admin.entity.SysPermission;
import com.itxinfei.onsite.modules.admin.entity.SysRole;
import com.itxinfei.onsite.modules.admin.entity.SysRolePermission;
import com.itxinfei.onsite.modules.admin.entity.SysUserRole;
import com.itxinfei.onsite.modules.admin.mapper.SysPermissionMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRoleMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRolePermissionMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysUserRoleMapper;

/**
 * 运营端 RBAC 加载单测（Sa-Token StpInterface，loginType 隔离：非 admin 返回空不查库）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminStpInterfaceImplTest {

    private SysUserRoleMapper sysUserRoleMapper;
    private SysRoleMapper sysRoleMapper;
    private SysRolePermissionMapper sysRolePermissionMapper;
    private SysPermissionMapper sysPermissionMapper;
    private AdminStpInterfaceImpl stpInterface;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, SysUserRole.class);
        TableInfoHelper.initTableInfo(assistant, SysRole.class);
        TableInfoHelper.initTableInfo(assistant, SysRolePermission.class);
        TableInfoHelper.initTableInfo(assistant, SysPermission.class);
    }

    @BeforeEach
    void setUp() {
        sysUserRoleMapper = mock(SysUserRoleMapper.class);
        sysRoleMapper = mock(SysRoleMapper.class);
        sysRolePermissionMapper = mock(SysRolePermissionMapper.class);
        sysPermissionMapper = mock(SysPermissionMapper.class);
        stpInterface = new AdminStpInterfaceImpl(sysUserRoleMapper, sysRoleMapper,
                sysRolePermissionMapper, sysPermissionMapper);
    }

    private SysUserRole userRole(long roleId) {
        SysUserRole ur = new SysUserRole();
        ur.setUserId(1L);
        ur.setRoleId(roleId);
        return ur;
    }

    private SysRolePermission rolePerm(long permId) {
        SysRolePermission rp = new SysRolePermission();
        rp.setRoleId(10L);
        rp.setPermissionId(permId);
        return rp;
    }

    private SysPermission perm(long id, String code) {
        SysPermission p = new SysPermission();
        p.setId(id);
        p.setPermCode(code);
        p.setIsActive(1);
        return p;
    }

    @Test
    void permissionListForAdminLoadsPermCodes() {
        when(sysUserRoleMapper.selectList(any())).thenReturn(List.of(userRole(10L)));
        when(sysRolePermissionMapper.selectList(any())).thenReturn(List.of(rolePerm(1L), rolePerm(2L)));
        when(sysPermissionMapper.selectList(any())).thenReturn(List.of(perm(1L, "system:role"), perm(2L, "system:user")));

        List<String> perms = stpInterface.getPermissionList(1L, "admin");

        assertThat(perms).containsExactly("system:role", "system:user");
    }

    @Test
    void permissionListForNonAdminReturnsEmptyWithoutQuery() {
        assertThat(stpInterface.getPermissionList(1L, "user")).isEmpty();
        assertThat(stpInterface.getPermissionList(1L, "merchant")).isEmpty();
        verifyNoInteractions(sysUserRoleMapper, sysRolePermissionMapper, sysPermissionMapper);
    }

    @Test
    void permissionListNoRolesReturnsEmpty() {
        when(sysUserRoleMapper.selectList(any())).thenReturn(List.of());
        assertThat(stpInterface.getPermissionList(1L, "admin")).isEmpty();
        verifyNoInteractions(sysRolePermissionMapper, sysPermissionMapper);
    }

    @Test
    void roleListForAdminLoadsRoleCodes() {
        when(sysUserRoleMapper.selectList(any())).thenReturn(List.of(userRole(10L)));
        SysRole role = new SysRole();
        role.setId(10L);
        role.setRoleCode("SUPER_ADMIN");
        when(sysRoleMapper.selectList(any())).thenReturn(List.of(role));

        assertThat(stpInterface.getRoleList(1L, "admin")).containsExactly("SUPER_ADMIN");
    }

    @Test
    void roleListForNonAdminReturnsEmptyWithoutQuery() {
        assertThat(stpInterface.getRoleList(1L, "user")).isEmpty();
        verifyNoInteractions(sysUserRoleMapper, sysRoleMapper);
    }
}