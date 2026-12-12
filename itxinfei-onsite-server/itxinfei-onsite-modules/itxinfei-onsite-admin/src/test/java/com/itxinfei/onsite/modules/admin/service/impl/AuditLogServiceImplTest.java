/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：操作审计服务单测（O-39① 异步写：请求线程定格登录态/操作时间，线程池落库＋失败重试）。
 */
package com.itxinfei.onsite.modules.admin.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.admin.dto.AuditLogResp;
import com.itxinfei.onsite.modules.admin.entity.AuditLog;
import com.itxinfei.onsite.modules.admin.mapper.AuditLogMapper;
import com.itxinfei.onsite.starter.satoken.StpAdminUtil;

/**
 * 操作审计服务单测（O-39① 异步写：请求线程定格登录态/操作时间，线程池落库＋失败重试）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AuditLogServiceImplTest {

    private AuditLogMapper auditLogMapper;
    private AuditLogServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, AuditLog.class);
    }

    @BeforeEach
    void setUp() {
        auditLogMapper = mock(AuditLogMapper.class);
        service = new AuditLogServiceImpl(auditLogMapper, JsonMapper.builder().findAndAddModules().build());
    }

    private AuditLog entry() {
        AuditLog a = new AuditLog();
        a.setId(1L);
        a.setOperatorType(1);
        a.setOperatorId(5L);
        a.setAction("CREATE_SYS_USER");
        a.setTargetType("SYS_USER");
        a.setTargetId("100");
        a.setIp("1.2.3.4");
        a.setCreatedAt(LocalDateTime.of(2026, 11, 13, 10, 0, 0));
        return a;
    }

    @Test
    void queryMapsRecordsWithStringIds() {
        Page<AuditLog> page = new Page<>(1, 20);
        page.setRecords(List.of(entry()));
        page.setTotal(1);
        when(auditLogMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<AuditLogResp> result = service.query(null, null, null, null, null, null,
                null, null, 1, 20);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
        AuditLogResp resp = result.getList().get(0);
        assertThat(resp.id()).isEqualTo("1");
        assertThat(resp.operatorId()).isEqualTo("5");
        assertThat(resp.operatorType()).isEqualTo(1);
        assertThat(resp.action()).isEqualTo("CREATE_SYS_USER");
    }

    @Test
    @SuppressWarnings("unchecked")
    void queryAppliesFilterColumns() {
        Page<AuditLog> page = new Page<>(1, 20);
        page.setRecords(List.of());
        page.setTotal(0);
        when(auditLogMapper.selectPage(any(), any())).thenReturn(page);

        service.query(1, 5L, "CREATE_SYS_USER", "SYS_USER", "100", "1.2.3.4",
                LocalDateTime.of(2026, 11, 1, 0, 0), LocalDateTime.of(2026, 11, 13, 0, 0), 1, 20);

        ArgumentCaptor<Wrapper<AuditLog>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(auditLogMapper).selectPage(any(), captor.capture());
        String sql = captor.getValue().getSqlSegment();
        assertThat(sql).contains("operator_type").contains("operator_id").contains("action")
                .contains("target_type").contains("target_id").contains("ip").contains("created_at");
    }

    @Test
    void recordWritesAsyncWithAdminOperatorAndRedactedBody() {
        try (MockedStatic<StpAdminUtil> mocked = mockStatic(StpAdminUtil.class)) {
            mocked.when(StpAdminUtil::getLoginIdAsLong).thenReturn(5L);

            service.record("CREATE_SYS_USER", "SYS_USER", "100",
                    Map.of("username", "newadmin"), "1.2.3.4", "UA");

            ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
            verify(auditLogMapper, timeout(2000)).insert(captor.capture());
            AuditLog saved = captor.getValue();
            assertThat(saved.getOperatorType()).isEqualTo(1);
            assertThat(saved.getOperatorId()).isEqualTo(5L);
            assertThat(saved.getAction()).isEqualTo("CREATE_SYS_USER");
            assertThat(saved.getTargetId()).isEqualTo("100");
            assertThat(saved.getIp()).isEqualTo("1.2.3.4");
            assertThat(saved.getUserAgent()).isEqualTo("UA");
            assertThat(saved.getRequestBody()).contains("newadmin");
            assertThat(saved.getCreatedAt()).isNotNull();
        }
    }

    @Test
    void recordRetriesOnceOnTransientFailure() {
        when(auditLogMapper.insert(any(AuditLog.class)))
                .thenThrow(new RuntimeException("db down"))
                .thenReturn(1);
        try (MockedStatic<StpAdminUtil> mocked = mockStatic(StpAdminUtil.class)) {
            mocked.when(StpAdminUtil::getLoginIdAsLong).thenReturn(5L);

            service.record("ASSIGN_ROLE_PERMISSION", "SYS_ROLE", "10", Map.of(), "1.2.3.4", "UA");

            verify(auditLogMapper, timeout(2000).times(2)).insert(any(AuditLog.class));
        }
    }
}