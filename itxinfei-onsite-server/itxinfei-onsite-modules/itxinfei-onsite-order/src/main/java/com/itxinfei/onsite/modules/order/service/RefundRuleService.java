package com.itxinfei.onsite.modules.order.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.RefundAuditRule;
import com.itxinfei.onsite.modules.order.entity.RefundRule;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderRefundMapper;
import com.itxinfei.onsite.modules.order.mapper.RefundAuditRuleMapper;
import com.itxinfei.onsite.modules.order.mapper.RefundRuleMapper;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class RefundRuleService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final long MILLIS_PER_HOUR = 3_600_000L;

    private final RefundRuleMapper refundRuleMapper;
    private final RefundAuditRuleMapper refundAuditRuleMapper;
    private final OrderRefundMapper orderRefundMapper;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    /** 唯一 Spring 注入构造器（单构造器隐式注入；包级 5 参构造器仅供同包单测注入固定 Clock）。 */
    @Autowired
    public RefundRuleService(RefundRuleMapper refundRuleMapper,
                             RefundAuditRuleMapper refundAuditRuleMapper,
                             OrderRefundMapper orderRefundMapper,
                             ObjectMapper objectMapper) {
        this(refundRuleMapper, refundAuditRuleMapper, orderRefundMapper, objectMapper, Clock.systemDefaultZone());
    }

    RefundRuleService(RefundRuleMapper refundRuleMapper,
                      RefundAuditRuleMapper refundAuditRuleMapper,
                      OrderRefundMapper orderRefundMapper,
                      ObjectMapper objectMapper,
                      Clock clock) {
        this.refundRuleMapper = refundRuleMapper;
        this.refundAuditRuleMapper = refundAuditRuleMapper;
        this.orderRefundMapper = orderRefundMapper;
        this.objectMapper = objectMapper;
        this.clock = clock;
    }

    public RefundQuote quoteCancellation(Order order) {
        LocalDateTime now = clock.instant().atZone(clock.getZone()).toLocalDateTime();
        long millisToAppoint = Duration.between(now, order.getAppointTime()).toMillis();
        if (millisToAppoint < 0) {
            throw new BusinessException(OrderErrorCode.CANCEL_TIMEOUT);
        }
        RefundRule rule = refundRuleMapper.findActiveAt(now).stream()
                .filter(candidate -> millisToAppoint >= candidate.getMinHours()
                        .multiply(BigDecimal.valueOf(MILLIS_PER_HOUR)).longValueExact())
                .filter(candidate -> candidate.getMaxHours() == null
                        || millisToAppoint < candidate.getMaxHours()
                                .multiply(BigDecimal.valueOf(MILLIS_PER_HOUR)).longValueExact())
                .min(Comparator.comparing(RefundRuleService::intervalWidth)
                        .thenComparing(RefundRule::getId))
                .orElseThrow(() -> new BusinessException(SystemErrorCode.CONFIG_MISSING,
                        "退款时间规则缺失：refund_rule"));
        long amount = calculateRefund(order, rule.getRefundRatio(), rule.getTravelFeeRatio());
        if (amount == 0) {
            throw new BusinessException(OrderErrorCode.CANCEL_TIMEOUT);
        }
        return buildQuote(order, amount, rule);
    }

    public RefundQuote quoteAfterSales(Order order) {
        long amount = remainingRefundable(order);
        if (amount == 0) {
            throw new ParamException("当前订单无可退金额");
        }
        return buildQuote(order, amount, null);
    }

    private RefundQuote buildQuote(Order order, long amount, RefundRule timeRule) {
        long remaining = remainingRefundable(order);
        long refundAmount = Math.min(amount, remaining);
        if (refundAmount <= 0) {
            throw new ParamException("当前订单无可退金额");
        }
        RefundAuditRule auditRule = refundAuditRuleMapper.findActiveAt(clock.instant().atZone(clock.getZone()).toLocalDateTime())
                .stream()
                .filter(candidate -> refundAmount > candidate.getMinFen().longValue())
                .filter(candidate -> candidate.getMaxFen() == null || refundAmount <= candidate.getMaxFen().longValue())
                .min(Comparator.comparing(RefundAuditRule::getId))
                .orElseThrow(() -> new BusinessException(SystemErrorCode.CONFIG_MISSING,
                        "退款金额审批规则缺失：refund_audit_rule"));

        ObjectNode snapshot = objectMapper.createObjectNode();
        if (timeRule != null) {
            snapshot.put("timeRuleId", timeRule.getId());
            snapshot.put("tierCode", timeRule.getTierCode());
            snapshot.put("refundRatio", timeRule.getRefundRatio());
            snapshot.put("travelFeeRatio", timeRule.getTravelFeeRatio());
        }
        snapshot.put("auditRuleId", auditRule.getId());
        snapshot.put("auditLevel", auditRule.getAuditLevel());
        snapshot.put("slaHours", auditRule.getSlaHours());
        return new RefundQuote(timeRule == null ? null : timeRule.getId(), auditRule.getId(),
                auditRule.getAuditLevel(), snapshot.toString(), refundAmount);
    }

    private long remainingRefundable(Order order) {
        long paid = order.getPayAmount() == null ? 0L : order.getPayAmount();
        long refunded = orderRefundMapper.sumSucceededAmount(order.getId());
        return Math.max(0L, paid - refunded);
    }

    private long calculateRefund(Order order, int serviceRatio, int travelRatio) {
        long serviceFee = order.getAmount() == null ? 0L : order.getAmount();
        long travelFee = order.getTravelFee() == null ? 0L : order.getTravelFee();
        long discount = order.getDiscountAmount() == null ? 0L : order.getDiscountAmount();
        long gross = serviceFee + travelFee;
        long serviceDiscount = gross == 0L ? 0L
                : BigDecimal.valueOf(discount).multiply(BigDecimal.valueOf(serviceFee))
                        .divide(BigDecimal.valueOf(gross), 0, RoundingMode.HALF_UP).longValueExact();
        long travelDiscount = discount - serviceDiscount;
        long serviceRefund = applyRatio(serviceFee - serviceDiscount, serviceRatio);
        long travelRefund = applyRatio(travelFee - travelDiscount, travelRatio);
        return Math.min(serviceRefund + travelRefund, order.getPayAmount());
    }

    private long applyRatio(long amount, int ratio) {
        return BigDecimal.valueOf(amount).multiply(BigDecimal.valueOf(ratio))
                .divide(HUNDRED, 0, RoundingMode.HALF_UP).longValueExact();
    }

    private static BigDecimal intervalWidth(RefundRule rule) {
        return rule.getMaxHours() == null ? BigDecimal.valueOf(Long.MAX_VALUE)
                : rule.getMaxHours().subtract(rule.getMinHours());
    }

    public record RefundQuote(Long refundRuleId,
                              Long auditRuleId,
                              Integer auditLevel,
                              String ruleSnapshot,
                              long refundAmount) {
    }
}
