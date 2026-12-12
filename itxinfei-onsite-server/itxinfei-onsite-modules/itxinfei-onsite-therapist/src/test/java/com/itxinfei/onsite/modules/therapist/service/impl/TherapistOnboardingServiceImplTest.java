/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师入驻单测（08 §3.2）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
import com.itxinfei.onsite.modules.therapist.dto.OnboardingStatusResp;
import com.itxinfei.onsite.modules.therapist.dto.OnboardingSubmitReq;
import com.itxinfei.onsite.modules.therapist.dto.OnboardingSubmitResp;
import com.itxinfei.onsite.modules.therapist.dto.QualificationUploadReq;
import com.itxinfei.onsite.modules.therapist.dto.QualificationUploadResp;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.entity.TherapistQualification;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistQualificationMapper;

/**
 * 技师入驻单测（08 §3.2）。
 *
 * <p>覆盖：资质上传（首建草稿/已有 ID 校验/qualType 范围/有效期校验）、
 * 入驻提交（状态机校验/资质归属校验）、入驻进度查询。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class TherapistOnboardingServiceImplTest {

    private static final Long THERAPIST_A = 300L;
    private static final Long DRAFT_ID = 999L;
    private static final Long QUAL_ID = 5001L;

    private TherapistMapper therapistMapper;
    private TherapistQualificationMapper qualificationMapper;
    private TherapistOnboardingServiceImpl service;

    @BeforeEach
    void setUp() {
        therapistMapper = mock(TherapistMapper.class);
        qualificationMapper = mock(TherapistQualificationMapper.class);
        service = new TherapistOnboardingServiceImpl(therapistMapper, qualificationMapper);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Therapist.class);
        TableInfoHelper.initTableInfo(assistant, TherapistQualification.class);
    }

    private Therapist draftTherapist() {
        Therapist t = new Therapist();
        t.setId(THERAPIST_A);
        t.setName("待完善");
        t.setMobile("");
        t.setStatus(0);
        t.setOnlineStatus(0);
        t.setLevel(1);
        return t;
    }

    private QualificationUploadReq uploadReq() {
        return new QualificationUploadReq("HN123456",
                "https://cdn/cert.jpg", "2026-01-01", "2030-12-31");
    }

    private TherapistQualification qual(Long id, Long therapistId, int qualType) {
        TherapistQualification q = new TherapistQualification();
        q.setId(id);
        q.setTherapistId(therapistId);
        q.setQualType(qualType);
        q.setCertNo("HN123456");
        q.setCertImage("https://cdn/cert.jpg");
        q.setValidFrom(LocalDate.of(2026, 1, 1));
        q.setValidUntil(LocalDate.of(2030, 12, 31));
        q.setAuditStatus(0);
        return q;
    }

    // --- uploadQualification ---

    @Test
    void uploadCreatesDraftWhenTherapistIdAbsent() {
        // 模拟 MyBatis-Plus ASSIGN_ID 回填
        doAnswer(inv -> {
            Therapist t = inv.getArgument(0);
            t.setId(DRAFT_ID);
            return 1;
        }).when(therapistMapper).insert(any(Therapist.class));
        doAnswer(inv -> {
            TherapistQualification q = inv.getArgument(0);
            q.setId(QUAL_ID);
            return 1;
        }).when(qualificationMapper).insert(any(TherapistQualification.class));

        QualificationUploadResp resp = service.uploadQualification(null, 1, uploadReq());

        assertThat(resp.therapistId()).isEqualTo(DRAFT_ID);
        assertThat(resp.auditStatus()).isEqualTo(0);
        // 草稿技师：name=待完善、status=0
        ArgumentCaptor<Therapist> tCaptor = ArgumentCaptor.forClass(Therapist.class);
        verify(therapistMapper).insert(tCaptor.capture());
        assertThat(tCaptor.getValue().getName()).isEqualTo("待完善");
        assertThat(tCaptor.getValue().getStatus()).isEqualTo(0);
        // 资质归属草稿
        ArgumentCaptor<TherapistQualification> qCaptor =
                ArgumentCaptor.forClass(TherapistQualification.class);
        verify(qualificationMapper).insert(qCaptor.capture());
        assertThat(qCaptor.getValue().getTherapistId()).isEqualTo(DRAFT_ID);
        assertThat(qCaptor.getValue().getQualType()).isEqualTo(1);
        assertThat(qCaptor.getValue().getAuditStatus()).isEqualTo(0);
    }

    @Test
    void uploadAttachesToExistingTherapist() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(draftTherapist());
        doAnswer(inv -> {
            ((TherapistQualification) inv.getArgument(0)).setId(QUAL_ID);
            return 1;
        }).when(qualificationMapper).insert(any(TherapistQualification.class));

        QualificationUploadResp resp = service.uploadQualification(THERAPIST_A, 2, uploadReq());

        assertThat(resp.therapistId()).isEqualTo(THERAPIST_A);
        verify(therapistMapper, never()).insert(any(Therapist.class));
        verify(qualificationMapper).insert(any(TherapistQualification.class));
    }

    @Test
    void uploadRejectsInvalidQualType() {
        assertThatThrownBy(() -> service.uploadQualification(THERAPIST_A, 0, uploadReq()))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("资质类型");
        assertThatThrownBy(() -> service.uploadQualification(THERAPIST_A, 5, uploadReq()))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("资质类型");
    }

    @Test
    void uploadRejectsInvalidValidityRange() {
        QualificationUploadReq req = new QualificationUploadReq("HN123456",
                "https://cdn/cert.jpg", "2030-12-31", "2026-01-01");

        assertThatThrownBy(() -> service.uploadQualification(THERAPIST_A, 1, req))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("有效期");
    }

    @Test
    void uploadRejectsMissingTherapist() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(null);

        assertThatThrownBy(() -> service.uploadQualification(THERAPIST_A, 1, uploadReq()))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.NOT_FOUND));
    }

    // --- submit ---

    @Test
    void submitUpdatesDraftAndKeepsPendingStatus() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(draftTherapist());

        OnboardingSubmitResp resp = service.submit(THERAPIST_A, new OnboardingSubmitReq(
                "王师傅", 1, "13800000001", "110101199001011234",
                1, null, 5, "资深推拿", "推拿,足疗", null));

        assertThat(resp.therapistId()).isEqualTo("300");
        assertThat(resp.status()).isEqualTo(0);
        ArgumentCaptor<Therapist> captor = ArgumentCaptor.forClass(Therapist.class);
        verify(therapistMapper).updateById(captor.capture());
        Therapist updated = captor.getValue();
        assertThat(updated.getName()).isEqualTo("王师傅");
        assertThat(updated.getStatus()).isEqualTo(0);
    }

    @Test
    void submitRejectsNullTherapistId() {
        assertThatThrownBy(() -> service.submit(null, new OnboardingSubmitReq(
                "王师傅", 1, "13800000001", "110101199001011234",
                1, null, 5, null, null, null)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("草稿");
    }

    @Test
    void submitRejectsAlreadyOnDutyTherapist() {
        Therapist t = draftTherapist();
        t.setStatus(1);
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(t);

        assertThatThrownBy(() -> service.submit(THERAPIST_A, new OnboardingSubmitReq(
                "王师傅", 1, "13800000001", "110101199001011234",
                1, null, 5, null, null, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.ALREADY_BOUND));
    }

    @Test
    void submitAllowsResubmitAfterRejection() {
        Therapist t = draftTherapist();
        t.setStatus(3); // 驳回下线，允许重提
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(t);

        OnboardingSubmitResp resp = service.submit(THERAPIST_A, new OnboardingSubmitReq(
                "王师傅", 1, "13800000001", "110101199001011234",
                1, null, 5, null, null, null));

        assertThat(resp.status()).isEqualTo(0);
        verify(therapistMapper).updateById(any(Therapist.class));
    }

    @Test
    void submitRejectsQualificationOwnedByAnother() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(draftTherapist());
        // 资质归属他人
        when(qualificationMapper.selectBatchIds(anyCollection()))
                .thenReturn(List.of(qual(QUAL_ID, 999L, 1)));

        assertThatThrownBy(() -> service.submit(THERAPIST_A, new OnboardingSubmitReq(
                "王师傅", 1, "13800000001", "110101199001011234",
                1, null, 5, null, null, List.of(String.valueOf(QUAL_ID)))))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("归属不一致");
    }

    @Test
    void submitRejectsInvalidQualificationId() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(draftTherapist());
        // 查不到对应资质记录
        when(qualificationMapper.selectBatchIds(anyCollection()))
                .thenReturn(List.of());

        assertThatThrownBy(() -> service.submit(THERAPIST_A, new OnboardingSubmitReq(
                "王师傅", 1, "13800000001", "110101199001011234",
                1, null, 5, null, null, List.of("8888"))))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("无效");
    }

    // --- getStatus ---

    @Test
    void getStatusReturnsTherapistAndQualifications() {
        Therapist t = draftTherapist();
        t.setName("王师傅");
        t.setMobile("13800000001");
        t.setCityId(1);
        t.setCreatedAt(LocalDateTime.of(2026, 11, 1, 10, 0, 0));
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(t);
        when(qualificationMapper.selectList(any())).thenReturn(List.of(
                qual(QUAL_ID, THERAPIST_A, 1),
                qual(QUAL_ID + 1, THERAPIST_A, 2)));

        OnboardingStatusResp resp = service.getStatus(THERAPIST_A);

        assertThat(resp.therapistId()).isEqualTo("300");
        assertThat(resp.name()).isEqualTo("王师傅");
        assertThat(resp.status()).isEqualTo(0);
        assertThat(resp.createdAt()).isEqualTo("2026-11-01 10:00:00");
        assertThat(resp.qualifications()).hasSize(2);
        assertThat(resp.qualifications().get(0).qualType()).isEqualTo(1);
        assertThat(resp.qualifications().get(0).validUntil()).isEqualTo("2030-12-31");
    }

    @Test
    void getStatusRejectsMissingTherapist() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(null);

        assertThatThrownBy(() -> service.getStatus(THERAPIST_A))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.NOT_FOUND));
    }
}