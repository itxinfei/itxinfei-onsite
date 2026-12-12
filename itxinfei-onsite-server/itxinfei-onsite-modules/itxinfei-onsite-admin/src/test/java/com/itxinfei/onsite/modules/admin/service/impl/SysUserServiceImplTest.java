/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营账号服务单测（08 §5.11；BCrypt 摘要/角色绑定/非法入参/审计脱敏）。
 */
package com.itxinfei.onsite.modules.admin.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCrypt;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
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

/**
 * 运营账号服务单测（08 §5.11；BCrypt 摘要/角色绑定/非法入参/审计脱敏）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class SysUserServiceImplTest {

    private SysUserMapper sysUserMapper;
    private SysUserRoleMapper sysUserRoleMapper;
    private SysRoleMapper sysRoleMapper;
    private AuditLogService auditLogService;
    private SysUserServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, SysUser.class);
        TableInfoHelper.initTableInfo(assistant, SysUserRole.class);
        TableInfoHelper.initTableInfo(assistant, SysRole.class);
    }

    @BeforeEach
    void setUp() {
        sysUserMapper = mock(SysUserMapper.class);
        sysUserRoleMapper = mock(SysUserRoleMapper.class);
        sysRoleMapper = mock(SysRoleMapper.class);
        auditLogService = mock(AuditLogService.class);
        service = new SysUserServiceImpl(sysUserMapper, sysUserRoleMapper, sysRoleMapper, auditLogService);
    }

    private SysUser user(long id, String username) {
        SysUser u = new SysUser();
        u.setId(id);
        u.setUsername(username);
        u.setRealName("姓名");
        u.setStatus(1);
        return u;
    }

    @Test
    void listMapsUsersWithBatchLoadedRoles() {
        Page<SysUser> page = new Page<>(1, 20);
        page.setRecords(List.of(user(1L, "admin")));
        page.setTotal(1);
        when(sysUserMapper.selectPage(any(), any())).thenReturn(page);
        SysUserRole ur = new SysUserRole();
        ur.setUserId(1L);
        ur.setRoleId(10L);
        when(sysUserRoleMapper.selectList(any())).thenReturn(List.of(ur));
        SysRole role = new SysRole();
        role.setId(10L);
        role.setRoleCode("SUPER_ADMIN");
        when(sysRoleMapper.selectList(any())).thenReturn(List.of(role));

        PageResult<SysUserListResp> result = service.list(null, null, 1, 20);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).id()).isEqualTo("1");
        assertThat(result.getList().get(0).roles()).containsExactly("SUPER_ADMIN");
    }

    @Test
    void createHashesPasswordBindsRolesAndRedactsAudit() {
        when(sysRoleMapper.selectCount(any())).thenReturn(1L);
        when(sysUserMapper.insert(any(SysUser.class))).thenAnswer(inv -> {
            inv.getArgument(0, SysUser.class).setId(100L);
            return 1;
        });
        SysUserCreateReq req = new SysUserCreateReq("newadmin", "secret123", "新管理员",
                "13800000000", "a@b.com", List.of(10L), 1);

        String id = service.create(req, "1.2.3.4", "UA");

        assertThat(id).isEqualTo("100");
        ArgumentCaptor<SysUser> userCaptor = ArgumentCaptor.forClass(SysUser.class);
        verify(sysUserMapper).insert(userCaptor.capture());
        assertThat(BCrypt.checkpw("secret123", userCaptor.getValue().getPasswordHash())).isTrue();
        assertThat(userCaptor.getValue().getStatus()).isEqualTo(1);

        ArgumentCaptor<SysUserRole> bindCaptor = ArgumentCaptor.forClass(SysUserRole.class);
        verify(sysUserRoleMapper).insert(bindCaptor.capture());
        assertThat(bindCaptor.getValue().getUserId()).isEqualTo(100L);
        assertThat(bindCaptor.getValue().getRoleId()).isEqualTo(10L);

        ArgumentCaptor<Object> bodyCaptor = ArgumentCaptor.forClass(Object.class);
        verify(auditLogService).record(eq("CREATE_SYS_USER"), eq("SYS_USER"), eq("100"),
                bodyCaptor.capture(), eq("1.2.3.4"), eq("UA"));
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) bodyCaptor.getValue();
        assertThat(body).doesNotContainKeys("password", "mobile", "email");
        assertThat(body).containsKeys("username", "roleIds", "status");
    }

    @Test
    void createWithNullRoleIdsDefaultsStatusAndBindsNothing() {
        when(sysUserMapper.insert(any(SysUser.class))).thenAnswer(inv -> {
            inv.getArgument(0, SysUser.class).setId(101L);
            return 1;
        });
        SysUserCreateReq req = new SysUserCreateReq("solo", "secret123", null, null, null, null, null);

        String id = service.create(req, "1.2.3.4", "UA");

        assertThat(id).isEqualTo("101");
        ArgumentCaptor<SysUser> captor = ArgumentCaptor.forClass(SysUser.class);
        verify(sysUserMapper).insert(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(1);
        verify(sysUserRoleMapper, never()).insert(any(SysUserRole.class));
    }

    @Test
    void createInvalidRoleThrowsParamException() {
        when(sysRoleMapper.selectCount(any())).thenReturn(0L);
        SysUserCreateReq req = new SysUserCreateReq("x", "secret123", null, null, null, List.of(99L), 1);

        assertThatThrownBy(() -> service.create(req, "1.2.3.4", "UA"))
                .isInstanceOf(ParamException.class);
        verify(sysUserMapper, never()).insert(any(SysUser.class));
    }

    @Test
    void createInvalidStatusThrowsParamException() {
        SysUserCreateReq req = new SysUserCreateReq("x", "secret123", null, null, null, null, 5);

        assertThatThrownBy(() -> service.create(req, "1.2.3.4", "UA"))
                .isInstanceOf(ParamException.class);
        verify(sysUserMapper, never()).insert(any(SysUser.class));
    }
}