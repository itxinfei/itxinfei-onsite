/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：营业时间校验服务单测（08 §5.29 G7）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.merchant.dto.MerchantBusinessHoursCheckResp;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.error.MerchantErrorCode;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;

/**
 * 营业时间校验服务单测（08 §5.29 G7）。
 *
 * <p>覆盖：商户缺失、冻结、审核中（status=null/0）、未配置营业时间默认全天放行、
 * 正常区间边界（起点含/终点不含）、跨零点区间内外、格式异常放行；time 缺省走当前时间。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class MerchantBusinessHoursServiceImplTest {

    private static final Long MERCHANT_ID = 200L;

    @Mock
    private MerchantMapper merchantMapper;

    @InjectMocks
    private MerchantBusinessHoursServiceImpl service;

    private Merchant merchant(Integer status, String businessHours) {
        Merchant m = new Merchant();
        m.setId(MERCHANT_ID);
        m.setMerchantName("心飞养生馆");
        m.setStatus(status);
        m.setBusinessHours(businessHours);
        return m;
    }

    @Test
    void checkThrowsWhenMerchantMissing() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.check(MERCHANT_ID, LocalTime.NOON))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(MerchantErrorCode.NOT_REGISTERED));
    }

    @Test
    void checkRejectsFrozenMerchant() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(2, "09:00-18:00"));

        MerchantBusinessHoursCheckResp resp = service.check(MERCHANT_ID, LocalTime.NOON);

        assertThat(resp.inBusinessHours()).isFalse();
        assertThat(resp.reason()).isEqualTo("商户已冻结");
        assertThat(resp.nightEnabled()).isFalse();
        assertThat(resp.nightStart()).isNull();
        assertThat(resp.nightEnd()).isNull();
        assertThat(resp.surchargeRatio()).isNull();
    }

    @Test
    void checkRejectsPendingMerchantWhenStatusNullAndUsesCurrentTime() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(null, "09:00-18:00"));

        MerchantBusinessHoursCheckResp resp = service.check(MERCHANT_ID, null);

        assertThat(resp.inBusinessHours()).isFalse();
        assertThat(resp.reason()).isEqualTo("商户审核中，未开通营业");
    }

    @Test
    void checkRejectsPendingMerchantWhenStatusZero() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(0, "09:00-18:00"));

        MerchantBusinessHoursCheckResp resp = service.check(MERCHANT_ID, LocalTime.NOON);

        assertThat(resp.inBusinessHours()).isFalse();
        assertThat(resp.reason()).isEqualTo("商户审核中，未开通营业");
    }

    @Test
    void checkAllowsWhenBusinessHoursNull() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(1, null));

        MerchantBusinessHoursCheckResp resp = service.check(MERCHANT_ID, LocalTime.MIDNIGHT);

        assertThat(resp.inBusinessHours()).isTrue();
        assertThat(resp.reason()).isNull();
        assertThat(resp.nightEnabled()).isFalse();
    }

    @Test
    void checkAllowsWhenBusinessHoursBlank() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(1, "   "));

        MerchantBusinessHoursCheckResp resp = service.check(MERCHANT_ID, LocalTime.NOON);

        assertThat(resp.inBusinessHours()).isTrue();
        assertThat(resp.reason()).isNull();
    }

    @Test
    void checkWithinNormalRangeIncludingStartExcludingEnd() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(1, "09:00-18:00"));

        assertThat(service.check(MERCHANT_ID, LocalTime.of(9, 0)).inBusinessHours()).isTrue();
        assertThat(service.check(MERCHANT_ID, LocalTime.of(12, 30)).inBusinessHours()).isTrue();
        assertThat(service.check(MERCHANT_ID, LocalTime.of(17, 59)).inBusinessHours()).isTrue();
        assertThat(service.check(MERCHANT_ID, LocalTime.of(18, 0)).inBusinessHours()).isFalse();
        assertThat(service.check(MERCHANT_ID, LocalTime.of(8, 59)).inBusinessHours()).isFalse();
    }

    @Test
    void checkOutsideNormalRangeReturnsReasonWithHours() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(1, "09:00-18:00"));

        MerchantBusinessHoursCheckResp resp = service.check(MERCHANT_ID, LocalTime.of(20, 0));

        assertThat(resp.inBusinessHours()).isFalse();
        assertThat(resp.reason()).contains("09:00-18:00");
        assertThat(resp.nightEnabled()).isFalse();
    }

    @Test
    void checkCrossMidnightRangeInside() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(1, "22:00-06:00"));

        assertThat(service.check(MERCHANT_ID, LocalTime.of(22, 0)).inBusinessHours()).isTrue();
        assertThat(service.check(MERCHANT_ID, LocalTime.of(23, 30)).inBusinessHours()).isTrue();
        assertThat(service.check(MERCHANT_ID, LocalTime.of(3, 0)).inBusinessHours()).isTrue();
        assertThat(service.check(MERCHANT_ID, LocalTime.of(5, 59)).inBusinessHours()).isTrue();
    }

    @Test
    void checkCrossMidnightRangeOutside() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(1, "22:00-06:00"));

        assertThat(service.check(MERCHANT_ID, LocalTime.NOON).inBusinessHours()).isFalse();
        assertThat(service.check(MERCHANT_ID, LocalTime.of(6, 0)).inBusinessHours()).isFalse();
        assertThat(service.check(MERCHANT_ID, LocalTime.of(21, 59)).inBusinessHours()).isFalse();
    }

    @Test
    void checkMalformedHoursWithoutDashPasses() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(1, "2200"));

        assertThat(service.check(MERCHANT_ID, LocalTime.NOON).inBusinessHours()).isTrue();
    }

    @Test
    void checkMalformedHoursWithTrailingDashPasses() {
        when(merchantMapper.selectById(MERCHANT_ID)).thenReturn(merchant(1, "22:00-"));

        assertThat(service.check(MERCHANT_ID, LocalTime.NOON).inBusinessHours()).isTrue();
    }
}
