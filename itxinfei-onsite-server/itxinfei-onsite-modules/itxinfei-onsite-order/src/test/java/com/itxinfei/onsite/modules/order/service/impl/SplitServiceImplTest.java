/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：T+1 分账服务单测（08 §5.12 / 29 §4-§5；M1 Mock 通道）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import tools.jackson.databind.ObjectMapper;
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
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * T+1 分账服务单测（08 §5.12 / 29 §4-§5；M1 Mock 通道恒成功）。
 *
 * <p>覆盖：幂等返回、状态前置校验、档位匹配（商户级优先/平台兜底/缺失）、
 * Mock 通道流水号复用与生成、splitStatus 投影、T+1 扫描与补偿扫描异常吞并。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class SplitServiceImplTest {

    private static final String ORDER_NO = "XF20261113001";
    private static final long OPERATOR = 9L;

    private OrderMapper orderMapper;
    private SplitRecordMapper splitRecordMapper;
    private CommissionTierRuleMapper commissionTierRuleMapper;
    private OrderStateMachine orderStateMachine;
    private ConfigService configService;
    private SplitServiceImpl service;

    /** MP Lambda 缓存初始化：纯单测不启动 Spring，LambdaWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, SplitRecord.class);
        TableInfoHelper.initTableInfo(assistant, CommissionTierRule.class);
    }

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        splitRecordMapper = mock(SplitRecordMapper.class);
        commissionTierRuleMapper = mock(CommissionTierRuleMapper.class);
        orderStateMachine = mock(OrderStateMachine.class);
        configService = mock(ConfigService.class);
        service = new SplitServiceImpl(orderMapper, splitRecordMapper, commissionTierRuleMapper,
                orderStateMachine, configService, new ObjectMapper());
    }

    /** 待分账订单：实付 10000 分、出行费 500 分 → 佣金基数 9500。 */
    private Order splitOrder(int status) {
        Order order = new Order();
        order.setId(7L);
        order.setOrderNo(ORDER_NO);
        order.setUserId(1L);
        order.setTherapistId(300L);
        order.setMerchantId(10L);
        order.setPayAmount(10_000L);
        order.setTravelFee(500L);
        order.setStatus(status);
        order.setCompleteTime(LocalDateTime.now().minusDays(2));
        return order;
    }

    private CommissionTierRule tier(Long id, String rate) {
        CommissionTierRule rule = new CommissionTierRule();
        rule.setId(id);
        rule.setScopeType(1);
        rule.setTierMinGmv(0L);
        rule.setTierMaxGmv(null);
        rule.setPlatformRate(new BigDecimal(rate));
        rule.setStatus(1);
        return rule;
    }

    /** 已存在分账记录（状态由用例指定）。 */
    private SplitRecord record(int isSplitDone) {
        SplitRecord r = new SplitRecord();
        r.setId(50L);
        r.setOrderNo(ORDER_NO);
        r.setPaidAmount(10_000L);
        r.setServiceAmount(9_500L);
        r.setPlatformAmount(4_750L);
        r.setPlatformRate(50);
        r.setMerchantAmount(0L);
        r.setTherapistAmount(4_750L);
        r.setTravelFeeShare(500L);
        r.setCouponSubsidyPlatform(0L);
        r.setIsSplitDone(isSplitDone);
        r.setSettleTime(LocalDateTime.now().minusHours(1));
        return r;
    }

    /** 让 buildRecord 正常产出（月累计 + 平台默认档）。 */
    private void stubBuildRecordDependencies() {
        when(orderMapper.sumTherapistCommissionBase(anyLong(), any())).thenReturn(1_000L);
        when(commissionTierRuleMapper.selectOne(any())).thenReturn(tier(3L, "50"));
    }

    // ==================== triggerSplit ====================

    @Test
    void triggerSplitRejectsMissingOrder() {
        when(orderMapper.findByNo("NOT_EXIST")).thenReturn(null);

        assertThatThrownBy(() -> service.triggerSplit("NOT_EXIST", "MANUAL", "k", OPERATOR))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
        verify(splitRecordMapper, never()).insert(any(SplitRecord.class));
    }

    @Test
    void triggerSplitReturnsLastResultWhenRecordSuccess() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        SplitRecord done = record(2);
        done.setChannelTxnId("TXN-OLD");
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(done);

        SplitTriggerResp resp = service.triggerSplit(ORDER_NO, "MANUAL", "idem", OPERATOR);

        assertThat(resp.status()).isEqualTo(OrderStatus.SPLIT_PENDING.getValue());
        assertThat(resp.channelSerialNo()).isEqualTo("TXN-OLD");
        assertThat(resp.splitAmount()).isEqualTo("9500");
        assertThat(resp.platformCommission()).isEqualTo("4750");
        verify(splitRecordMapper, never()).updateById(any(SplitRecord.class));
        verify(orderStateMachine, never()).fire(anyString(), any(), any(), anyLong(), any());
    }

    @Test
    void triggerSplitReturnsLastResultWhenOrderAlreadySplitDone() {
        Order order = splitOrder(OrderStatus.SPLIT_DONE.getValue());
        SplitRecord pending = record(0); // 记录非成功但订单已 13
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(pending);

        SplitTriggerResp resp = service.triggerSplit(ORDER_NO, "MANUAL", "idem", OPERATOR);

        assertThat(resp.status()).isEqualTo(OrderStatus.SPLIT_DONE.getValue());
        verify(orderStateMachine, never()).fire(anyString(), any(), any(), anyLong(), any());
    }

    @Test
    void triggerSplitRejectsSplitDoneWithoutRecord() {
        Order order = splitOrder(OrderStatus.SPLIT_DONE.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);

        assertThatThrownBy(() -> service.triggerSplit(ORDER_NO, "MANUAL", null, OPERATOR))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_STATUS_INVALID));
        verify(orderStateMachine, never()).fire(anyString(), any(), any(), anyLong(), any());
    }

    @Test
    void triggerSplitRejectsNonPendingStatus() {
        Order order = splitOrder(OrderStatus.COMPLETED.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);

        assertThatThrownBy(() -> service.triggerSplit(ORDER_NO, "MANUAL", null, OPERATOR))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_STATUS_INVALID));
        verify(splitRecordMapper, never()).insert(any(SplitRecord.class));
    }

    @Test
    void triggerSplitInsertsNewRecordAndFiresAdmin() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);
        when(orderMapper.sumTherapistCommissionBase(anyLong(), any())).thenReturn(1_000L);
        when(commissionTierRuleMapper.selectOne(any())).thenReturn(tier(3L, "50"));
        // insert 入参在 updateById 前会被同一实例改写，先拷贝快照再断言初始落库态
        AtomicReference<SplitRecord> insertedSnap = new AtomicReference<>();
        doAnswer(inv -> {
            insertedSnap.set(new ObjectMapper().convertValue(inv.getArgument(0), SplitRecord.class));
            return 1;
        }).when(splitRecordMapper).insert(any(SplitRecord.class));

        SplitTriggerResp resp = service.triggerSplit(ORDER_NO, "  ", "key-1", OPERATOR);

        verify(splitRecordMapper).insert(any(SplitRecord.class));
        SplitRecord r = insertedSnap.get();
        assertThat(r.getServiceAmount()).isEqualTo(9_500L);
        assertThat(r.getPlatformAmount()).isEqualTo(4_750L);
        assertThat(r.getTherapistAmount()).isEqualTo(4_750L);
        assertThat(r.getPlatformRate()).isEqualTo(50);
        assertThat(r.getMerchantAmount()).isZero();
        assertThat(r.getTravelFeeShare()).isEqualTo(500L);
        assertThat(r.getCouponSubsidyPlatform()).isZero();
        assertThat(r.getTierVersion()).isEqualTo(3L);
        assertThat(r.getIsSplitDone()).isEqualTo(0);
        assertThat(r.getRequestJson()).contains("monthlyGmv");

        verify(splitRecordMapper).updateById(any(SplitRecord.class));
        verify(orderStateMachine).fire(ORDER_NO, OrderEvent.SPLIT_SUCCESS,
                OperatorType.ADMIN, OPERATOR, "T+1 分账成功（MANUAL）");

        assertThat(resp.status()).isEqualTo(OrderStatus.SPLIT_DONE.getValue());
        assertThat(resp.splitAmount()).isEqualTo("9500");
        assertThat(resp.platformCommission()).isEqualTo("4750");
        assertThat(resp.channelSerialNo()).startsWith("SPLIT");
        assertThat(resp.splitTime()).isNotNull();
    }

    @Test
    void triggerSplitReusesExistingChannelTxnAndFiresSystem() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        SplitRecord existing = record(0);
        existing.setChannelTxnId("TXN-EXIST");
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(existing);
        when(orderMapper.sumTherapistCommissionBase(anyLong(), any())).thenReturn(1_000L);
        when(commissionTierRuleMapper.selectOne(any())).thenReturn(tier(3L, "50"));

        SplitTriggerResp resp = service.triggerSplit(ORDER_NO, "CRON", null, 0L);

        assertThat(resp.channelSerialNo()).isEqualTo("TXN-EXIST");
        ArgumentCaptor<SplitRecord> updated = ArgumentCaptor.forClass(SplitRecord.class);
        verify(splitRecordMapper).updateById(updated.capture());
        assertThat(updated.getValue().getChannelCode()).isEqualTo("MOCK");
        assertThat(updated.getValue().getChannelAccountId()).isEqualTo("MOCK-PLATFORM");
        assertThat(updated.getValue().getIsSplitDone()).isEqualTo(2);
        assertThat(updated.getValue().getResponseJson()).contains("CRON");
        verify(orderStateMachine).fire(ORDER_NO, OrderEvent.SPLIT_SUCCESS,
                OperatorType.SYSTEM, 0L, "T+1 分账成功（CRON）");
    }

    @Test
    void triggerSplitGeneratesSerialWhenExistingBlank() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        SplitRecord existing = record(0);
        existing.setChannelTxnId(" ");
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(existing);
        stubBuildRecordDependencies();

        SplitTriggerResp resp = service.triggerSplit(ORDER_NO, "MANUAL", null, OPERATOR);

        assertThat(resp.channelSerialNo()).startsWith("SPLIT").isNotEqualTo(" ");
        verify(splitRecordMapper).updateById(any(SplitRecord.class));
    }

    @Test
    void triggerSplitFailsWhenTierMissing() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        order.setMerchantId(null); // 仅走平台默认档查询
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);
        when(orderMapper.sumTherapistCommissionBase(anyLong(), any())).thenReturn(0L);
        when(commissionTierRuleMapper.selectOne(any())).thenReturn(null);

        assertThatThrownBy(() -> service.triggerSplit(ORDER_NO, "MANUAL", null, OPERATOR))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("抽佣档位规则未配置");
        verify(splitRecordMapper, never()).insert(any(SplitRecord.class));
    }

    @Test
    void triggerSplitPrefersMerchantTierOverPlatformDefault() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);
        when(orderMapper.sumTherapistCommissionBase(anyLong(), any())).thenReturn(1_000L);
        CommissionTierRule merchantTier = tier(9L, "45");
        merchantTier.setScopeType(2);
        merchantTier.setMerchantId(10L);
        CommissionTierRule platformTier = tier(3L, "50");
        when(commissionTierRuleMapper.selectOne(any())).thenReturn(merchantTier, platformTier);

        SplitTriggerResp resp = service.triggerSplit(ORDER_NO, "MANUAL", null, OPERATOR);

        assertThat(resp.platformCommission()).isEqualTo("4275"); // 9500 × 45% = 4275
        ArgumentCaptor<SplitRecord> inserted = ArgumentCaptor.forClass(SplitRecord.class);
        verify(splitRecordMapper).insert(inserted.capture());
        assertThat(inserted.getValue().getPlatformRate()).isEqualTo(45);
        assertThat(inserted.getValue().getTierVersion()).isEqualTo(9L);
    }

    @Test
    void triggerSplitFallsBackToPlatformTier() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);
        when(orderMapper.sumTherapistCommissionBase(anyLong(), any())).thenReturn(1_000L);
        when(commissionTierRuleMapper.selectOne(any())).thenReturn(null, tier(3L, "50"));

        SplitTriggerResp resp = service.triggerSplit(ORDER_NO, "MANUAL", null, OPERATOR);

        assertThat(resp.platformCommission()).isEqualTo("4750");
        ArgumentCaptor<SplitRecord> inserted = ArgumentCaptor.forClass(SplitRecord.class);
        verify(splitRecordMapper).insert(inserted.capture());
        assertThat(inserted.getValue().getPlatformRate()).isEqualTo(50);
    }

    // ==================== splitStatus ====================

    @Test
    void splitStatusWithoutRecordReturnsOrderFieldsOnly() {
        Order order = splitOrder(OrderStatus.PAY_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);

        SplitStatusResp resp = service.splitStatus(ORDER_NO);

        assertThat(resp.orderNo()).isEqualTo(ORDER_NO);
        assertThat(resp.status()).isEqualTo(OrderStatus.PAY_PENDING.getValue());
        assertThat(resp.paidAmount()).isEqualTo("10000");
        assertThat(resp.isSplitDone()).isNull();
        assertThat(resp.failureReason()).isNull();
    }

    @Test
    void splitStatusProjectsSuccessRecord() {
        Order order = splitOrder(OrderStatus.SPLIT_DONE.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(record(2));

        SplitStatusResp resp = service.splitStatus(ORDER_NO);

        assertThat(resp.isSplitDone()).isEqualTo(2);
        assertThat(resp.channelCode()).isNull();
        assertThat(resp.channelSerialNo()).isNull();
        assertThat(resp.splitAmount()).isEqualTo("9500");
        assertThat(resp.platformCommission()).isEqualTo("4750");
        assertThat(resp.platformRate()).isEqualTo(50);
        assertThat(resp.merchantAmount()).isEqualTo("0");
        assertThat(resp.therapistAmount()).isEqualTo("4750");
        assertThat(resp.travelFeeShare()).isEqualTo("500");
        assertThat(resp.couponSubsidyPlatform()).isEqualTo("0");
        assertThat(resp.settleTime()).isNotNull();
        assertThat(resp.failureReason()).isNull();
    }

    @Test
    void splitStatusReturnsFailureReasonWhenFailed() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(record(3));

        SplitStatusResp resp = service.splitStatus(ORDER_NO);

        assertThat(resp.isSplitDone()).isEqualTo(3);
        assertThat(resp.failureReason()).isNotBlank();
    }

    // ==================== settleTimeoutScan ====================

    @Test
    void settleTimeoutScanReturnsZeroWhenNoDueOrders() {
        when(configService.getInt("commission.settlement_hours_after_complete", 24)).thenReturn(24);
        when(orderMapper.selectList(any())).thenReturn(List.of());

        assertThat(service.settleTimeoutScan()).isZero();
        verify(orderStateMachine, never()).fire(anyString(), any(), any(), anyLong(), any());
    }

    @Test
    void settleTimeoutScanEntersPendingAndBuildsRecord() {
        Order order = splitOrder(OrderStatus.COMPLETED.getValue());
        when(configService.getInt("commission.settlement_hours_after_complete", 24)).thenReturn(24);
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(orderStateMachine.fire(anyString(), any(), any(), anyLong(), any())).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);
        stubBuildRecordDependencies();

        int count = service.settleTimeoutScan();

        assertThat(count).isEqualTo(1);
        verify(orderStateMachine).fire(ORDER_NO, OrderEvent.TRIGGER_SETTLE,
                OperatorType.SYSTEM, 0L, "T+1 无售后自动进入待分账");
        ArgumentCaptor<SplitRecord> inserted = ArgumentCaptor.forClass(SplitRecord.class);
        verify(splitRecordMapper).insert(inserted.capture());
        assertThat(inserted.getValue().getOrderNo()).isEqualTo(ORDER_NO);
    }

    @Test
    void settleTimeoutScanSkipsWhenRecordExists() {
        Order order = splitOrder(OrderStatus.COMPLETED.getValue());
        when(configService.getInt("commission.settlement_hours_after_complete", 24)).thenReturn(24);
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(orderStateMachine.fire(anyString(), any(), any(), anyLong(), any())).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(record(0));

        int count = service.settleTimeoutScan();

        assertThat(count).isEqualTo(1);
        verify(splitRecordMapper, never()).insert(any(SplitRecord.class));
    }

    @Test
    void settleTimeoutScanSwallowsBusinessException() {
        Order order = splitOrder(OrderStatus.COMPLETED.getValue());
        when(configService.getInt("commission.settlement_hours_after_complete", 24)).thenReturn(24);
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(orderStateMachine.fire(anyString(), any(), any(), anyLong(), any()))
                .thenThrow(new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID));

        assertThat(service.settleTimeoutScan()).isZero();
        verify(splitRecordMapper, never()).insert(any(SplitRecord.class));
    }

    // ==================== compensateSplitScan ====================

    @Test
    void compensateSplitScanTriggersPendingOrder() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);
        when(orderStateMachine.fire(anyString(), any(), any(), anyLong(), any())).thenReturn(order);
        stubBuildRecordDependencies();

        int count = service.compensateSplitScan();

        assertThat(count).isEqualTo(1);
        verify(orderStateMachine).fire(ORDER_NO, OrderEvent.SPLIT_SUCCESS,
                OperatorType.SYSTEM, 0L, "T+1 分账成功（CRON）");
    }

    @Test
    void compensateSplitScanSkipsFailedOrManualRecord() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(splitRecordMapper.selectOne(any())).thenReturn(record(3)); // 失败退避不自动重试

        assertThat(service.compensateSplitScan()).isZero();
        verify(orderMapper, never()).findByNo(anyString());
        verify(orderStateMachine, never()).fire(anyString(), any(), any(), anyLong(), any());
    }

    @Test
    void compensateSplitScanRetriesWhenRecordStateNull() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(record(0)); // 触发时幂等分支不命中
        when(orderStateMachine.fire(anyString(), any(), any(), anyLong(), any())).thenReturn(order);

        // record(0) 在 triggerSplit 内会走已有记录更新路径，需要 buildRecord 依赖未被调用
        int count = service.compensateSplitScan();

        assertThat(count).isEqualTo(1);
        verify(splitRecordMapper).updateById(any(SplitRecord.class));
    }

    @Test
    void compensateSplitScanSwallowsTriggerFailure() {
        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        when(orderMapper.selectList(any())).thenReturn(List.of(order));
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);
        stubBuildRecordDependencies();
        when(orderStateMachine.fire(anyString(), any(), any(), anyLong(), any()))
                .thenThrow(new BusinessException(OrderErrorCode.ORDER_STATUS_INVALID));

        assertThat(service.compensateSplitScan()).isZero();
    }

    @Test
    void triggerSplitWrapsJsonSerializationFailure() {
        ObjectMapper failingMapper = mock(ObjectMapper.class);
        when(failingMapper.writeValueAsString(any())).thenThrow(new RuntimeException("boom"));
        SplitServiceImpl svc = new SplitServiceImpl(orderMapper, splitRecordMapper,
                commissionTierRuleMapper, orderStateMachine, configService, failingMapper);

        Order order = splitOrder(OrderStatus.SPLIT_PENDING.getValue());
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);
        when(splitRecordMapper.selectOne(any())).thenReturn(null);
        stubBuildRecordDependencies();

        assertThatThrownBy(() -> svc.triggerSplit(ORDER_NO, "MANUAL", null, OPERATOR))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("JSON");
    }
}
