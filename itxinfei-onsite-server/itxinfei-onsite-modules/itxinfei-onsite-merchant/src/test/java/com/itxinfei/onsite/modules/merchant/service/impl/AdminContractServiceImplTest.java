/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户合同服务单测（08 §5.30 B11：详情/草稿/电子签/PDF/版本历史）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.admin.api.AuditLogApi;
import com.itxinfei.onsite.modules.merchant.dto.ContractDetailResp;
import com.itxinfei.onsite.modules.merchant.dto.ContractDraftReq;
import com.itxinfei.onsite.modules.merchant.dto.ContractPdfResp;
import com.itxinfei.onsite.modules.merchant.dto.ContractVersionItem;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.entity.MerchantContract;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantContractMapper;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;
import com.itxinfei.onsite.modules.merchant.support.ContractPiiCipher;

import cn.dev33.satoken.stp.StpUtil;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RedissonClient;

/**
 * 运营端商户合同服务单测（08 §5.30 B11）。
 *
 * <p>覆盖：detail 存在/不存在；draft 默认条款、自定义条款与版本递增、幂等已有草稿、
 * 商户缺失、空手机号跳过 PII、零期限回退默认；sign Mock 落库/无草稿；
 * pdf 全部拒绝分支与正常下载；versions 映射与商户缺失。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class AdminContractServiceImplTest {

    private static final Long MERCHANT_ID = 100L;
    private static final String TODAY = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);

    @Mock
    private MerchantContractMapper contractMapper;
    @Mock
    private MerchantMapper merchantMapper;
    @Mock
    private ContractPiiCipher piiCipher;
    @Mock
    private AuditLogApi auditLogApi;
    @Mock
    private RedissonClient redissonClient;

    @InjectMocks
    private AdminContractServiceImpl service;

    private Merchant merchant() {
        Merchant m = new Merchant();
        m.setId(MERCHANT_ID);
        m.setMerchantName("心飞养生馆");
        m.setMerchantType(1);
        m.setMobile("13900139000");
        m.setStatus(1);
        return m;
    }

    private MerchantContract contract(int status, int version) {
        MerchantContract c = new MerchantContract();
        c.setId(version + 1L);
        c.setMerchantId(MERCHANT_ID);
        c.setContractNo("XF-CT-20260101-" + String.format("%03d", version));
        c.setContractVersion(version);
        c.setPartyAName("心飞平台");
        c.setPartyBName("心飞养生馆");
        c.setPlatformRateSnapshot(new BigDecimal("0.50"));
        c.setTravelFeeBearer(0);
        c.setCouponSubsidyBearer(0);
        c.setPlatformSubsidyBearer(0);
        c.setRadiusKm(new BigDecimal("5.0"));
        c.setContractStartAt(LocalDateTime.now().minusDays(1));
        c.setContractEndAt(LocalDateTime.now().plusDays(364));
        c.setSignatureUrl(null);
        c.setSignatureTime(null);
        c.setSignedBy(null);
        c.setStatus(status);
        c.setTerminationReason(null);
        c.setCreatedAt(LocalDateTime.now().minusDays(2));
        return c;
    }

    // ===== detail =====

    @Test
    void detailReturnsLatestContractWithoutPii() {
        MerchantContract c = contract(1, 2);
        c.setPartyBPhone(new byte[]{9});
        c.setPartyBPhoneHash("hash");
        when(contractMapper.selectOne(any())).thenReturn(c);

        ContractDetailResp resp = service.detail(MERCHANT_ID);

        assertThat(resp.contractId()).isEqualTo("3");
        assertThat(resp.contractNo()).isEqualTo("XF-CT-20260101-002");
        assertThat(resp.contractVersion()).isEqualTo(2);
        assertThat(resp.partyAName()).isEqualTo("心飞平台");
        assertThat(resp.partyBName()).isEqualTo("心飞养生馆");
        assertThat(resp.platformRateSnapshot()).isEqualByComparingTo("0.50");
        assertThat(resp.status()).isEqualTo(1);
        assertThat(resp.createdAt()).isNotNull();
    }

    @Test
    void detailThrowsWhenContractMissing() {
        when(contractMapper.selectOne(any())).thenReturn(null);

        assertThatThrownBy(() -> service.detail(MERCHANT_ID))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("商户合同不存在");
    }

    // ===== draft =====

    @Test
    void draftCreatesDefaultTermsWhenReqNull() {
        Merchant m = merchant();
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(m);
        when(contractMapper.selectOne(any())).thenReturn(null);
        RAtomicLong seq = mock(RAtomicLong.class);
        when(seq.incrementAndGet()).thenReturn(1L);
        when(redissonClient.getAtomicLong(anyString())).thenReturn(seq);
        when(piiCipher.encrypt("13900139000")).thenReturn(new byte[]{1, 2, 3});
        when(piiCipher.sha256Hex("13900139000")).thenReturn("deadbeef");
        doAnswer(inv -> {
            ((MerchantContract) inv.getArgument(0)).setId(7L);
            return 1;
        }).when(contractMapper).insert(any(MerchantContract.class));

        ContractDetailResp resp = service.draft(MERCHANT_ID, null);

        ArgumentCaptor<MerchantContract> captor = ArgumentCaptor.forClass(MerchantContract.class);
        verify(contractMapper).insert(captor.capture());
        MerchantContract saved = captor.getValue();

        assertThat(saved.getContractNo()).isEqualTo("XF-CT-" + TODAY + "-001");
        assertThat(saved.getContractVersion()).isEqualTo(1);
        assertThat(saved.getPartyAName()).isEqualTo("心飞平台");
        assertThat(saved.getPartyBName()).isEqualTo("心飞养生馆");
        assertThat(saved.getPartyBPhone()).containsExactly(1, 2, 3);
        assertThat(saved.getPartyBPhoneHash()).isEqualTo("deadbeef");
        assertThat(saved.getPlatformRateSnapshot()).isEqualByComparingTo("0.50");
        assertThat(saved.getTravelFeeBearer()).isZero();
        assertThat(saved.getCouponSubsidyBearer()).isZero();
        assertThat(saved.getPlatformSubsidyBearer()).isZero();
        assertThat(saved.getRadiusKm()).isEqualByComparingTo("5.0");
        assertThat(saved.getStatus()).isZero();
        assertThat(saved.getContractEndAt()).isEqualTo(saved.getContractStartAt().plusDays(365));

        assertThat(resp.contractId()).isEqualTo("7");
        assertThat(resp.contractNo()).isEqualTo("XF-CT-" + TODAY + "-001");
        verify(auditLogApi).record(eq("contract.draft"), eq("merchant_contract"),
                eq(saved.getContractNo()), any());
    }

    @Test
    void draftIdempotentReturnsExistingDraft() {
        MerchantContract existing = contract(0, 4);
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant());
        when(contractMapper.selectOne(any())).thenReturn(existing);

        ContractDraftReq req = new ContractDraftReq(new BigDecimal("0.20"), 1, 1, 1,
                new BigDecimal("9.9"), 10);
        ContractDetailResp resp = service.draft(MERCHANT_ID, req);

        assertThat(resp.contractId()).isEqualTo("5");
        assertThat(resp.contractVersion()).isEqualTo(4);
        verify(contractMapper, never()).insert(any(MerchantContract.class));
        verifyNoInteractions(auditLogApi, redissonClient, piiCipher);
    }

    @Test
    void draftAppliesProvidedTermsAndIncrementsVersion() {
        Merchant m = merchant();
        m.setMobile(null);
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(m);
        when(contractMapper.selectOne(any())).thenReturn(null, contract(1, 2));
        RAtomicLong seq = mock(RAtomicLong.class);
        when(seq.incrementAndGet()).thenReturn(2L);
        when(redissonClient.getAtomicLong(anyString())).thenReturn(seq);

        ContractDraftReq req = new ContractDraftReq(new BigDecimal("0.30"), 1, 2, 1,
                new BigDecimal("8.5"), 30);
        service.draft(MERCHANT_ID, req);

        ArgumentCaptor<MerchantContract> captor = ArgumentCaptor.forClass(MerchantContract.class);
        verify(contractMapper).insert(captor.capture());
        MerchantContract saved = captor.getValue();

        assertThat(saved.getContractVersion()).isEqualTo(3);
        assertThat(saved.getContractNo()).isEqualTo("XF-CT-" + TODAY + "-002");
        assertThat(saved.getPlatformRateSnapshot()).isEqualByComparingTo("0.30");
        assertThat(saved.getTravelFeeBearer()).isEqualTo(1);
        assertThat(saved.getCouponSubsidyBearer()).isEqualTo(2);
        assertThat(saved.getPlatformSubsidyBearer()).isEqualTo(1);
        assertThat(saved.getRadiusKm()).isEqualByComparingTo("8.5");
        assertThat(saved.getPartyBPhone()).isNull();
        assertThat(saved.getPartyBPhoneHash()).isNull();
        assertThat(saved.getContractEndAt()).isEqualTo(saved.getContractStartAt().plusDays(30));
        verifyNoInteractions(piiCipher);
    }

    @Test
    void draftSkipsPiiForBlankMobileAndFallsBackOnZeroDays() {
        Merchant m = merchant();
        m.setMobile("   ");
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(m);
        MerchantContract latestNoVersion = contract(1, 0);
        latestNoVersion.setContractVersion(null);
        when(contractMapper.selectOne(any())).thenReturn(null, latestNoVersion);
        RAtomicLong seq = mock(RAtomicLong.class);
        when(seq.incrementAndGet()).thenReturn(3L);
        when(redissonClient.getAtomicLong(anyString())).thenReturn(seq);

        ContractDraftReq req = new ContractDraftReq(new BigDecimal("0.40"), 2, 0, 0,
                new BigDecimal("6.0"), 0);
        service.draft(MERCHANT_ID, req);

        ArgumentCaptor<MerchantContract> captor = ArgumentCaptor.forClass(MerchantContract.class);
        verify(contractMapper).insert(captor.capture());
        MerchantContract saved = captor.getValue();

        assertThat(saved.getContractVersion()).isEqualTo(1);
        assertThat(saved.getPartyBPhone()).isNull();
        assertThat(saved.getPartyBPhoneHash()).isNull();
        assertThat(saved.getContractEndAt()).isEqualTo(saved.getContractStartAt().plusDays(365));
        verifyNoInteractions(piiCipher);
    }

    @Test
    void draftThrowsWhenMerchantMissing() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.draft(MERCHANT_ID, null))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("商户不存在");
        verify(contractMapper, never()).insert(any(MerchantContract.class));
    }

    // ===== sign =====

    @Test
    void signActivatesDraftWithMockSignatureUrl() {
        MerchantContract draft = contract(0, 1);
        draft.setSignatureUrl(null);
        when(contractMapper.selectOne(any())).thenReturn(draft);

        try (MockedStatic<StpUtil> stp = mockStatic(StpUtil.class)) {
            stp.when(StpUtil::getLoginIdAsString).thenReturn("admin-7");

            ContractDetailResp resp = service.sign(MERCHANT_ID);

            ArgumentCaptor<MerchantContract> captor = ArgumentCaptor.forClass(MerchantContract.class);
            verify(contractMapper).updateById(captor.capture());
            MerchantContract saved = captor.getValue();

            assertThat(saved.getStatus()).isEqualTo(1);
            assertThat(saved.getSignatureUrl())
                    .isEqualTo("mock-mss://contract/" + draft.getContractNo() + ".pdf");
            assertThat(saved.getSignatureTime()).isNotNull();
            assertThat(saved.getSignedBy()).isEqualTo("admin-7");

            assertThat(resp.status()).isEqualTo(1);
            assertThat(resp.signatureUrl()).isEqualTo(saved.getSignatureUrl());
            assertThat(resp.signedBy()).isEqualTo("admin-7");
            verify(auditLogApi).record(eq("contract.sign"), eq("merchant_contract"),
                    eq(draft.getContractNo()), any());
        }
    }

    @Test
    void signThrowsWhenNoDraft() {
        when(contractMapper.selectOne(any())).thenReturn(null);

        assertThatThrownBy(() -> service.sign(MERCHANT_ID))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("不存在草稿合同");
        verify(contractMapper, never()).updateById(any(MerchantContract.class));
    }

    // ===== pdf =====

    @Test
    void pdfThrowsWhenContractMissing() {
        when(contractMapper.selectOne(any())).thenReturn(null);

        assertThatThrownBy(() -> service.pdf(MERCHANT_ID))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("合同未签署或已解约");
    }

    @Test
    void pdfThrowsWhenStatusNull() {
        MerchantContract c = contract(1, 1);
        c.setStatus(null);
        when(contractMapper.selectOne(any())).thenReturn(c);

        assertThatThrownBy(() -> service.pdf(MERCHANT_ID))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("合同未签署或已解约");
    }

    @Test
    void pdfThrowsWhenStillDraft() {
        MerchantContract c = contract(0, 1);
        c.setSignatureUrl("mock-mss://contract/x.pdf");
        when(contractMapper.selectOne(any())).thenReturn(c);

        assertThatThrownBy(() -> service.pdf(MERCHANT_ID))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("合同未签署或已解约");
    }

    @Test
    void pdfThrowsWhenTerminated() {
        MerchantContract c = contract(4, 1);
        c.setSignatureUrl("mock-mss://contract/x.pdf");
        when(contractMapper.selectOne(any())).thenReturn(c);

        assertThatThrownBy(() -> service.pdf(MERCHANT_ID))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("合同未签署或已解约");
    }

    @Test
    void pdfThrowsWhenSignatureUrlMissing() {
        MerchantContract c = contract(1, 1);
        when(contractMapper.selectOne(any())).thenReturn(c);

        assertThatThrownBy(() -> service.pdf(MERCHANT_ID))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("合同未签署或已解约");
    }

    @Test
    void pdfReturnsSignedUrlWithExpiry() {
        MerchantContract c = contract(1, 1);
        c.setSignatureUrl("mock-mss://contract/XF-CT-20260101-001.pdf");
        when(contractMapper.selectOne(any())).thenReturn(c);

        ContractPdfResp resp = service.pdf(MERCHANT_ID);

        assertThat(resp.pdfUrl()).isEqualTo("mock-mss://contract/XF-CT-20260101-001.pdf");
        assertThat(resp.expiresIn()).isEqualTo(1800);
    }

    // ===== versions =====

    @Test
    void versionsReturnsMappedSnapshots() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant());
        MerchantContract v1 = contract(1, 1);
        MerchantContract v2 = contract(1, 2);
        when(contractMapper.selectList(any())).thenReturn(List.of(v2, v1));

        List<ContractVersionItem> items = service.versions(MERCHANT_ID);

        assertThat(items).hasSize(2);
        assertThat(items.get(0).contractNo()).isEqualTo(v2.getContractNo());
        assertThat(items.get(0).contractVersion()).isEqualTo(2);
        assertThat(items.get(0).status()).isEqualTo(1);
        assertThat(items.get(0).contractStartAt()).isNotNull();
        assertThat(items.get(1).contractVersion()).isEqualTo(1);
    }

    @Test
    void versionsThrowsWhenMerchantMissing() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.versions(MERCHANT_ID))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("商户不存在");
    }
}
