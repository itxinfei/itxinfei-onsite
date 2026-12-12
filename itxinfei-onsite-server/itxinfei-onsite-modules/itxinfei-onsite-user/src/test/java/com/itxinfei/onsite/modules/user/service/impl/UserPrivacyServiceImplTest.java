/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：PIPL 隐私权利单测（08 §2.9 privacy · 19 §7，O-65 M1 全六接口）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import tools.jackson.databind.ObjectMapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.user.dto.AccountDeactivateResp;
import com.itxinfei.onsite.modules.user.dto.ConsentRevokeReq;
import com.itxinfei.onsite.modules.user.dto.ConsentStatusResp;
import com.itxinfei.onsite.modules.user.dto.DataExportResp;
import com.itxinfei.onsite.modules.user.dto.DataSummaryResp;
import com.itxinfei.onsite.modules.user.dto.DeleteDataResp;
import com.itxinfei.onsite.modules.user.dto.ProfileEditReq;
import com.itxinfei.onsite.modules.user.dto.ProfileEditResp;
import com.itxinfei.onsite.modules.user.entity.AuditQueue;
import com.itxinfei.onsite.modules.user.entity.ConsentLog;
import com.itxinfei.onsite.modules.user.entity.DeletionLog;
import com.itxinfei.onsite.modules.user.entity.Notification;
import com.itxinfei.onsite.modules.user.entity.User;
import com.itxinfei.onsite.modules.user.error.UserErrorCode;
import com.itxinfei.onsite.modules.user.mapper.AuditQueueMapper;
import com.itxinfei.onsite.modules.user.mapper.ConsentLogMapper;
import com.itxinfei.onsite.modules.user.mapper.DeletionLogMapper;
import com.itxinfei.onsite.modules.user.mapper.NotificationMapper;
import com.itxinfei.onsite.modules.user.mapper.UserAddressMapper;
import com.itxinfei.onsite.modules.user.mapper.UserFootprintMapper;
import com.itxinfei.onsite.modules.user.mapper.UserMapper;
import com.itxinfei.onsite.modules.user.port.OrderStatsPort;

