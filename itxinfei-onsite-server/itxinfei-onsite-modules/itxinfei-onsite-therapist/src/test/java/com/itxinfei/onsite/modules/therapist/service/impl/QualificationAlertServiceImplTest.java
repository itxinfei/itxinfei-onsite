/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师资质预警服务单测（08 §5.4 B12）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.admin.api.AuditLogApi;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExemptReq;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExemptResp;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExpiringItem;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExpiringResp;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.entity.TherapistQualification;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistQualificationMapper;

/**
 * 技师资质预警服务单测（08 §5.4 B12）。
 *
 * <p>覆盖：expiring 空队列 / 过滤（技师缺失、城市、姓名）/ 排序与五档档位、
 * exempt 入参校验 / 天数钳制 / 资质前置 / 一次性 SETNX 拒绝重复 / 审计留痕与出参。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class QualificationAlertServiceImplTest {

    private static final String THERAPIST_ID_STR = "8001";
    private static final Long THERAPIST_ID = 8001L;
    private static final Long QUAL_ID = 9001L;
    private static final Integer QUAL_TYPE = 1;

    private TherapistQualificationMapper qualificationMapper;
    private TherapistMapper therapistMapper;
    @SuppressWarnings("unchecked")
    private RBucket<String> bucket;
    private AuditLogApi auditLogApi;
    private QualificationAlertServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Therapist.class);
        TableInfoHelper.initTableInfo(assistant, TherapistQualification.class);
    }

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        qualificationMapper = mock(TherapistQualificationMapper.class);
        therapistMapper = mock(TherapistMapper.class);
        RedissonClient redissonClient = mock(RedissonClient.class);
        bucket = mock(RBucket.class);
        auditLogApi = mock(AuditLogApi.class);
        when(redissonClient.getBucket(anyString())).thenAnswer(inv -> bucket);
        service = new QualificationAlertServiceImpl(
                qualificationMapper, therapistMapper, redissonClient, auditLogApi);
    }

    private Therapist therapist(Long id, String name, Integer cityId, Integer status) {
        Therapist t = new Therapist();
        t.setId(id);
        t.setName(name);
        t.setCityId(cityId);
        t.setStatus(status);
        return t;
    }

    private TherapistQualification qual(Long id, Long therapistId, LocalDate validUntil) {
        TherapistQualification q = new TherapistQualification();
        q.setId(id);
        q.setTherapistId(therapistId);
        q.setQualType(QUAL_TYPE);
        q.setCertNo("HN-" + id);
        q.setValidUntil(validUntil);
        q.setAuditStatus(1);
        return q;
    }

    // --- expiring ---

    @Test
    void expiringReturnsEmptyWhenNoQualifications() {
        when(qualificationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        QualificationExpiringResp resp = service.expiring(null, null, null);

        assertThat(resp.total()).isZero();
        assertThat(resp.items()).isEmpty();
        verify(therapistMapper, never()).selectBatchIds(anyCollection());
    }

    @Test
    void expiringSortsByRemainingDaysAndComputesLevel() {
        LocalDate today = LocalDate.now();
        when(qualificationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                qual(QUAL_ID, THERAPIST_ID, today.plusDays(20)),      // level 30
                qual(QUAL_ID + 1, THERAPIST_ID + 1, today.minusDays(2)), // level 0
                qual(QUAL_ID + 2, THERAPIST_ID + 2, today.plusDays(3)),  // level 3
                qual(QUAL_ID + 3, THERAPIST_ID + 3, today.plusDays(7)),  // level 7
                qual(QUAL_ID + 4, THERAPIST_ID + 4, today.plusDays(15)))); // level 15
        when(therapistMapper.selectBatchIds(anyCollection())).thenReturn(List.of(
                therapist(THERAPIST_ID, "甲", 1, 1),
                therapist(THERAPIST_ID + 1, "乙", 1, 1),
                therapist(THERAPIST_ID + 2, "丙", 1, 1),
                therapist(THERAPIST_ID + 3, "丁", 1, 1),
                therapist(THERAPIST_ID + 4, "戊", 1, 1)));

        QualificationExpiringResp resp = service.expiring(null, null, null);

        assertThat(resp.total()).isEqualTo(5);
        // 剩余天数升序：-2, 3, 7, 15, 20
        assertThat(resp.items()).extracting(QualificationExpiringItem::remainingDays)
                .containsExactly(-2, 3, 7, 15, 20);
        assertThat(resp.items()).extracting(QualificationExpiringItem::level)
                .containsExactly(0, 3, 7, 15, 30);
        assertThat(resp.items().get(0).qualificationId()).isEqualTo(String.valueOf(QUAL_ID + 1));
        assertThat(resp.items().get(0).therapistName()).isEqualTo("乙");
        assertThat(resp.items().get(0).certNo()).isEqualTo("HN-" + (QUAL_ID + 1));
        assertThat(resp.items().get(0).status()).isEqualTo(1);
    }

    @Test
    void expiringSkipsQualificationWithoutTherapist() {
        LocalDate today = LocalDate.now();
        when(qualificationMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(qual(QUAL_ID, THERAPIST_ID, today.plusDays(5))));
        when(therapistMapper.selectBatchIds(anyCollection())).thenReturn(List.of());

        QualificationExpiringResp resp = service.expiring(null, null, null);

        assertThat(resp.total()).isZero();
        assertThat(resp.items()).isEmpty();
    }

    @Test
    void expiringFiltersByCityId() {
        LocalDate today = LocalDate.now();
        when(qualificationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                qual(QUAL_ID, THERAPIST_ID, today.plusDays(5)),
                qual(QUAL_ID + 1, THERAPIST_ID + 1, today.plusDays(6))));
        when(therapistMapper.selectBatchIds(anyCollection())).thenReturn(List.of(
                therapist(THERAPIST_ID, "甲", 1, 1),
                therapist(THERAPIST_ID + 1, "乙", 2, 1)));

        QualificationExpiringResp matched = service.expiring(null, null, 1);
        assertThat(matched.total()).isEqualTo(1);
        assertThat(matched.items().get(0).therapistName()).isEqualTo("甲");

        QualificationExpiringResp none = service.expiring(null, null, 99);
        assertThat(none.total()).isZero();
    }

    @Test
    void expiringFiltersByTherapistName() {
        LocalDate today = LocalDate.now();
        when(qualificationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                qual(QUAL_ID, THERAPIST_ID, today.plusDays(5)),
                qual(QUAL_ID + 1, THERAPIST_ID + 1, today.plusDays(6)),
                qual(QUAL_ID + 2, THERAPIST_ID + 2, today.plusDays(7))));
        Therapist noName = therapist(THERAPIST_ID + 2, null, 1, 1);
        when(therapistMapper.selectBatchIds(anyCollection())).thenReturn(List.of(
                therapist(THERAPIST_ID, "王师傅", 1, 1),
                therapist(THERAPIST_ID + 1, "李师傅", 1, 1),
                noName));

        QualificationExpiringResp resp = service.expiring(null, "王", null);

        assertThat(resp.total()).isEqualTo(1);
        assertThat(resp.items().get(0).therapistName()).isEqualTo("王师傅");

        // 姓名为 null 的技师在按名过滤时被跳过
        QualificationExpiringResp nullNameFilter = service.expiring(null, "师", null);
        assertThat(nullNameFilter.total()).isEqualTo(2);
    }

    @Test
    void expiringPassesQualTypeIntoQuery() {
        LocalDate today = LocalDate.now();
        when(qualificationMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(therapistMapper.selectBatchIds(anyCollection())).thenReturn(List.of());

        service.expiring(2, null, null);

        ArgumentCaptor<LambdaQueryWrapper<TherapistQualification>> captor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(qualificationMapper).selectList(captor.capture());
        assertThat(captor.getValue().getTargetSql()).contains("qual_type");
    }

    @Test
    void levelOfCoversAllBranches() {
        assertThat(QualificationAlertServiceImpl.levelOf(-1)).isZero();
        assertThat(QualificationAlertServiceImpl.levelOf(0)).isZero();
        assertThat(QualificationAlertServiceImpl.levelOf(1)).isEqualTo(3);
        assertThat(QualificationAlertServiceImpl.levelOf(3)).isEqualTo(3);
        assertThat(QualificationAlertServiceImpl.levelOf(4)).isEqualTo(7);
        assertThat(QualificationAlertServiceImpl.levelOf(7)).isEqualTo(7);
        assertThat(QualificationAlertServiceImpl.levelOf(8)).isEqualTo(15);
        assertThat(QualificationAlertServiceImpl.levelOf(15)).isEqualTo(15);
        assertThat(QualificationAlertServiceImpl.levelOf(16)).isEqualTo(30);
        assertThat(QualificationAlertServiceImpl.levelOf(30)).isEqualTo(30);
    }

    // --- exempt ---

    @Test
    void exemptRejectsNullRequest() {
        assertThatThrownBy(() -> service.exempt(null))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("必填");
    }

    @Test
    void exemptRejectsMissingFields() {
        assertThatThrownBy(() -> service.exempt(new QualificationExemptReq(null, 1, 7)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("必填");
        assertThatThrownBy(() -> service.exempt(new QualificationExemptReq(THERAPIST_ID_STR, null, 7)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("必填");
    }

    @Test
    void exemptRejectsUnknownQualification() {
        when(qualificationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        assertThatThrownBy(() -> service.exempt(
                new QualificationExemptReq(THERAPIST_ID_STR, QUAL_TYPE, 7)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("未通过审核");
    }

    @Test
    void exemptTreatsNullCountAsMissing() {
        when(qualificationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThatThrownBy(() -> service.exempt(
                new QualificationExemptReq(THERAPIST_ID_STR, QUAL_TYPE, 7)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("未通过审核");
    }

    @Test
    void exemptRejectsRepeatWhileActive() {
        when(qualificationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        when(bucket.setIfAbsent(eq("1"), any(Duration.class))).thenReturn(false);

        assertThatThrownBy(() -> service.exempt(
                new QualificationExemptReq(THERAPIST_ID_STR, QUAL_TYPE, 7)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("不可重复豁免");
        verify(auditLogApi, never()).record(anyString(), anyString(), anyString(), any());
    }

    @Test
    void exemptUsesDefaultDaysAndRecordsAudit() {
        when(qualificationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        when(bucket.setIfAbsent(eq("1"), any(Duration.class))).thenReturn(true);

        QualificationExemptResp resp = service.exempt(
                new QualificationExemptReq(THERAPIST_ID_STR, QUAL_TYPE, null));

        assertThat(resp.therapistId()).isEqualTo(THERAPIST_ID_STR);
        assertThat(resp.qualType()).isEqualTo(QUAL_TYPE);
        assertThat(resp.exemptUntil()).isAfter(LocalDateTime.now().plusDays(6));
        verify(bucket).setIfAbsent(eq("1"), eq(Duration.ofDays(7)));
        verify(auditLogApi).record(eq("qualification.exempt"), eq("therapist_qualification"),
                eq(THERAPIST_ID_STR + ":" + QUAL_TYPE), any(Map.class));
    }

    @Test
    void exemptClampsDaysToMaxSeven() {
        when(qualificationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        when(bucket.setIfAbsent(eq("1"), any(Duration.class))).thenReturn(true);

        service.exempt(new QualificationExemptReq(THERAPIST_ID_STR, QUAL_TYPE, 30));

        verify(bucket).setIfAbsent(eq("1"), eq(Duration.ofDays(7)));
    }

    @Test
    void exemptUsesRequestedDaysWhenInRange() {
        when(qualificationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        when(bucket.setIfAbsent(eq("1"), any(Duration.class))).thenReturn(true);

        QualificationExemptResp resp = service.exempt(
                new QualificationExemptReq(THERAPIST_ID_STR, QUAL_TYPE, 3));

        verify(bucket).setIfAbsent(eq("1"), eq(Duration.ofDays(3)));
        assertThat(resp.exemptUntil()).isBefore(LocalDateTime.now().plusDays(4));
    }

    @Test
    void exemptRejectsNonPositiveDaysFallsBackToDefault() {
        when(qualificationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        when(bucket.setIfAbsent(eq("1"), any(Duration.class))).thenReturn(true);

        service.exempt(new QualificationExemptReq(THERAPIST_ID_STR, QUAL_TYPE, 0));

        verify(bucket).setIfAbsent(eq("1"), eq(Duration.ofDays(7)));
    }

    @Test
    void exemptThrowsNumberFormatExceptionForInvalidTherapistId() {
        assertThatThrownBy(() -> service.exempt(new QualificationExemptReq("abc", 1, 7)))
                .isInstanceOf(NumberFormatException.class);
    }
}
