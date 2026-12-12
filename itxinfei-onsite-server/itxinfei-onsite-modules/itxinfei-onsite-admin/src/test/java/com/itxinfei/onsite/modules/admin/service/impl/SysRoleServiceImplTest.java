/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：角色服务单测（08 §5.11；全量覆盖赋权/请求内重复 40005/非法权限/空列表清空）。
 */
package com.itxinfei.onsite.modules.admin.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.admin.dto.RolePermissionAssignReq;
import com.itxinfei.onsite.modules.admin.dto.SysRoleListResp;
import com.itxinfei.onsite.modules.admin.entity.SysPermission;
import com.itxinfei.onsite.modules.admin.entity.SysRole;
import com.itxinfei.onsite.modules.admin.entity.SysRolePermission;
import com.itxinfei.onsite.modules.admin.mapper.SysPermissionMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRoleMapper;
import com.itxinfei.onsite.modules.admin.mapper.SysRolePermissionMapper;
import com.itxinfei.onsite.modules.admin.service.AuditLogService;

/**
 * 角色服务单测（08 §5.11；全量覆盖赋权/请求内重复 40005/非法权限/空列表清空）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class SysRoleServiceImplTest {

    private SysRoleMapper sysRoleMapper;
    private SysRolePermissionMapper sysRolePermissionMapper;
    private SysPermissionMapper sysPermissionMapper;
    private AuditLogService auditLogService;
    private SysRoleServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, SysRole.class);
        TableInfoHelper.initTableInfo(assistant, SysRolePermission.class);
        TableInfoHelper.initTableInfo(assistant, SysPermission.class);
    }

    @BeforeEach
    void setUp() {
        sysRoleMapper = mock(SysRoleMapper.class);
        sysRolePermissionMapper = mock(SysRolePermissionMapper.class);
        sysPermissionMapper = mock(SysPermissionMapper.class);
        auditLogService = mock(AuditLogService.class);
        service = new SysRoleServiceImpl(sysRoleMapper, sysRolePermissionMapper, sysPermissionMapper, auditLogService);
    }

    private SysRole role() {
        SysRole r = new SysRole();
        r.setId(10L);
        r.setRoleCode("OPERATION");
        r.setRoleName("运营管理员");
        r.setIsSystem(1);
        return r;
    }

    private SysRolePermission rolePerm(long permId) {
        SysRolePermission rp = new SysRolePermission();
        rp.setRoleId(10L);
        rp.setPermissionId(permId);
        return rp;
    }

    @Test
    void listMapsRolesWithPermissionIds() {
        when(sysRoleMapper.selectList(any())).thenReturn(List.of(role()));
        when(sysRolePermissionMapper.selectList(any())).thenReturn(List.of(rolePerm(1L), rolePerm(2L)));

        List<SysRoleListResp> list = service.list();

        assertThat(list).hasSize(1);
        assertThat(list.get(0).id()).isEqualTo("10");
        assertThat(list.get(0).roleCode()).isEqualTo("OPERATION");
        assertThat(list.get(0).permissionIds()).containsExactly("1", "2");
    }

    @Test
    void assignPermissionsReplacesAllAndAudits() {
        when(sysRoleMapper.selectById(10L)).thenReturn(role());
        when(sysPermissionMapper.selectCount(any())).thenReturn(2L);

        service.assignPermissions(10L, new RolePermissionAssignReq(List.of(1L, 2L)), "1.2.3.4", "UA");

        verify(sysRolePermissionMapper).delete(any());
        ArgumentCaptor<SysRolePermission> captor = ArgumentCaptor.forClass(SysRolePermission.class);
        verify(sysRolePermissionMapper, times(2)).insert(captor.capture());
        assertThat(captor.getAllValues()).extracting(SysRolePermission::getPermissionId)
                .containsExactly(1L, 2L);
        assertThat(captor.getAllValues()).allSatisfy(rp -> assertThat(rp.getRoleId()).isEqualTo(10L));
        verify(auditLogService).record(eq("ASSIGN_ROLE_PERMISSION"), eq("SYS_ROLE"), eq("10"),
                any(), eq("1.2.3.4"), eq("UA"));
    }

    @Test
    void assignPermissionsDuplicateThrows40005() {
        when(sysRoleMapper.selectById(10L)).thenReturn(role());

        assertThatThrownBy(() -> service.assignPermissions(10L,
                new RolePermissionAssignReq(List.of(1L, 1L)), "1.2.3.4", "UA"))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode().getCode()).isEqualTo(40005));
        verify(sysRolePermissionMapper, never()).delete(any());
        verify(sysRolePermissionMapper, never()).insert(any(SysRolePermission.class));
    }

    @Test
    void assignPermissionsInvalidPermThrowsParamException() {
        when(sysRoleMapper.selectById(10L)).thenReturn(role());
        when(sysPermissionMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> service.assignPermissions(10L,
                new RolePermissionAssignReq(List.of(1L, 99L)), "1.2.3.4", "UA"))
                .isInstanceOf(ParamException.class);
        verify(sysRolePermissionMapper, never()).delete(any());
        verify(sysRolePermissionMapper, never()).insert(any(SysRolePermission.class));
    }

    @Test
    void assignPermissionsRoleNotFoundThrowsParamException() {
        when(sysRoleMapper.selectById(10L)).thenReturn(null);

        assertThatThrownBy(() -> service.assignPermissions(10L,
                new RolePermissionAssignReq(List.of(1L)), "1.2.3.4", "UA"))
                .isInstanceOf(ParamException.class);
        verify(sysRolePermissionMapper, never()).delete(any());
    }

    @Test
    void assignPermissionsEmptyClearsWithoutInsert() {
        when(sysRoleMapper.selectById(10L)).thenReturn(role());

        service.assignPermissions(10L, new RolePermissionAssignReq(List.of()), "1.2.3.4", "UA");

        verify(sysRolePermissionMapper).delete(any());
        verify(sysRolePermissionMapper, never()).insert(any(SysRolePermission.class));
        verify(sysPermissionMapper, never()).selectCount(any());
    }
}