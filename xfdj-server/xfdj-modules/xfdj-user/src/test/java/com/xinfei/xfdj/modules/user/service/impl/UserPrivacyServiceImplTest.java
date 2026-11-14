package com.xinfei.xfdj.modules.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.common.error.ParamException;
import com.xinfei.xfdj.modules.user.dto.ConsentRevokeReq;
import com.xinfei.xfdj.modules.user.dto.ConsentStatusResp;
import com.xinfei.xfdj.modules.user.dto.DeleteDataResp;
import com.xinfei.xfdj.modules.user.dto.ProfileEditReq;
import com.xinfei.xfdj.modules.user.dto.ProfileEditResp;
import com.xinfei.xfdj.modules.user.entity.AuditQueue;
import com.xinfei.xfdj.modules.user.entity.ConsentLog;
import com.xinfei.xfdj.modules.user.entity.DeletionLog;
import com.xinfei.xfdj.modules.user.entity.User;
import com.xinfei.xfdj.modules.user.error.UserErrorCode;
import com.xinfei.xfdj.modules.user.mapper.AuditQueueMapper;
import com.xinfei.xfdj.modules.user.mapper.ConsentLogMapper;
import com.xinfei.xfdj.modules.user.mapper.DeletionLogMapper;
import com.xinfei.xfdj.modules.user.mapper.UserAddressMapper;
import com.xinfei.xfdj.modules.user.mapper.UserFootprintMapper;
import com.xinfei.xfdj.modules.user.mapper.UserMapper;

/**
 * PIPL 隐私权利单测（08 §2.9 privacy · 19 §7）。
 *
 * <p>覆盖：撤回同意（JSON 状态读写 + 审计日志）、删除权
 * （浏览/地址物理删除 + 审计、IM 跳过、非法 scope）、更正权
 * （人脸核校验 + SLA 截止 + 审核队列入队）。
 *
 * @author xfdj
 * @since 1.0.0
 */
class UserPrivacyServiceImplTest {

    private static final Long USER_A = 100L;

    private UserMapper userMapper;
    private ConsentLogMapper consentLogMapper;
    private DeletionLogMapper deletionLogMapper;
    private AuditQueueMapper auditQueueMapper;
    private UserFootprintMapper userFootprintMapper;
    private UserAddressMapper userAddressMapper;
    private UserPrivacyServiceImpl service;

