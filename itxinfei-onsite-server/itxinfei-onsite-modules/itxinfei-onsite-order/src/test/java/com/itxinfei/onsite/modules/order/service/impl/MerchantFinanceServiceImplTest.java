/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端财务对账服务单测（08 §4.6）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.modules.order.dto.MerchantFinanceEntryResp;
import com.itxinfei.onsite.modules.order.dto.MerchantFinanceSummaryResp;
import com.itxinfei.onsite.modules.order.dto.MerchantIncomeTrendResp;
import com.itxinfei.onsite.modules.order.dto.MerchantSettlementResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderItem;
import com.itxinfei.onsite.modules.order.entity.SplitRecord;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.mapper.OrderItemMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.SplitRecordMapper;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 商户端财务对账服务单测（08 §4.6）。
 *
 * <p>覆盖：经营总览、结算单投影（分账状态/服务名回填/订单缺失）、收支流水
 * （收入/退款符号与时间兜底）、收入趋势聚合数值化。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class MerchantFinanceServiceImplTest {

    private static final Long MERCHANT_ID = 10L;

    private OrderMapper orderMapper;
    private OrderItemMapper orderItemMapper;
    private SplitRecordMapper splitRecordMapper;
    private MerchantFinanceServiceImpl service;

    /** MP Lambda 缓存初始化。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, OrderItem.class);
        TableInfoHelper.initTableInfo(assistant, SplitRecord.class);
    }

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        orderItemMapper = mock(OrderItemMapper.class);
        splitRecordMapper = mock(SplitRecordMapper.class);
        service = new MerchantFinanceServiceImpl(orderMapper, orderItemMapper, splitRecordMapper);
    }

    private Order order(Long id, String orderNo, int status, Long payAmount) {
        Order o = new Order();
        o.setId(id);
        o.setOrderNo(orderNo);
        o.setStatus(status);
        o.setPayAmount(payAmount);
        o.setMerchantId(MERCHANT_ID);
        o.setCreatedAt(LocalDateTime.now().minusDays(1));
        return o;
    }

    // ==================== summary ====================

    @Test
    void summaryProjectsAllAggregates() {
        when(orderMapper.sumMerchantCompletedPayAmount(any(), any())).thenReturn(1_000L, 2_000L);
        when(orderMapper.sumMerchantAllCompletedPayAmount(MERCHANT_ID)).thenReturn(5_000L);
        when(orderMapper.countMerchantCompleted(any(), any())).thenReturn(2L, 3L);
        when(orderMapper.sumMerchantPendingSettle(MERCHANT_ID)).thenReturn(500L);
        when(splitRecordMapper.sumMerchantSettledAmount(MERCHANT_ID)).thenReturn(800L);

        MerchantFinanceSummaryResp resp = service.summary(MERCHANT_ID);

        assertThat(resp.todayIncome()).isEqualTo("1000");
        assertThat(resp.monthIncome()).isEqualTo("2000");
        assertThat(resp.totalIncome()).isEqualTo("5000");
        assertThat(resp.todayOrders()).isEqualTo(2L);
        assertThat(resp.monthOrders()).isEqualTo(3L);
        assertThat(resp.pendingSettle()).isEqualTo("500");
        assertThat(resp.settledAmount()).isEqualTo("800");
    }

    // ==================== settlements ====================

    @Test
    void settlementsReturnsEmptyWhenNoOrders() {
        when(orderMapper.selectList(any())).thenReturn(List.of());

        assertThat(service.settlements(MERCHANT_ID)).isEmpty();
    }

    @Test
    void settlementsReturnsEmptyWhenNoSplitRecords() {
        when(orderMapper.selectList(any())).thenReturn(List.of(order(1L, "XF001", 7, 10_000L)));
        when(splitRecordMapper.selectList(any())).thenReturn(List.of());

        assertThat(service.settlements(MERCHANT_ID)).isEmpty();
    }

    @Test
    void settlementsProjectsSplitRecordsWithServiceName() {
        Order done = order(1L, "XF001", 7, 10_000L);
        Order other = order(2L, "XF002", 7, 20_000L);
        when(orderMapper.selectList(any())).thenReturn(List.of(done, other));

        SplitRecord settled = new SplitRecord();
        settled.setId(90L);
        settled.setOrderNo("XF001");
        settled.setPaidAmount(10_000L);
        settled.setPlatformAmount(2_000L);
        settled.setMerchantAmount(8_000L);
        settled.setIsSplitDone(2);
        settled.setSettleTime(LocalDateTime.now());
        SplitRecord pending = new SplitRecord();
        pending.setId(91L);
        pending.setOrderNo("XF002");
        pending.setPaidAmount(20_000L);
        pending.setPlatformAmount(4_000L);
        pending.setMerchantAmount(null); // 空值归零
        pending.setIsSplitDone(0);
        when(splitRecordMapper.selectList(any())).thenReturn(List.of(settled, pending));

        OrderItem item = new OrderItem();
        item.setOrderId(1L);
        item.setServiceName("全身推拿");
        when(orderItemMapper.selectList(any())).thenReturn(List.of(item));

        List<MerchantSettlementResp> list = service.settlements(MERCHANT_ID);

        assertThat(list).hasSize(2);
        MerchantSettlementResp first = list.get(0);
        assertThat(first.settlementId()).isEqualTo("90");
        assertThat(first.orderNo()).isEqualTo("XF001");
        assertThat(first.serviceName()).isEqualTo("全身推拿");
        assertThat(first.payAmount()).isEqualTo("10000");
        assertThat(first.commission()).isEqualTo("2000");
        assertThat(first.merchantIncome()).isEqualTo("8000");
        assertThat(first.settleStatus()).isEqualTo(1);
        assertThat(first.settledAt()).isNotNull();

        MerchantSettlementResp second = list.get(1);
        assertThat(second.settleStatus()).isZero();
        assertThat(second.merchantIncome()).isEqualTo("0");
        assertThat(second.serviceName()).isNull(); // 未回填到明细
    }

    @Test
    void settlementsHandlesSplitWithoutMatchingOrder() {
        when(orderMapper.selectList(any())).thenReturn(List.of(order(1L, "XF001", 7, 10_000L)));

        SplitRecord orphan = new SplitRecord();
        orphan.setId(92L);
        orphan.setOrderNo("XF-NOT-IN-ORDER");
        orphan.setPaidAmount(1_000L);
        orphan.setPlatformAmount(200L);
        orphan.setMerchantAmount(800L);
        orphan.setIsSplitDone(2);
        when(splitRecordMapper.selectList(any())).thenReturn(List.of(orphan));
        when(orderItemMapper.selectList(any())).thenReturn(List.of());

        List<MerchantSettlementResp> list = service.settlements(MERCHANT_ID);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).serviceName()).isNull();
    }

    @Test
    void settlementsUsesFirstServiceNameWhenOrderItemsDuplicate() {
        when(orderMapper.selectList(any())).thenReturn(List.of(order(1L, "XF001", 7, 10_000L)));

        SplitRecord split = new SplitRecord();
        split.setId(93L);
        split.setOrderNo("XF001");
        split.setPaidAmount(10_000L);
        split.setPlatformAmount(2_000L);
        split.setMerchantAmount(8_000L);
        split.setIsSplitDone(2);
        when(splitRecordMapper.selectList(any())).thenReturn(List.of(split));

        OrderItem first = new OrderItem();
        first.setOrderId(1L);
        first.setServiceName("首条明细");
        OrderItem second = new OrderItem();
        second.setOrderId(1L);
        second.setServiceName("次条明细");
        when(orderItemMapper.selectList(any())).thenReturn(List.of(first, second));

        List<MerchantSettlementResp> list = service.settlements(MERCHANT_ID);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).serviceName()).isEqualTo("首条明细");
    }

    // ==================== entries ====================

    @Test
    void entriesProjectsIncomeAndRefundEntries() {
        Order refunded = order(1L, "XF001", OrderStatus.REFUNDED.getValue(), 5_000L);
        refunded.setCancelReason("服务争议");
        refunded.setUpdatedAt(LocalDateTime.now().minusHours(1));

        Order completed = order(2L, "XF002", OrderStatus.COMPLETED.getValue(), 8_000L);
        completed.setCompleteTime(LocalDateTime.now().minusHours(2));

        Order pendingSplit = order(3L, "XF003", OrderStatus.SPLIT_PENDING.getValue(), null);
        pendingSplit.setUpdatedAt(null);

        when(orderMapper.selectList(any())).thenReturn(List.of(refunded, completed, pendingSplit));

        List<MerchantFinanceEntryResp> list = service.entries(MERCHANT_ID);

        assertThat(list).hasSize(3);

        MerchantFinanceEntryResp refund = list.get(0);
        assertThat(refund.type()).isEqualTo(3);
        assertThat(refund.typeLabel()).isEqualTo("退款");
        assertThat(refund.amount()).isEqualTo("-5000");
        assertThat(refund.remark()).isEqualTo("服务争议");
        assertThat(refund.createdAt()).isEqualTo(refunded.getUpdatedAt());

        MerchantFinanceEntryResp income = list.get(1);
        assertThat(income.type()).isEqualTo(1);
        assertThat(income.typeLabel()).isEqualTo("订单收入");
        assertThat(income.amount()).isEqualTo("8000");
        assertThat(income.remark()).isNull();
        assertThat(income.createdAt()).isEqualTo(completed.getCompleteTime());

        MerchantFinanceEntryResp nullAmount = list.get(2);
        assertThat(nullAmount.amount()).isEqualTo("0");
        assertThat(nullAmount.createdAt()).isEqualTo(pendingSplit.getCreatedAt()); // updatedAt 为空回退
    }

    // ==================== incomeTrend ====================

    @Test
    void incomeTrendDefaultsToSevenDaysAndMapsNumbers() {
        when(orderMapper.dailyMerchantIncome(any(), any())).thenReturn(List.of(
                Map.of("stat_date", "2026-11-01", "income", 1_000L, "order_count", 2),
                Map.of("stat_date", "2026-11-02", "income", new BigDecimal("2500"), "order_count", 3L)));

        List<MerchantIncomeTrendResp> list = service.incomeTrend(MERCHANT_ID, null);

        assertThat(list).hasSize(2);
        assertThat(list.get(0).date()).isEqualTo("2026-11-01");
        assertThat(list.get(0).income()).isEqualTo("1000");
        assertThat(list.get(0).orders()).isEqualTo(2L);
        assertThat(list.get(1).income()).isEqualTo("2500");
        assertThat(list.get(1).orders()).isEqualTo(3L);
    }

    @Test
    void incomeTrendCapsDaysAtNinetyAndHandlesNonNumericCells() {
        Map<String, Object> row = new HashMap<>();
        row.put("stat_date", "2026-11-03");
        row.put("income", null);
        row.put("order_count", "x");
        when(orderMapper.dailyMerchantIncome(any(), any())).thenReturn(List.of(row));

        List<MerchantIncomeTrendResp> list = service.incomeTrend(MERCHANT_ID, 365);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).income()).isEqualTo("0");
        assertThat(list.get(0).orders()).isEqualTo(0L);
    }
}
