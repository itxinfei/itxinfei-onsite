package com.itxinfei.onsite.modules.order.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.RefundAuditRule;
import com.itxinfei.onsite.modules.order.entity.RefundRule;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderRefundMapper;
import com.itxinfei.onsite.modules.order.mapper.RefundAuditRuleMapper;
import com.itxinfei.onsite.modules.order.mapper.RefundRuleMapper;

import tools.jackson.databind.ObjectMapper;

class RefundRuleServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 24, 12, 0);
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private static final Clock CLOCK = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);

    private RefundRuleMapper ruleMapper;
    private RefundAuditRuleMapper auditRuleMapper;
    private OrderRefundMapper refundMapper;
    private RefundRuleService service;

    @BeforeEach
    void setUp() {
        ruleMapper = mock(RefundRuleMapper.class);
        auditRuleMapper = mock(RefundAuditRuleMapper.class);
        refundMapper = mock(OrderRefundMapper.class);
        service = new RefundRuleService(ruleMapper, auditRuleMapper, refundMapper,
                new ObjectMapper(), CLOCK);
        when(ruleMapper.findActiveAt(NOW)).thenReturn(timeRules());
        when(auditRuleMapper.findActiveAt(NOW)).thenReturn(auditRules());
    }

    @Test
    void cancellationUsesExactTwentyFourTwelveAndTwoHourBoundaries() {
        assertRefund(Duration.ofHours(24), 1L, 11_000L);
        assertRefund(Duration.ofHours(12), 2L, 8_400L);
        assertRefund(Duration.ofHours(2), 3L, 5_200L);
    }

    @Test
    void cancellationDoesNotRoundUpToHigherRefundTierWithinOneMillisecond() {
        assertRefund(Duration.ofHours(24).minusMillis(1), 2L, 8_400L);
        assertRefund(Duration.ofHours(12).minusMillis(1), 3L, 5_200L);
        assertThatThrownBy(() -> service.quoteCancellation(orderAt(Duration.ofHours(2).minusMillis(1))))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.CANCEL_TIMEOUT));
    }

    @Test
    void cancellationDoesNotTruncatePartialHours() {
        assertRefund(Duration.ofHours(23).plusMinutes(59), 2L, 8_400L);
        assertRefund(Duration.ofHours(11).plusMinutes(59), 3L, 5_200L);
        assertThatThrownBy(() -> service.quoteCancellation(orderAt(Duration.ofHours(1).plusMinutes(59))))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.CANCEL_TIMEOUT));
    }

    @Test
    void cancellationRejectsPastAppointmentWithoutCreatingZeroRefund() {
        assertThatThrownBy(() -> service.quoteCancellation(orderAt(Duration.ofMinutes(-1))))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.CANCEL_TIMEOUT));
        verify(refundMapper, never()).sumSucceededAmount(1L);
    }

    @Test
    void cancellationChoosesNarrowestMatchingRuleIndependentOfQueryOrder() {
        RefundRule broad = rule(5L, BigDecimal.ZERO, null, 100, 100);
        when(ruleMapper.findActiveAt(NOW)).thenReturn(List.of(rule(1L, new BigDecimal("24"), null, 100, 100),
                broad, rule(2L, new BigDecimal("12"), new BigDecimal("24"), 80, 40)));

        RefundRuleService.RefundQuote quote = service.quoteCancellation(orderAt(Duration.ofHours(13)));

        assertThat(quote.refundRuleId()).isEqualTo(2L);
        assertThat(quote.refundAmount()).isEqualTo(8_400L);
    }

    @Test
    void cancellationFailsWhenNoEffectiveTimeRuleExists() {
        when(ruleMapper.findActiveAt(NOW)).thenReturn(List.of());

        assertThatThrownBy(() -> service.quoteCancellation(orderAt(Duration.ofHours(24))))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.CONFIG_MISSING));
    }

    @Test
    void cancellationAllocatesDiscountAcrossServiceAndTravelFees() {
        Order order = orderAt(Duration.ofHours(12));
        order.setTravelFee(2_000L);
        order.setDiscountAmount(1_000L);
        order.setPayAmount(11_000L);

        assertThat(service.quoteCancellation(order).refundAmount()).isEqualTo(8_067L);
    }

    @Test
    void cancellationCapsRefundAtRemainingPaidAmount() {
        when(refundMapper.sumSucceededAmount(1L)).thenReturn(9_000L);

        assertThat(service.quoteCancellation(orderAt(Duration.ofHours(24))).refundAmount()).isEqualTo(2_000L);
    }

    @Test
    void afterSalesUsesRemainingPaidAmountWithoutTimeRules() {
        Order order = orderAt(Duration.ofHours(-48));
        when(refundMapper.sumSucceededAmount(1L)).thenReturn(1_000L);

        RefundRuleService.RefundQuote quote = service.quoteAfterSales(order);

        assertThat(quote.refundRuleId()).isNull();
        assertThat(quote.refundAmount()).isEqualTo(10_000L);
        assertThat(quote.ruleSnapshot()).doesNotContain("timeRuleId");
        verify(ruleMapper, never()).findActiveAt(NOW);
    }

    @Test
    void afterSalesRejectsFullyRefundedOrder() {
        when(refundMapper.sumSucceededAmount(1L)).thenReturn(11_000L);

        assertThatThrownBy(() -> service.quoteAfterSales(orderAt(Duration.ofHours(-48))))
                .hasMessageContaining("无可退金额");
        verify(auditRuleMapper, never()).findActiveAt(NOW);
    }

    @Test
    void auditRulesUseLeftOpenRightClosedBoundaries() {
        assertAudit(20_000L, 1L, 0);
        assertAudit(20_001L, 2L, 1);
        assertAudit(100_000L, 2L, 1);
        assertAudit(100_001L, 3L, 2);
        assertAudit(499_999L, 3L, 2);
        assertAudit(500_000L, 4L, 3);
    }

    @Test
    void cancellationFreezesTimeAndAuditRuleSnapshot() {
        RefundRuleService.RefundQuote quote = service.quoteCancellation(orderAt(Duration.ofHours(12)));

        assertThat(quote.auditRuleId()).isEqualTo(1L);
        assertThat(quote.auditLevel()).isZero();
        assertThat(quote.ruleSnapshot())
                .contains("\"timeRuleId\":2", "\"auditRuleId\":1", "\"slaHours\":0");
    }

    @Test
    void missingAuditRuleFailsWithRegisteredConfigError() {
        when(auditRuleMapper.findActiveAt(NOW)).thenReturn(List.of());

        assertThatThrownBy(() -> service.quoteAfterSales(orderAt(Duration.ofHours(-48))))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(SystemErrorCode.CONFIG_MISSING));
    }

    private void assertRefund(Duration untilAppointment, Long ruleId, long amount) {
        RefundRuleService.RefundQuote quote = service.quoteCancellation(orderAt(untilAppointment));
        assertThat(quote.refundRuleId()).isEqualTo(ruleId);
        assertThat(quote.refundAmount()).isEqualTo(amount);
    }

    private void assertAudit(long amount, Long ruleId, int level) {
        Order order = orderAt(Duration.ofHours(-48));
        order.setAmount(amount);
        order.setTravelFee(0L);
        order.setPayAmount(amount);
        RefundRuleService.RefundQuote quote = service.quoteAfterSales(order);
        assertThat(quote.auditRuleId()).isEqualTo(ruleId);
        assertThat(quote.auditLevel()).isEqualTo(level);
    }

    private Order orderAt(Duration untilAppointment) {
        Order order = new Order();
        order.setId(1L);
        order.setAppointTime(NOW.plus(untilAppointment));
        order.setAmount(10_000L);
        order.setTravelFee(1_000L);
        order.setDiscountAmount(0L);
        order.setPayAmount(11_000L);
        return order;
    }

    private List<RefundRule> timeRules() {
        return List.of(rule(1L, new BigDecimal("24"), null, 100, 100),
                rule(2L, new BigDecimal("12"), new BigDecimal("24"), 80, 40),
                rule(3L, new BigDecimal("2"), new BigDecimal("12"), 50, 20),
                rule(4L, BigDecimal.ZERO, new BigDecimal("2"), 0, 0));
    }

    private RefundRule rule(Long id, BigDecimal min, BigDecimal max, int refundRatio, int travelRatio) {
        RefundRule rule = new RefundRule();
        rule.setId(id);
        rule.setTierCode("TIER_" + id);
        rule.setMinHours(min);
        rule.setMaxHours(max);
        rule.setRefundRatio(refundRatio);
        rule.setTravelFeeRatio(travelRatio);
        return rule;
    }

    private List<RefundAuditRule> auditRules() {
        RefundAuditRule first = auditRule(1L, 0L, 20_000L, 0, 0);
        RefundAuditRule second = auditRule(2L, 20_000L, 100_000L, 1, 2);
        RefundAuditRule third = auditRule(3L, 100_000L, 499_999L, 2, 8);
        RefundAuditRule fourth = auditRule(4L, 499_999L, null, 3, 24);
        return List.of(first, second, third, fourth);
    }

    private RefundAuditRule auditRule(Long id, Long min, Long max, int level, int sla) {
        RefundAuditRule rule = new RefundAuditRule();
        rule.setId(id);
        rule.setMinFen(min);
        rule.setMaxFen(max);
        rule.setAuditLevel(level);
        rule.setSlaHours(sla);
        return rule;
    }
}
