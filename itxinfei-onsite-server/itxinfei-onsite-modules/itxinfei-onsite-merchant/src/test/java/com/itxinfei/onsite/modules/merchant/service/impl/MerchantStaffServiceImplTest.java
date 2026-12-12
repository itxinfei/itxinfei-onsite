/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户子账号管理单测（08 §4.7）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.modules.merchant.dto.StaffResp;
import com.itxinfei.onsite.modules.merchant.dto.StaffSaveReq;
import com.itxinfei.onsite.modules.merchant.entity.MerchantStaff;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantStaffMapper;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;

/**
 * 商户子账号管理单测（08 §4.7）。
 *
 * <p>覆盖：list 商户隔离 + 手机号脱敏、create 密码必填 + mobile 查重 + status 默认 1、
 * update 归属校验 + 查重排除自身 + password null 不改、
 * delete 当前登录账号保护 + 最后一个店长保护。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class MerchantStaffServiceImplTest {

    private static final Long MERCHANT_A = 10L;
    private static final Long MERCHANT_B = 20L;
    private static final Long STAFF_A = 100L;
    private static final Long STAFF_B = 101L;

    private MerchantStaffMapper staffMapper;
    private MerchantStaffServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, MerchantStaff.class);
    }

    @BeforeEach
    void setUp() {
        staffMapper = mock(MerchantStaffMapper.class);
        service = new MerchantStaffServiceImpl(staffMapper);
    }

    private MerchantStaff sampleStaff(Long id, Long merchantId, int role) {
        MerchantStaff s = new MerchantStaff();
        s.setId(id);
        s.setMerchantId(merchantId);
        s.setName("店长");
        s.setMobile("13900139000");
        s.setRole(role);
        // O-113：样本行与实现口径一致（BCrypt round=10）
        s.setPasswordHash(org.springframework.security.crypto.bcrypt.BCrypt
                .hashpw("123456", org.springframework.security.crypto.bcrypt.BCrypt.gensalt(10)));
        s.setStatus(1);
        s.setCreatedAt(LocalDateTime.now());
        return s;
    }

    // ========== list ==========

    @Test
    void listMasksMobile() {
        when(staffMapper.selectList(any())).thenReturn(List.of(
                sampleStaff(STAFF_A, MERCHANT_A, 1)));
        List<StaffResp> list = service.list(MERCHANT_A);

        assertThat(list).hasSize(1);
        StaffResp resp = list.get(0);
        assertThat(resp.id()).isEqualTo("100");
        assertThat(resp.mobile()).isEqualTo("139****9000");
        assertThat(resp.role()).isEqualTo(1);
    }

    @Test
    void listKeepsShortMobileUnmasked() {
        MerchantStaff s = sampleStaff(STAFF_A, MERCHANT_A, 2);
        s.setMobile("12345");
        when(staffMapper.selectList(any())).thenReturn(List.of(s));
        assertThat(service.list(MERCHANT_A).get(0).mobile()).isEqualTo("12345");
    }

    // ========== create ==========

    @Test
    void createRejectsBlankPassword() {
        assertThatThrownBy(() -> service.create(MERCHANT_A,
                new StaffSaveReq("小李", "13800138000", 2, null, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.PARAM_INVALID));
        verify(staffMapper, org.mockito.Mockito.never()).insert(any(MerchantStaff.class));
    }

    @Test
    void createRejectsDuplicateMobile() {
        when(staffMapper.selectCount(any())).thenReturn(1L);
        assertThatThrownBy(() -> service.create(MERCHANT_A,
                new StaffSaveReq("小李", "13800138000", 2, "654321", 1)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.PARAM_INVALID));
    }

    @Test
    void createDefaultsStatusTo1() {
        when(staffMapper.selectCount(any())).thenReturn(0L);
        doAnswer(inv -> {
            ((MerchantStaff) inv.getArgument(0)).setId(STAFF_B);
            return 1;
        }).when(staffMapper).insert(any(MerchantStaff.class));

        StaffResp resp = service.create(MERCHANT_A,
                new StaffSaveReq("小李", "13800138000", 2, "654321", null));

        assertThat(resp.status()).isEqualTo(1);
        ArgumentCaptor<MerchantStaff> captor = ArgumentCaptor.forClass(MerchantStaff.class);
        verify(staffMapper).insert(captor.capture());
        MerchantStaff saved = captor.getValue();
        assertThat(saved.getMerchantId()).isEqualTo(MERCHANT_A);
        // O-113：新增密码经 BCrypt 哈希落库
        assertThat(saved.getPasswordHash()).isNotEqualTo("654321");
        assertThat(org.springframework.security.crypto.bcrypt.BCrypt
                .checkpw("654321", saved.getPasswordHash())).isTrue();
        assertThat(saved.getStatus()).isEqualTo(1);
    }

    // ========== update ==========

    @Test
    void updateRejectsNotOwned() {
        when(staffMapper.selectById(STAFF_A)).thenReturn(null);
        assertThatThrownBy(() -> service.update(MERCHANT_A, STAFF_A,
                new StaffSaveReq("小李", "13800138000", 2, null, 1)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.PARAM_INVALID));
    }

    @Test
    void updateRejectsCrossMerchant() {
        when(staffMapper.selectById(STAFF_A)).thenReturn(sampleStaff(STAFF_A, MERCHANT_B, 1));
        assertThatThrownBy(() -> service.update(MERCHANT_A, STAFF_A,
                new StaffSaveReq("小李", "13800138000", 2, null, 1)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.PARAM_INVALID));
    }

    @Test
    void updateRejectsDuplicateMobileOnOtherStaff() {
        when(staffMapper.selectById(STAFF_A)).thenReturn(sampleStaff(STAFF_A, MERCHANT_A, 1));
        when(staffMapper.selectCount(any())).thenReturn(1L);
        assertThatThrownBy(() -> service.update(MERCHANT_A, STAFF_A,
                new StaffSaveReq("小李", "13800138000", 2, null, 1)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.PARAM_INVALID));
    }

    @Test
    void updateKeepsPasswordWhenNull() {
        MerchantStaff staff = sampleStaff(STAFF_A, MERCHANT_A, 1);
        when(staffMapper.selectById(STAFF_A)).thenReturn(staff);
        when(staffMapper.selectCount(any())).thenReturn(0L);

        service.update(MERCHANT_A, STAFF_A,
                new StaffSaveReq("新店长", "13900139000", 1, null, 1));

        assertThat(staff.getName()).isEqualTo("新店长");
        assertThat(org.springframework.security.crypto.bcrypt.BCrypt
                .checkpw("123456", staff.getPasswordHash())).isTrue();
        verify(staffMapper).updateById(staff);
    }

    @Test
    void updateChangesPasswordAndKeepsStatusWhenNull() {
        MerchantStaff staff = sampleStaff(STAFF_A, MERCHANT_A, 1);
        staff.setStatus(1);
        when(staffMapper.selectById(STAFF_A)).thenReturn(staff);
        when(staffMapper.selectCount(any())).thenReturn(0L);

        service.update(MERCHANT_A, STAFF_A,
                new StaffSaveReq("新店长", "13900139000", 1, "newpass", null));

        assertThat(org.springframework.security.crypto.bcrypt.BCrypt
                .checkpw("newpass", staff.getPasswordHash())).isTrue();
        assertThat(staff.getStatus()).isEqualTo(1);
    }

    // ========== delete ==========

    @Test
    void deleteRejectsCurrentLoginAccount() {
        when(staffMapper.selectById(STAFF_A)).thenReturn(sampleStaff(STAFF_A, MERCHANT_A, 2));
        try (MockedStatic<StpMerchantUtil> stp = mockStatic(StpMerchantUtil.class)) {
            stp.when(StpMerchantUtil::getLoginIdAsLong).thenReturn(STAFF_A);
            assertThatThrownBy(() -> service.delete(MERCHANT_A, STAFF_A))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(SystemErrorCode.PARAM_INVALID));
        }
    }

    @Test
    void deleteProtectsLastManager() {
        when(staffMapper.selectById(STAFF_A)).thenReturn(sampleStaff(STAFF_A, MERCHANT_A, 1));
        when(staffMapper.selectCount(any())).thenReturn(1L);
        try (MockedStatic<StpMerchantUtil> stp = mockStatic(StpMerchantUtil.class)) {
            stp.when(StpMerchantUtil::getLoginIdAsLong).thenReturn(STAFF_B);
            assertThatThrownBy(() -> service.delete(MERCHANT_A, STAFF_A))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(SystemErrorCode.PARAM_INVALID));
        }
    }

    @Test
    void deleteAllowsNonManagerStaff() {
        when(staffMapper.selectById(STAFF_A)).thenReturn(sampleStaff(STAFF_A, MERCHANT_A, 2));
        try (MockedStatic<StpMerchantUtil> stp = mockStatic(StpMerchantUtil.class)) {
            stp.when(StpMerchantUtil::getLoginIdAsLong).thenReturn(STAFF_B);
            service.delete(MERCHANT_A, STAFF_A);
        }
        verify(staffMapper).deleteById(STAFF_A);
    }

    @Test
    void deleteAllowsManagerWhenMultipleExist() {
        when(staffMapper.selectById(STAFF_A)).thenReturn(sampleStaff(STAFF_A, MERCHANT_A, 1));
        when(staffMapper.selectCount(any())).thenReturn(2L);
        try (MockedStatic<StpMerchantUtil> stp = mockStatic(StpMerchantUtil.class)) {
            stp.when(StpMerchantUtil::getLoginIdAsLong).thenReturn(STAFF_B);
            service.delete(MERCHANT_A, STAFF_A);
        }
        verify(staffMapper).deleteById(STAFF_A);
    }
}