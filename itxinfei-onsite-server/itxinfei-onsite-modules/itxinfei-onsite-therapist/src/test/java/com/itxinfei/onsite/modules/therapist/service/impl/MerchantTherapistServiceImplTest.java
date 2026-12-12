/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端技师管理单测（08 §4.2）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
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
import com.itxinfei.onsite.modules.therapist.dto.MerchantTherapistResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistAuditReq;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;

/**
 * 商户端技师管理单测（08 §4.2）。
 *
 * <p>覆盖：商户隔离列表查询、审核状态机
 * （待审核 0 → 通过 1 / 驳回 3）、不存在 30005、跨商户 30006、
 * 非待审核状态拦截、驳回备注必填。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class MerchantTherapistServiceImplTest {

    private static final Long MERCHANT_A = 200L;
    private static final Long MERCHANT_B = 201L;
    private static final Long THERAPIST_A = 300L;

    private TherapistMapper therapistMapper;
    private MerchantTherapistServiceImpl service;

    @BeforeEach
    void setUp() {
        therapistMapper = mock(TherapistMapper.class);
        service = new MerchantTherapistServiceImpl(therapistMapper);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Therapist.class);
    }

    private Therapist pendingTherapist(Long merchantId) {
        Therapist t = new Therapist();
        t.setId(THERAPIST_A);
        t.setMerchantId(merchantId);
        t.setName("王师傅");
        t.setMobile("138****0001");
        t.setStatus(0);
        t.setOnlineStatus(0);
        t.setLevel(1);
        t.setGradeScore(new BigDecimal("4.50"));
        t.setTotalOrders(0);
        t.setCreatedAt(LocalDateTime.of(2026, 11, 1, 10, 0, 0));
        return t;
    }

    // --- listByMerchant ---

    @Test
    void listByMerchantReturnsMappedList() {
        when(therapistMapper.selectList(any()))
                .thenReturn(List.of(pendingTherapist(MERCHANT_A)));

        List<MerchantTherapistResp> resp = service.listByMerchant(MERCHANT_A);

        assertThat(resp).hasSize(1);
        MerchantTherapistResp r = resp.get(0);
        assertThat(r.id()).isEqualTo(THERAPIST_A);
        assertThat(r.name()).isEqualTo("王师傅");
        assertThat(r.status()).isEqualTo(0);
        assertThat(r.rating()).isEqualTo("4.50");
        assertThat(r.totalOrders()).isEqualTo(0L);
        assertThat(r.createdAt()).isEqualTo("2026-11-01 10:00:00");
    }

    // --- audit ---

    @Test
    void auditApproveSetsStatusOnDuty() {
        when(therapistMapper.selectById(THERAPIST_A))
                .thenReturn(pendingTherapist(MERCHANT_A));
        when(therapistMapper.update(any(), any())).thenReturn(1);

        service.audit(MERCHANT_A, THERAPIST_A, new TherapistAuditReq(true, null));

        ArgumentCaptor<Therapist> captor = ArgumentCaptor.forClass(Therapist.class);
        verify(therapistMapper).update(captor.capture(), any());
        assertThat(captor.getValue().getStatus()).isEqualTo(1);
    }

    @Test
    void auditRejectSetsStatusOffline() {
        when(therapistMapper.selectById(THERAPIST_A))
                .thenReturn(pendingTherapist(MERCHANT_A));
        when(therapistMapper.update(any(), any())).thenReturn(1);

        service.audit(MERCHANT_A, THERAPIST_A,
                new TherapistAuditReq(false, "资料不全"));

        ArgumentCaptor<Therapist> captor = ArgumentCaptor.forClass(Therapist.class);
        verify(therapistMapper).update(captor.capture(), any());
        assertThat(captor.getValue().getStatus()).isEqualTo(3);
    }

    /** 并发：status 已被他人变更 → CAS 影响 0 行，抛状态冲突。 */
    @Test
    void auditThrowsWhenConcurrentlyModified() {
        when(therapistMapper.selectById(THERAPIST_A))
                .thenReturn(pendingTherapist(MERCHANT_A));
        when(therapistMapper.update(any(), any())).thenReturn(0); // CAS 冲突

        assertThatThrownBy(() -> service.audit(MERCHANT_A, THERAPIST_A,
                new TherapistAuditReq(true, null)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("已变更");
    }

    @Test
    void auditRejectRequiresRemark() {
        when(therapistMapper.selectById(THERAPIST_A))
                .thenReturn(pendingTherapist(MERCHANT_A));

        assertThatThrownBy(() -> service.audit(MERCHANT_A, THERAPIST_A,
                new TherapistAuditReq(false, null)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("备注必填");
    }

    @Test
    void auditRejectsBlankRemark() {
        when(therapistMapper.selectById(THERAPIST_A))
                .thenReturn(pendingTherapist(MERCHANT_A));

        assertThatThrownBy(() -> service.audit(MERCHANT_A, THERAPIST_A,
                new TherapistAuditReq(false, "  ")))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("备注必填");
    }

    @Test
    void auditRejectsMissingTherapist() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(null);

        assertThatThrownBy(() -> service.audit(MERCHANT_A, THERAPIST_A,
                new TherapistAuditReq(true, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.NOT_FOUND));
    }

    @Test
    void auditRejectsCrossMerchantAccess() {
        when(therapistMapper.selectById(THERAPIST_A))
                .thenReturn(pendingTherapist(MERCHANT_B));

        assertThatThrownBy(() -> service.audit(MERCHANT_A, THERAPIST_A,
                new TherapistAuditReq(true, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.MERCHANT_PERMISSION_DENIED));
    }

    @Test
    void auditRejectsNonPendingStatus() {
        Therapist t = pendingTherapist(MERCHANT_A);
        t.setStatus(1); // 已上岗
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(t);

        assertThatThrownBy(() -> service.audit(MERCHANT_A, THERAPIST_A,
                new TherapistAuditReq(true, null)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("待审核");
    }
}