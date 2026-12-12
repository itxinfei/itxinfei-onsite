/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户信息单测（08 §4.7）。
 */
package com.itxinfei.onsite.modules.merchant.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.merchant.dto.MerchantInfoResp;
import com.itxinfei.onsite.modules.merchant.dto.MerchantInfoUpdateReq;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import com.itxinfei.onsite.modules.merchant.error.MerchantErrorCode;
import com.itxinfei.onsite.modules.merchant.mapper.MerchantMapper;

/**
 * 商户信息单测（08 §4.7）。
 *
 * <p>覆盖：商户信息查询（不存在 → 30001）、信息编辑（null 字段不修改）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class MerchantInfoServiceImplTest {

    private static final Long MERCHANT_A = 10L;

    private MerchantMapper merchantMapper;
    private MerchantInfoServiceImpl service;

    @BeforeEach
    void setUp() {
        merchantMapper = mock(MerchantMapper.class);
        service = new MerchantInfoServiceImpl(merchantMapper);
    }

    private Merchant sampleMerchant() {
        Merchant m = new Merchant();
        m.setId(MERCHANT_A);
        m.setMerchantName("心飞养生馆");
        m.setMerchantType(1);
        m.setMobile("13900139000");
        m.setStatus(1);
        return m;
    }

    @Test
    void getReturnsMerchantInfo() {
        when(merchantMapper.selectById(MERCHANT_A)).thenReturn(sampleMerchant());
        MerchantInfoResp resp = service.get(MERCHANT_A);
        assertThat(resp.merchantName()).isEqualTo("心飞养生馆");
        assertThat(resp.id()).isEqualTo("10");
    }

    @Test
    void getRejectsMissingMerchant() {
        when(merchantMapper.selectById(MERCHANT_A)).thenReturn(null);
        assertThatThrownBy(() -> service.get(MERCHANT_A))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(MerchantErrorCode.NOT_REGISTERED));
    }

    @Test
    void updateModifiesNonNullFields() {
        Merchant merchant = sampleMerchant();
        when(merchantMapper.selectById(MERCHANT_A)).thenReturn(merchant);

        service.update(MERCHANT_A, new MerchantInfoUpdateReq(
                "新店名", null, null, null, null, null, null,
                "新地址", null, null, "新简介", null));

        assertThat(merchant.getMerchantName()).isEqualTo("新店名");
        assertThat(merchant.getAddress()).isEqualTo("新地址");
        assertThat(merchant.getIntro()).isEqualTo("新简介");
        verify(merchantMapper).updateById(any(Merchant.class));
    }

    @Test
    void updateRejectsMissingMerchant() {
        when(merchantMapper.selectById(MERCHANT_A)).thenReturn(null);
        assertThatThrownBy(() -> service.update(MERCHANT_A,
                new MerchantInfoUpdateReq(null, null, null, null, null, null, null,
                        null, null, null, null, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(MerchantErrorCode.NOT_REGISTERED));
    }
}