/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：T+1 分账服务实现（08 §5.12 / 29 §4-§5；M1 Mock 通道）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.order.dto.SplitStatusResp;
import com.itxinfei.onsite.modules.order.dto.SplitTriggerResp;
import com.itxinfei.onsite.modules.order.entity.CommissionTierRule;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.SplitRecord;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.CommissionTierRuleMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.SplitRecordMapper;
import com.itxinfei.onsite.modules.order.service.SplitService;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * T+1 分账服务实现（08 §5.12 / 29 §4-§5；M1 Mock 通道）。
 *
 * <p>金额口径（29 §4.1）：佣金基数 = 服务费+加项+加钟（实付，不含出行费）；
 * 档位按技师自然月佣金基数累计 (min,max] 命中，商户级覆盖（scope=2）优先；
 * 平台佣金 = 基数 × rate 向下取整，余数归技师；结果快照入 split_record 不回溯。
 *
 * <p>M1 Mock（15 §8 真实通道 M2）：SplitChannel 恒成功（29 §4.0 抽象 M2 落地
 * WeChatSplitChannel/AgencySplitChannel）；失败退避（90019）/人工队列（90020）
 * 码位已注册，通道接入后启用。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
public class SplitServiceImpl implements SplitService {

    /** 分账子机：0 待分账（29 §5.1 PENDING）。 */
    private static final int SPLIT_PENDING_DONE = 0;

    /** 分账子机：2 成功（29 §5.1 SUCCESS）。 */
    private static final int SPLIT_SUCCESS_DONE = 2;

    /** 分账失败/人工（29 §5.1 FAILED/MANUAL，M1 Mock 不触发）。 */
    private static final int SPLIT_FAILED_DONE = 3;

    /** 扫描批次上限（防长事务）。 */
    private static final int SCAN_BATCH_LIMIT = 100;

    private final OrderMapper orderMapper;
    private final SplitRecordMapper splitRecordMapper;
    private final CommissionTierRuleMapper commissionTierRuleMapper;
    private final OrderStateMachine orderStateMachine;
    private final ConfigService configService;
    private final ObjectMapper objectMapper;

