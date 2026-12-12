/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端阶梯抽佣档位服务单测（08 §5.4 commission-tier/{id}）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.order.dto.CommissionTierResp;
import com.itxinfei.onsite.modules.order.dto.CommissionTierUpdateReq;
import com.itxinfei.onsite.modules.order.entity.CommissionTierRule;
import com.itxinfei.onsite.modules.order.mapper.CommissionTierRuleMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 运营端阶梯抽佣档位服务单测（08 §5.4）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminCommissionTierServiceImplTest {

    private CommissionTierRuleMapper tierMapper;
    private AdminCommissionTierServiceImpl service;

    @BeforeEach
    void setUp() {
        tierMapper = mock(CommissionTierRuleMapper.class);
        service = new AdminCommissionTierServiceImpl(tierMapper);
    }

    private CommissionTierRule rule() {
        CommissionTierRule rule = new CommissionTierRule();
        rule.setId(1L);
        rule.setScopeType(2);
        rule.setMerchantId(10L);
        rule.setTierMinGmv(0L);
        rule.setTierMaxGmv(1_000_000L);
        rule.setPlatformRate(new BigDecimal("0.45"));
        rule.setStatPeriod(1);
        rule.setStatus(1);
        return rule;
    }

    @Test
    void updateTierRejectsNullId() {
        assertThatThrownBy(() -> service.updateTier(null, new CommissionTierUpdateReq(new BigDecimal("0.5"), 1)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("档位 ID 必填");
    }

    @Test
    void updateTierRejectsNullRequestOrRate() {
        assertThatThrownBy(() -> service.updateTier(1L, null))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("platformRate 必填");
        assertThatThrownBy(() -> service.updateTier(1L, new CommissionTierUpdateReq(null, 1)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("platformRate 必填");
    }

    @Test
    void updateTierRejectsNonPositiveRate() {
        assertThatThrownBy(() -> service.updateTier(1L,
                new CommissionTierUpdateReq(BigDecimal.ZERO, 1)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("(0,1]");
    }

    @Test
    void updateTierRejectsRateAboveOne() {
        assertThatThrownBy(() -> service.updateTier(1L,
                new CommissionTierUpdateReq(new BigDecimal("1.01"), 1)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("(0,1]");
    }

    @Test
    void updateTierRejectsMissingRule() {
        when(tierMapper.selectById(99L)).thenReturn(null);

        assertThatThrownBy(() -> service.updateTier(99L,
                new CommissionTierUpdateReq(new BigDecimal("0.5"), 1)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("抽佣档位不存在");
    }

    @Test
    void updateTierUpdatesRateAndStatus() {
        CommissionTierRule existing = rule();
        when(tierMapper.selectById(1L)).thenReturn(existing);

        CommissionTierResp resp = service.updateTier(1L,
                new CommissionTierUpdateReq(new BigDecimal("0.40"), 0));

        verify(tierMapper).updateById(existing);
        assertThat(existing.getPlatformRate()).isEqualByComparingTo("0.40");
        assertThat(existing.getStatus()).isEqualTo(0);
        assertThat(resp.id()).isEqualTo("1");
        assertThat(resp.scopeType()).isEqualTo(2);
        assertThat(resp.merchantId()).isEqualTo("10");
        assertThat(resp.tierMinGmv()).isEqualTo("0");
        assertThat(resp.tierMaxGmv()).isEqualTo("1000000");
        assertThat(resp.platformRate()).isEqualByComparingTo("0.40");
        assertThat(resp.statPeriod()).isEqualTo(1);
        assertThat(resp.status()).isEqualTo(0);
    }

    @Test
    void updateTierKeepsStatusWhenNullAndHandlesNullThresholds() {
        CommissionTierRule existing = rule();
        existing.setMerchantId(null);
        existing.setTierMinGmv(null);
        existing.setTierMaxGmv(null);
        when(tierMapper.selectById(2L)).thenReturn(existing);

        CommissionTierResp resp = service.updateTier(2L,
                new CommissionTierUpdateReq(BigDecimal.ONE, null));

        assertThat(existing.getStatus()).isEqualTo(1); // 未传 status 保持原值
        assertThat(resp.merchantId()).isNull();
        assertThat(resp.tierMinGmv()).isNull();
        assertThat(resp.tierMaxGmv()).isNull();
        assertThat(resp.platformRate()).isEqualByComparingTo("1");
    }
}
