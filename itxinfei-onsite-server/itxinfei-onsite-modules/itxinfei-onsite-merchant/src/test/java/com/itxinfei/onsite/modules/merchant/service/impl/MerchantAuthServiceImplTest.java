/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户认证服务单测（08 §4.1）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springframework.security.crypto.bcrypt.BCrypt;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.modules.merchant.dto.MerchantLoginReq;
import com.itxinfei.onsite.modules.merchant.dto.MerchantLoginResp;
import com.itxinfei.onsite.modules.merchant.dto.MerchantRegisterReq;
import com.itxinfei.onsite.modules.merchant.dto.MerchantRegisterResp;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.entity.MerchantQualification;
import com.itxinfei.onsite.modules.merchant.entity.MerchantStaff;
import com.itxinfei.onsite.modules.merchant.error.MerchantErrorCode;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantQualificationMapper;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantStaffMapper;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;

/**
 * 商户认证服务单测（08 §4.1）。
 *
 * <p>覆盖：register 企业商户 license 必填 / 三表写入（merchant + staff + qualification）、
 * login 手机号不存在 / 子账号禁用 / 密码错误 / 商户不存在 / 商户冻结 / 正常登录
 * （mockStatic StpMerchantUtil 多账号体系）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class MerchantAuthServiceImplTest {

    private static final Long MERCHANT_A = 10L;
    private static final Long STAFF_A = 100L;

    private MerchantMapper merchantMapper;
    private MerchantStaffMapper staffMapper;
    private MerchantQualificationMapper qualificationMapper;
    private MerchantAuthServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, MerchantStaff.class);
    }

    @BeforeEach
    void setUp() {
        merchantMapper = mock(MerchantMapper.class);
        staffMapper = mock(MerchantStaffMapper.class);
        qualificationMapper = mock(MerchantQualificationMapper.class);
        service = new MerchantAuthServiceImpl(merchantMapper, staffMapper, qualificationMapper);
    }

    // ========== register ==========

    @Test
    void registerRejectsEnterpriseWithoutLicense() {
        MerchantRegisterReq req = new MerchantRegisterReq(
                2, "心飞养生公司", "13900139000", "110101199001011234",
                null, 1, "北京", "朝阳区xx路", null, null, null);
        assertThatThrownBy(() -> service.register(req))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.PARAM_INVALID));
        verifyNoInteractions(merchantMapper, staffMapper, qualificationMapper);
    }

    @Test
    void registerRejectsEnterpriseWithBlankLicense() {
        MerchantRegisterReq req = new MerchantRegisterReq(
                2, "心飞养生公司", "13900139000", "110101199001011234",
                "  ", 1, "北京", null, null, null, null);
        assertThatThrownBy(() -> service.register(req))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.PARAM_INVALID));
    }

    @Test
    void registerCreatesIndividualMerchant() {
        doAnswer(inv -> {
            ((Merchant) inv.getArgument(0)).setId(MERCHANT_A);
            return 1;
        }).when(merchantMapper).insert(any(Merchant.class));

        MerchantRegisterReq req = new MerchantRegisterReq(
                1, "王师傅自营", "13900139000", "110101199001011234",
                null, 1, "北京", "朝阳区xx路", null, null, "个体简介");
        MerchantRegisterResp resp = service.register(req);

        assertThat(resp.merchantId()).isEqualTo("10");
        assertThat(resp.status()).isEqualTo(0);

        ArgumentCaptor<Merchant> merchantCaptor = ArgumentCaptor.forClass(Merchant.class);
        verify(merchantMapper).insert(merchantCaptor.capture());
        Merchant m = merchantCaptor.getValue();
        assertThat(m.getStatus()).isEqualTo(0);
        assertThat(m.getMerchantName()).isEqualTo("王师傅自营");
        assertThat(m.getMerchantType()).isEqualTo(1);

        ArgumentCaptor<MerchantStaff> staffCaptor = ArgumentCaptor.forClass(MerchantStaff.class);
        verify(staffMapper).insert(staffCaptor.capture());
        MerchantStaff s = staffCaptor.getValue();
        assertThat(s.getMerchantId()).isEqualTo(MERCHANT_A);
        assertThat(s.getName()).isEqualTo("店长");
        assertThat(s.getRole()).isEqualTo(1);
        // O-113：初始密码 admin123 经 BCrypt 哈希落库（非明文）
        assertThat(s.getPasswordHash()).isNotEqualTo("admin123");
        assertThat(BCrypt.checkpw("admin123", s.getPasswordHash())).isTrue();
        assertThat(s.getStatus()).isEqualTo(1);

        verify(qualificationMapper, never()).insert(any(MerchantQualification.class));
    }

    @Test
    void registerCreatesEnterpriseWithLicense() {
        doAnswer(inv -> {
            ((Merchant) inv.getArgument(0)).setId(MERCHANT_A);
            return 1;
        }).when(merchantMapper).insert(any(Merchant.class));

        MerchantRegisterReq req = new MerchantRegisterReq(
                2, "心飞养生公司", "13900139000", "110101199001011234",
                "https://oss/license.png", 1, "北京", "朝阳区xx路",
                new BigDecimal("116.4"), new BigDecimal("39.9"), null);
        service.register(req);

        ArgumentCaptor<MerchantQualification> qualCaptor =
                ArgumentCaptor.forClass(MerchantQualification.class);
        verify(qualificationMapper).insert(qualCaptor.capture());
        MerchantQualification q = qualCaptor.getValue();
        assertThat(q.getMerchantId()).isEqualTo(MERCHANT_A);
        assertThat(q.getQualType()).isEqualTo(1);
        assertThat(q.getCertImage()).isEqualTo("https://oss/license.png");
        assertThat(q.getAuditStatus()).isEqualTo(0);
    }

    // ========== login ==========

    private MerchantStaff sampleStaff() {
        MerchantStaff staff = new MerchantStaff();
        staff.setId(STAFF_A);
        staff.setMerchantId(MERCHANT_A);
        staff.setName("店长");
        staff.setMobile("13900139000");
        staff.setRole(1);
        staff.setPasswordHash(BCrypt.hashpw("admin123", BCrypt.gensalt(10)));
        staff.setStatus(1);
        return staff;
    }

    private Merchant sampleMerchant() {
        Merchant m = new Merchant();
        m.setId(MERCHANT_A);
        m.setMerchantName("心飞养生馆");
        m.setStatus(1);
        return m;
    }

    @Test
    void loginRejectsUnknownMobile() {
        when(staffMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        assertThatThrownBy(() -> service.login(new MerchantLoginReq("13900139000", "admin123")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.PARAM_INVALID));
    }

    @Test
    void loginRejectsDisabledStaff() {
        MerchantStaff staff = sampleStaff();
        staff.setStatus(0);
        when(staffMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(staff);
        assertThatThrownBy(() -> service.login(new MerchantLoginReq("13900139000", "admin123")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(MerchantErrorCode.STAFF_PERMISSION_DENIED));
    }

    @Test
    void loginRejectsWrongPassword() {
        when(staffMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleStaff());
        assertThatThrownBy(() -> service.login(new MerchantLoginReq("13900139000", "wrong")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.PARAM_INVALID));
    }

    @Test
    void loginRejectsMissingMerchant() {
        when(staffMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleStaff());
        when(merchantMapper.selectById(MERCHANT_A)).thenReturn(null);
        assertThatThrownBy(() -> service.login(new MerchantLoginReq("13900139000", "admin123")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(MerchantErrorCode.NOT_REGISTERED));
    }

    @Test
    void loginRejectsFrozenMerchant() {
        when(staffMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleStaff());
        Merchant m = sampleMerchant();
        m.setStatus(2);
        when(merchantMapper.selectById(MERCHANT_A)).thenReturn(m);
        assertThatThrownBy(() -> service.login(new MerchantLoginReq("13900139000", "admin123")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(MerchantErrorCode.FROZEN));
    }

    @Test
    void loginSucceeds() {
        when(staffMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleStaff());
        when(merchantMapper.selectById(MERCHANT_A)).thenReturn(sampleMerchant());

        try (MockedStatic<StpMerchantUtil> stp = mockStatic(StpMerchantUtil.class)) {
            stp.when(StpMerchantUtil::getTokenValue).thenReturn("tok-abc");
            stp.when(StpMerchantUtil::getTokenTimeout).thenReturn(3600L);

            MerchantLoginResp resp = service.login(
                    new MerchantLoginReq("13900139000", "admin123"));

            stp.verify(() -> StpMerchantUtil.login(STAFF_A));
            stp.verify(() -> StpMerchantUtil.setMerchantId(MERCHANT_A));
            assertThat(resp.token()).isEqualTo("tok-abc");
            assertThat(resp.tokenTimeout()).isEqualTo(3600L);
            assertThat(resp.staffId()).isEqualTo("100");
            assertThat(resp.merchantId()).isEqualTo("10");
            assertThat(resp.name()).isEqualTo("店长");
            assertThat(resp.role()).isEqualTo(1);
        }
        verify(staffMapper).update(isNull(), any(LambdaUpdateWrapper.class));
    }

    @Test
    void loginUpgradesLegacyPlaintextPasswordOnce() {
        // O-113：历史明文行（hash 非 $2 开头）在比对通过后透明升级为 BCrypt
        MerchantStaff staff = sampleStaff();
        staff.setPasswordHash("admin123");
        when(staffMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(staff);
        when(merchantMapper.selectById(MERCHANT_A)).thenReturn(sampleMerchant());

        try (MockedStatic<StpMerchantUtil> stp = mockStatic(StpMerchantUtil.class)) {
            stp.when(StpMerchantUtil::getTokenValue).thenReturn("tok-abc");
            stp.when(StpMerchantUtil::getTokenTimeout).thenReturn(3600L);

            service.login(new MerchantLoginReq("13900139000", "admin123"));
        }

        ArgumentCaptor<LambdaUpdateWrapper> wrapperCaptor =
                ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
        verify(staffMapper, org.mockito.Mockito.atLeastOnce())
                .update(isNull(), wrapperCaptor.capture());
        // set 值以参数占位符落 SQL，真实哈希在 paramNameValuePairs
        assertThat(wrapperCaptor.getAllValues())
                .anySatisfy(w -> assertThat(w.getParamNameValuePairs().values())
                        .anyMatch(v -> String.valueOf(v).startsWith("$2a$")));
    }

    @Test
    void loginRejectsWrongPasswordWithoutUpgrade() {
        // BCrypt 行密码错误：不得触发任何升级写入
        when(staffMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(sampleStaff());
        assertThatThrownBy(() -> service.login(new MerchantLoginReq("13900139000", "wrong")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.PARAM_INVALID));
        verify(staffMapper, never()).update(isNull(), any(LambdaUpdateWrapper.class));
    }
}