/**
 * PIPL 隐私权利单测（08 §2.9 privacy · 19 §7，O-65 M1 全六接口）。
 *
 * <p>覆盖：撤回同意（JSON 状态读写 + 审计日志）、删除权
 * （浏览/地址物理删除 + 审计、IM 跳过、非法 scope）、更正权
 * （人脸核校验 + SLA 截止 + 审核队列入队）、查阅权（脱敏 + 计数）、
 * 数据可携权（限频 7 天/次 + audit_queue + 消息中心推送）、
 * 注销权（冷静期幂等 + 进行中订单/售后拦截）。
 *
 * @author itxinfei-onsite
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
    private NotificationMapper notificationMapper;
    private OrderStatsPort orderStatsPort;
    private UserPrivacyServiceImpl service;

    @BeforeEach
    void setUp() {
        userMapper = mock(UserMapper.class);
        consentLogMapper = mock(ConsentLogMapper.class);
        deletionLogMapper = mock(DeletionLogMapper.class);
        auditQueueMapper = mock(AuditQueueMapper.class);
        userFootprintMapper = mock(UserFootprintMapper.class);
        userAddressMapper = mock(UserAddressMapper.class);
        notificationMapper = mock(NotificationMapper.class);
        orderStatsPort = mock(OrderStatsPort.class);
        service = new UserPrivacyServiceImpl(userMapper, consentLogMapper,
                deletionLogMapper, auditQueueMapper, userFootprintMapper,
                userAddressMapper, notificationMapper, orderStatsPort,
                new ObjectMapper());
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, User.class);
        TableInfoHelper.initTableInfo(assistant, ConsentLog.class);
        TableInfoHelper.initTableInfo(assistant, DeletionLog.class);
        TableInfoHelper.initTableInfo(assistant, AuditQueue.class);
        TableInfoHelper.initTableInfo(assistant, Notification.class);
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

    // --- dataSummary ---

    @Test
    void dataSummaryReturnsMaskedInfoAndCounts() {
        User user = sampleUser();
        user.setRealName("张三丰");
        user.setMobile("13812341234");
        when(userMapper.selectById(USER_A)).thenReturn(user);
        when(userAddressMapper.selectCount(any())).thenReturn(3L);
        when(orderStatsPort.countByUserId(USER_A)).thenReturn(12L);
        when(userFootprintMapper.selectCount(any())).thenReturn(45L);

        DataSummaryResp resp = service.dataSummary(USER_A);

        // 实名脱敏（张*丰）、手机脱敏（138****1234），30 §9.7 惯例
        assertThat(resp.realName()).isEqualTo("张*丰");
        assertThat(resp.mobile()).isEqualTo("138****1234");
        assertThat(resp.addressCount()).isEqualTo(3L);
        assertThat(resp.orderCount()).isEqualTo(12L);
        assertThat(resp.footprintCount()).isEqualTo(45L);
        // IM 会话数 M1 无 IM 模块恒 0（19 §7 L292）
        assertThat(resp.imSessionCount()).isEqualTo(0L);
    }

    @Test
    void dataSummaryMasksTwoCharName() {
        User user = sampleUser();
        user.setRealName("李明");
        user.setMobile("13800000000");
        when(userMapper.selectById(USER_A)).thenReturn(user);

        DataSummaryResp resp = service.dataSummary(USER_A);

        // 两字姓名保留姓 + *（李*）；11 位手机 138****0000
        assertThat(resp.realName()).isEqualTo("李*");
        assertThat(resp.mobile()).isEqualTo("138****0000");
    }

    @Test
    void dataSummaryRejectsMissingUser() {
        when(userMapper.selectById(USER_A)).thenReturn(null);

        assertThatThrownBy(() -> service.dataSummary(USER_A))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.TOKEN_INVALID));
    }

    @Test
    void dataSummaryMasksShortMobileNumber() {
        User user = sampleUser();
        user.setMobile("123456"); // 脏数据/短号不足 8 位，按位全掩防全号暴露（O-65 审查 S3）
        when(userMapper.selectById(USER_A)).thenReturn(user);

        DataSummaryResp resp = service.dataSummary(USER_A);

        assertThat(resp.mobile()).isEqualTo("******");
    }

    // --- dataExport ---

    @Test
    void dataExportWritesAuditAndPushesNotification() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());
        when(auditQueueMapper.insertExportIfNotRateLimited(any(), any(), any(), any(), any()))
                .thenReturn(1); // 条件插入成功（7 天内无记录）

        DataExportResp resp = service.dataExport(USER_A);

        // 条件插入参数：request_type=4 由 SQL 落库；sla_deadline=24h 过期点、cutoff=7 天窗口起点
        ArgumentCaptor<Long> idCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<LocalDateTime> slaCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> cutoffCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(auditQueueMapper).insertExportIfNotRateLimited(idCaptor.capture(),
                org.mockito.ArgumentMatchers.eq(USER_A), bodyCaptor.capture(),
                slaCaptor.capture(), cutoffCaptor.capture());
        Long auditId = idCaptor.getValue();
        assertThat(auditId).isNotNull();
        assertThat(bodyCaptor.getValue()).contains("scope").contains("zip");
        assertThat(slaCaptor.getValue()).isAfter(LocalDateTime.now().plusHours(23)); // 链接 24h 过期点
        assertThat(cutoffCaptor.getValue()).isBefore(LocalDateTime.now().minusDays(6)); // 限频窗口 7 天
        // M1 Mock：受理即完成，status=1 可下载（19 §7 L293）
        assertThat(resp.requestId()).isEqualTo(String.valueOf(auditId));
        assertThat(resp.status()).isEqualTo(1);
        // 推送消息中心（type=2 系统，recipient_type=1 用户）
        ArgumentCaptor<Notification> notifCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper).insert(notifCaptor.capture());
        Notification notification = notifCaptor.getValue();
        assertThat(notification.getRecipientType()).isEqualTo(1);
        assertThat(notification.getRecipientId()).isEqualTo(USER_A);
        assertThat(notification.getType()).isEqualTo(2);
        assertThat(notification.getLink()).contains(String.valueOf(auditId));
        assertThat(notification.getIsRead()).isEqualTo(0);
        // 状态更新为可下载（O-65 审查 S2：断言真实落库值）
        ArgumentCaptor<AuditQueue> updateCaptor = ArgumentCaptor.forClass(AuditQueue.class);
        verify(auditQueueMapper).updateById(updateCaptor.capture());
        assertThat(updateCaptor.getValue().getId()).isEqualTo(auditId);
        assertThat(updateCaptor.getValue().getStatus()).isEqualTo(1);
    }

    @Test
    void dataExportRejectsWhenWithinInterval() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());
        // 条件插入返回 0 = 限频命中（7 天内已有导出记录，原子仲裁）
        when(auditQueueMapper.insertExportIfNotRateLimited(any(), any(), any(), any(), any()))
                .thenReturn(0);
        AuditQueue last = new AuditQueue();
        last.setUserId(USER_A);
        last.setRequestType(4);
        last.setCreatedAt(LocalDateTime.now().minusDays(3)); // 3 天前 < 7 天间隔
        when(auditQueueMapper.selectOne(any())).thenReturn(last);

        assertThatThrownBy(() -> service.dataExport(USER_A))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("数据导出限 7 天 1 次")
                .hasMessageContaining(last.getCreatedAt().toString());
        verify(notificationMapper, never()).insert(any(Notification.class));
    }

    @Test
    void dataExportAllowsWhenIntervalElapsed() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());
        when(auditQueueMapper.insertExportIfNotRateLimited(any(), any(), any(), any(), any()))
                .thenReturn(1); // 7 天窗口外，条件插入成功

        DataExportResp resp = service.dataExport(USER_A);

        assertThat(resp.status()).isEqualTo(1);
        verify(auditQueueMapper).insertExportIfNotRateLimited(any(), any(), any(), any(), any());
        verify(notificationMapper).insert(any(Notification.class));
    }

    // --- accountDeactivate ---

    @Test
    void accountDeactivateEntersCoolingPeriod() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());
        when(orderStatsPort.hasActiveByUserId(USER_A)).thenReturn(false);
        when(orderStatsPort.hasProcessingRefundByUserId(USER_A)).thenReturn(false);

        AccountDeactivateResp resp = service.accountDeactivate(USER_A);

        assertThat(resp.cancelStatus()).isEqualTo(1); // 冷静期
        assertThat(resp.deactivateAt()).isNotNull();
        // 冷静期截止 = 起点 + 14 天（19 §7）
        assertThat(resp.coolingDeadline()).isEqualTo(resp.deactivateAt().plusDays(14));
        // 写 user.cancel_status=1 + deactivate_at
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        assertThat(captor.getValue().getCancelStatus()).isEqualTo(1);
        assertThat(captor.getValue().getDeactivateAt()).isNotNull();
    }

    @Test
    void accountDeactivateIdempotentWhenAlreadyCooling() {
        User user = sampleUser();
        user.setCancelStatus(1);
        LocalDateTime existingDeactivateAt = LocalDateTime.now().minusDays(5);
        user.setDeactivateAt(existingDeactivateAt);
        when(userMapper.selectById(USER_A)).thenReturn(user);

        AccountDeactivateResp resp = service.accountDeactivate(USER_A);

        // 幂等：返回既有冷静期信息，不重置起点、不重复写库
        assertThat(resp.cancelStatus()).isEqualTo(1);
        assertThat(resp.deactivateAt()).isEqualTo(existingDeactivateAt);
        assertThat(resp.coolingDeadline()).isEqualTo(existingDeactivateAt.plusDays(14));
        verify(userMapper, never()).updateById(any(User.class));
        verify(orderStatsPort, never()).hasActiveByUserId(USER_A);
    }

    @Test
    void accountDeactivateRejectsActiveOrder() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());
        when(orderStatsPort.hasActiveByUserId(USER_A)).thenReturn(true);

        assertThatThrownBy(() -> service.accountDeactivate(USER_A))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("存在进行中的订单");
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void accountDeactivateRejectsProcessingRefund() {
        when(userMapper.selectById(USER_A)).thenReturn(sampleUser());
        when(orderStatsPort.hasActiveByUserId(USER_A)).thenReturn(false);
        when(orderStatsPort.hasProcessingRefundByUserId(USER_A)).thenReturn(true);

        assertThatThrownBy(() -> service.accountDeactivate(USER_A))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("存在进行中的售后");
        verify(userMapper, never()).updateById(any(User.class));
    }

    @Test
    void accountDeactivateRejectsMissingUser() {
        when(userMapper.selectById(USER_A)).thenReturn(null);

        assertThatThrownBy(() -> service.accountDeactivate(USER_A))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.TOKEN_INVALID));
    }

    @Test
    void accountDeactivateRejectsWhenAlreadyDeactivated() {
        User user = sampleUser();
        user.setCancelStatus(2); // 已注销终态：拒绝重复申请，防删除时钟后推（O-65 审查 W1）
        when(userMapper.selectById(USER_A)).thenReturn(user);

        assertThatThrownBy(() -> service.accountDeactivate(USER_A))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("账户已注销");
        verify(userMapper, never()).updateById(any(User.class));
        verify(orderStatsPort, never()).hasActiveByUserId(USER_A);
    }
}