    public SplitServiceImpl(OrderMapper orderMapper, SplitRecordMapper splitRecordMapper,
                            CommissionTierRuleMapper commissionTierRuleMapper,
                            OrderStateMachine orderStateMachine, ConfigService configService,
                            ObjectMapper objectMapper) {
        this.orderMapper = orderMapper;
        this.splitRecordMapper = splitRecordMapper;
        this.commissionTierRuleMapper = commissionTierRuleMapper;
        this.orderStateMachine = orderStateMachine;
        this.configService = configService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SplitTriggerResp triggerSplit(String orderNo, String triggerSource, String idempotencyKey, long operatorId) {
        Order order = requireOrder(orderNo);

        // 幂等：已分账（13）或分账记录已成功 → 直接返回上次结果（29 §4.3 E7，不重复扣款）
        SplitRecord record = findRecord(orderNo);
        if (record != null && record.getIsSplitDone() != null
                && (record.getIsSplitDone() == SPLIT_SUCCESS_DONE
                    || order.getStatus() == OrderStatus.SPLIT_DONE.getValue())) {
            return new SplitTriggerResp(orderNo, order.getStatus(), record.getChannelTxnId(),
                    String.valueOf(record.getServiceAmount()), String.valueOf(record.getPlatformAmount()),
                    record.getSettleTime());
        }
        if (order.getStatus() == OrderStatus.SPLIT_DONE.getValue()) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID);
        }
        // 状态前置：须 8 待分账（7→8 由 T+1 TRIGGER_SETTLE 承载，08 §5.12 / 25 §2.1）
        if (order.getStatus() != OrderStatus.SPLIT_PENDING.getValue()) {
            throw new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID);
        }

        if (record == null) {
            record = buildRecord(order);
            splitRecordMapper.insert(record);
        }

        // M1 Mock 通道：恒成功（M2 接 29 §4.0 SplitChannel；失败 90019 退避 / 90020 MANUAL）
        String source = triggerSource == null || triggerSource.isBlank() ? "MANUAL" : triggerSource;
        String channelSerialNo = record.getChannelTxnId() != null && !record.getChannelTxnId().isBlank()
                ? record.getChannelTxnId()
                : "SPLIT" + LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE)
                    + String.format("%04d", order.getId() % 10_000);
        record.setChannelCode("MOCK");
        record.setChannelTxnId(channelSerialNo);
        record.setChannelAccountId("MOCK-PLATFORM");
        record.setIsSplitDone(SPLIT_SUCCESS_DONE);
        record.setSettleTime(LocalDateTime.now());
        record.setOperatorId(operatorId);
        record.setResponseJson(writeJson(Map.of("code", 0, "triggerSource", source,
                "idempotencyKey", idempotencyKey == null ? "" : idempotencyKey)));
        splitRecordMapper.updateById(record);

        // 8→13（25 §2.1；状态机零绕行，必写 order_status_log）
        OperatorType operatorType = operatorId > 0 ? OperatorType.ADMIN : OperatorType.SYSTEM;
        orderStateMachine.fire(orderNo, OrderEvent.SPLIT_SUCCESS, operatorType, operatorId,
                "T+1 分账成功（" + source + "）");
        return new SplitTriggerResp(orderNo, OrderStatus.SPLIT_DONE.getValue(), channelSerialNo,
                String.valueOf(record.getServiceAmount()), String.valueOf(record.getPlatformAmount()),
                record.getSettleTime());
    }

    @Override
    public SplitStatusResp splitStatus(String orderNo) {
        Order order = requireOrder(orderNo);
        SplitRecord record = findRecord(orderNo);
        if (record == null) {
            return new SplitStatusResp(orderNo, order.getStatus(), null, null, null,
                    String.valueOf(order.getPayAmount()), null, null, null, null, null, null, null, null, null);
        }
        boolean failed = record.getIsSplitDone() != null && record.getIsSplitDone() >= SPLIT_FAILED_DONE;
        return new SplitStatusResp(orderNo, order.getStatus(), record.getIsSplitDone(),
                record.getChannelCode(), record.getChannelTxnId(),
                String.valueOf(record.getPaidAmount()), String.valueOf(record.getServiceAmount()),
                String.valueOf(record.getPlatformAmount()), record.getPlatformRate(),
                String.valueOf(record.getMerchantAmount()), String.valueOf(record.getTherapistAmount()),
                String.valueOf(record.getTravelFeeShare()), String.valueOf(record.getCouponSubsidyPlatform()),
                record.getSettleTime(),
                failed ? "分账失败/转人工（M2 通道接入后返回通道失败原因）" : null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int settleTimeoutScan() {
        int hours = configService.getInt("commission.settlement_hours_after_complete", 24);
        LocalDateTime cutoff = LocalDateTime.now().minusHours(hours);
        List<Order> due = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.COMPLETED.getValue())
                .le(Order::getCompleteTime, cutoff)
                .last("LIMIT " + SCAN_BATCH_LIMIT));
        int count = 0;
        for (Order order : due) {
            try {
                orderStateMachine.fire(order.getOrderNo(), OrderEvent.TRIGGER_SETTLE,
                        OperatorType.SYSTEM, 0L, "T+1 无售后自动进入待分账");
                if (findRecord(order.getOrderNo()) == null) {
                    splitRecordMapper.insert(buildRecord(order));
                }
                count++;
            } catch (BusinessException e) {
                log.warn("[SplitSettleJob] 订单 {} 进入待分账失败：{}", order.getOrderNo(), e.getMessage());
            }
        }
        return count;
    }

    @Override
    public int compensateSplitScan() {
        List<Order> pending = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.SPLIT_PENDING.getValue())
                .last("LIMIT " + SCAN_BATCH_LIMIT));
        int count = 0;
        for (Order order : pending) {
            SplitRecord record = findRecord(order.getOrderNo());
            if (record != null && record.getIsSplitDone() != null && record.getIsSplitDone() != SPLIT_PENDING_DONE) {
                // 3 失败退避 / 4 人工：不自动重试（29 §4.4 禁止自动重试与自动降级，M2 退避补偿器承载）
                continue;
            }
            try {
                triggerSplit(order.getOrderNo(), "CRON", null, 0L);
                count++;
            } catch (BusinessException e) {
                log.warn("[SplitSettleJob] 订单 {} 分账触发失败：{}", order.getOrderNo(), e.getMessage());
            }
        }
        return count;
    }

    /**
     * 构建分账记录（29 §4.1 金额口径 + 档位快照）。
     */
    private SplitRecord buildRecord(Order order) {
        // 佣金基数 = 实付 − 出行费（服务费+加项+加钟；29 §4.1，M1 无券，平台券分支 M3 生效）
        long base = order.getPayAmount() - (order.getTravelFee() == null ? 0L : order.getTravelFee());
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        long monthlyGmv = orderMapper.sumTherapistCommissionBase(order.getTherapistId(), monthStart);
        CommissionTierRule tier = matchTier(order.getMerchantId(), monthlyGmv);
        if (tier == null) {
            throw new ParamException("抽佣档位规则未配置（commission_tier_rule 平台默认档缺失）");
        }
        // 平台佣金向下取整，余数归技师（29 §4.1 算法）
        long platformAmount = BigDecimal.valueOf(base)
                .multiply(tier.getPlatformRate())
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.FLOOR)
                .longValue();
        long therapistAmount = base - platformAmount;

        SplitRecord record = new SplitRecord();
        record.setOrderNo(order.getOrderNo());
        record.setPaidAmount(order.getPayAmount());
        record.setServiceAmount(base);
        record.setPlatformAmount(platformAmount);
        record.setPlatformRate(tier.getPlatformRate().intValue());
        record.setMerchantAmount(0L); // M1=0，企业商户分账 M2（05 §1.1 双模式）
        record.setTherapistAmount(therapistAmount);
        record.setTravelFeeShare(order.getTravelFee() == null ? 0L : order.getTravelFee()); // 出行费 100% 归技师
        record.setCouponSubsidyPlatform(0L); // M1 无券（02 v1.2 券 M3）
        record.setTierVersion(tier.getId());
        record.setIsSplitDone(SPLIT_PENDING_DONE);
        record.setRequestJson(writeJson(Map.of("monthlyGmv", monthlyGmv, "tierId", tier.getId(),
                "platformRate", tier.getPlatformRate().toPlainString())));
        return record;
    }

    /**
     * 档位匹配（29 §4.1：(min,max] 口径，NULL=无上限；商户级覆盖 scope=2 优先，平台默认 scope=1 兜底）。
     */
    private CommissionTierRule matchTier(Long merchantId, long monthlyGmv) {
        if (merchantId != null) {
            CommissionTierRule merchantTier = commissionTierRuleMapper.selectOne(
                    new LambdaQueryWrapper<CommissionTierRule>()
                            .eq(CommissionTierRule::getScopeType, 2)
                            .eq(CommissionTierRule::getMerchantId, merchantId)
                            .eq(CommissionTierRule::getStatus, 1)
                            .lt(CommissionTierRule::getTierMinGmv, monthlyGmv)
                            .and(w -> w.isNull(CommissionTierRule::getTierMaxGmv)
                                    .or().ge(CommissionTierRule::getTierMaxGmv, monthlyGmv))
                            .last("LIMIT 1"));
            if (merchantTier != null) {
                return merchantTier;
            }
        }
        return commissionTierRuleMapper.selectOne(new LambdaQueryWrapper<CommissionTierRule>()
                .eq(CommissionTierRule::getScopeType, 1)
                .eq(CommissionTierRule::getStatus, 1)
                .lt(CommissionTierRule::getTierMinGmv, monthlyGmv)
                .and(w -> w.isNull(CommissionTierRule::getTierMaxGmv)
                        .or().ge(CommissionTierRule::getTierMaxGmv, monthlyGmv))
                .last("LIMIT 1"));
    }

    private Order requireOrder(String orderNo) {
        Order order = orderMapper.findByNo(orderNo);
        if (order == null) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    private SplitRecord findRecord(String orderNo) {
        return splitRecordMapper.selectOne(new LambdaQueryWrapper<SplitRecord>()
                .eq(SplitRecord::getOrderNo, orderNo)
                .last("LIMIT 1"));
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("分账 JSON 序列化失败", e);
        }
    }
}