    @BeforeEach
    void setUp() {
        userMapper = mock(UserMapper.class);
        consentLogMapper = mock(ConsentLogMapper.class);
        deletionLogMapper = mock(DeletionLogMapper.class);
        auditQueueMapper = mock(AuditQueueMapper.class);
        userFootprintMapper = mock(UserFootprintMapper.class);
        userAddressMapper = mock(UserAddressMapper.class);
        service = new UserPrivacyServiceImpl(userMapper, consentLogMapper,
                deletionLogMapper, auditQueueMapper, userFootprintMapper,
                userAddressMapper, new ObjectMapper());
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, User.class);
        TableInfoHelper.initTableInfo(assistant, ConsentLog.class);
        TableInfoHelper.initTableInfo(assistant, DeletionLog.class);
        TableInfoHelper.initTableInfo(assistant, AuditQueue.class);
    }

    private User sampleUser() {
        User u = new User();
        u.setId(USER_A);
        u.setConsentStatus(null); // NULL = 全部授予（默认态）
        return u;
    }

    // --- consentRevoke ---

    @Test
    void consentRevokeUpdatesStatusAndWritesAuditLog() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());

        ConsentStatusResp resp = service.consentRevoke(USER_A,
                new ConsentRevokeReq(List.of(1, 3)), "1.2.3.4");

        // 营销 + 位置撤回，画像保持授予
        assertThat(resp.marketing()).isEqualTo(0);
        assertThat(resp.profile()).isEqualTo(1);
        assertThat(resp.location()).isEqualTo(0);
        // 写 2 条审计日志（action=2 撤回）
        ArgumentCaptor<ConsentLog> captor = ArgumentCaptor.forClass(ConsentLog.class);
        verify(consentLogMapper, org.mockito.Mockito.times(2)).insert(captor.capture());
        assertThat(captor.getAllValues())
                .allSatisfy(log -> {
                    assertThat(log.getUserId()).isEqualTo(USER_A);
                    assertThat(log.getAction()).isEqualTo(2);
                    assertThat(log.getIp()).isEqualTo("1.2.3.4");
                });
        // 更新 user.consent_status
        verify(userMapper).updateById(any(User.class));
    }

    @Test
    void consentRevokeRejectsInvalidType() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());

        assertThatThrownBy(() -> service.consentRevoke(USER_A,
                new ConsentRevokeReq(List.of(4)), "1.2.3.4"))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("授权类型非法");
    }

    @Test
    void consentRevokeRejectsMissingUser() {
        when(userMapper.selectById(USER_A)).thenReturn(null);

        assertThatThrownBy(() -> service.consentRevoke(USER_A,
                new ConsentRevokeReq(List.of(1)), "1.2.3.4"))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.TOKEN_INVALID));
    }

    // --- deleteData ---

    @Test
    void deleteDataRemovesFootprintsAndAddresses() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());

        DeleteDataResp resp = service.deleteData(USER_A, List.of(1, 2));

        assertThat(resp.requestId()).isNotBlank();
        assertThat(resp.deletedScopes()).containsExactlyInAnyOrder(1, 2);
        verify(userFootprintMapper).delete(any());
        verify(userAddressMapper).delete(any());
        // 每个有效 scope 写一条审计日志（status=2 已物理删除）
        ArgumentCaptor<DeletionLog> captor = ArgumentCaptor.forClass(DeletionLog.class);
        verify(deletionLogMapper, org.mockito.Mockito.times(2)).insert(captor.capture());
        assertThat(captor.getAllValues())
                .allSatisfy(log -> {
                    assertThat(log.getUserId()).isEqualTo(USER_A);
                    assertThat(log.getStatus()).isEqualTo(2);
                    assertThat(log.getRequestId()).isEqualTo(resp.requestId());
                });
    }

    @Test
    void deleteDataSkipsImScopeSilently() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());

        DeleteDataResp resp = service.deleteData(USER_A, List.of(3));

        // IM M1 无数据，跳过不报错，不出现在 deletedScopes
        assertThat(resp.deletedScopes()).isEmpty();
        verify(userFootprintMapper, never()).delete(any());
        verify(userAddressMapper, never()).delete(any());
        verify(deletionLogMapper, never()).insert(any(DeletionLog.class));
    }

    @Test
    void deleteDataRejectsInvalidScope() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());

        assertThatThrownBy(() -> service.deleteData(USER_A, List.of(5)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("删除范围非法");
    }

    @Test
    void deleteDataRejectsEmptyScopes() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());

        assertThatThrownBy(() -> service.deleteData(USER_A, List.of()))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("删除范围不能为空");
    }

    @Test
    void deleteDataRejectsMissingUser() {
        when(userMapper.selectById(USER_A)).thenReturn(null);

        assertThatThrownBy(() -> service.deleteData(USER_A, List.of(1)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.TOKEN_INVALID));
    }

    // --- profileEditRequest ---

    @Test
    void profileEditRequestEnqueuesAuditForOtherData() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());
        doAnswer(inv -> {
            ((AuditQueue) inv.getArgument(0)).setId(7001L);
            return 1;
        }).when(auditQueueMapper).insert(any(AuditQueue.class));

        ProfileEditResp resp = service.profileEditRequest(USER_A,
                new ProfileEditReq(3, "旧值", "新值", null));

        assertThat(resp.requestId()).isEqualTo("7001");
        assertThat(resp.slaDeadline()).isNotNull();
        ArgumentCaptor<AuditQueue> captor = ArgumentCaptor.forClass(AuditQueue.class);
        verify(auditQueueMapper).insert(captor.capture());
        AuditQueue audit = captor.getValue();
        assertThat(audit.getUserId()).isEqualTo(USER_A);
        assertThat(audit.getRequestType()).isEqualTo(3);
        assertThat(audit.getStatus()).isEqualTo(0);
        assertThat(audit.getRequestBody()).contains("旧值").contains("新值");
    }

    @Test
    void profileEditRequestRequiresFaceVerifyForMobileChange() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());

        assertThatThrownBy(() -> service.profileEditRequest(USER_A,
                new ProfileEditReq(1, "13800000001", "13900000001", null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.FACE_VERIFY_FAILED));
        verify(auditQueueMapper, never()).insert(any(AuditQueue.class));
    }

    @Test
    void profileEditRequestRequiresFaceVerifyForNameChange() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());

        assertThatThrownBy(() -> service.profileEditRequest(USER_A,
                new ProfileEditReq(2, "旧名", "新名", "  ")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.FACE_VERIFY_FAILED));
    }

    @Test
    void profileEditRequestAcceptsFaceVerifyToken() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());
        doAnswer(inv -> {
            ((AuditQueue) inv.getArgument(0)).setId(7002L);
            return 1;
        }).when(auditQueueMapper).insert(any(AuditQueue.class));

        ProfileEditResp resp = service.profileEditRequest(USER_A,
                new ProfileEditReq(1, "13800000001", "13900000001", "face-token-abc"));

        assertThat(resp.requestId()).isEqualTo("7002");
        verify(auditQueueMapper).insert(any(AuditQueue.class));
    }
}