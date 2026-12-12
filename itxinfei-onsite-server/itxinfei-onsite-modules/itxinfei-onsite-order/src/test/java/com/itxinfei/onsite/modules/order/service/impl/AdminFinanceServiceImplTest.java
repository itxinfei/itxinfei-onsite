/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端财务管理单测（08 §5.7）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.AdminFinanceDashboardResp;
import com.itxinfei.onsite.modules.order.dto.AdminPaymentResp;
import com.itxinfei.onsite.modules.order.dto.AdminPlatformIncomeResp;
import com.itxinfei.onsite.modules.order.dto.AdminSplitResp;
import com.itxinfei.onsite.modules.order.entity.PayRecord;
import com.itxinfei.onsite.modules.order.entity.SplitRecord;
import com.itxinfei.onsite.modules.order.mapper.AdminFinanceStatMapper;
import com.itxinfei.onsite.modules.order.mapper.PayRecordMapper;
import com.itxinfei.onsite.modules.order.mapper.SplitRecordMapper;

/**
 * 运营端财务管理单测（08 §5.7）。
 *
 * <p>覆盖：dashboard 四项 KPI（金额分制 String）、payments 分页投影、
 * splits 分页投影、settlements 固定 isSplitDone=2、
 * platformIncome 按日聚合（BigDecimal/Long/Integer 混合类型转分制 String）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminFinanceServiceImplTest {

    private PayRecordMapper payRecordMapper;
    private SplitRecordMapper splitRecordMapper;
    private AdminFinanceStatMapper statMapper;
    private AdminFinanceServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, PayRecord.class);
        TableInfoHelper.initTableInfo(assistant, SplitRecord.class);
    }

    @BeforeEach
    void setUp() {
        payRecordMapper = mock(PayRecordMapper.class);
        splitRecordMapper = mock(SplitRecordMapper.class);
        statMapper = mock(AdminFinanceStatMapper.class);
        service = new AdminFinanceServiceImpl(payRecordMapper, splitRecordMapper, statMapper);
    }

    // ========== dashboard ==========

    @Test
    void dashboardReturnsKpisAsString() {
        when(statMapper.todayGmv()).thenReturn(123456L);
        when(statMapper.todayOrderCount()).thenReturn(10L);
        when(statMapper.pendingRefundCount()).thenReturn(3L);
        when(statMapper.totalPlatformIncome()).thenReturn(50000L);

        AdminFinanceDashboardResp resp = service.dashboard();

        assertThat(resp.gmv()).isEqualTo("123456");
        assertThat(resp.orderCount()).isEqualTo(10);
        assertThat(resp.pendingRefundCount()).isEqualTo(3);
        assertThat(resp.platformIncome()).isEqualTo("50000");
    }

    @Test
    void dashboardReturnsZeroWhenNoData() {
        when(statMapper.todayGmv()).thenReturn(0L);
        when(statMapper.todayOrderCount()).thenReturn(0L);
        when(statMapper.pendingRefundCount()).thenReturn(0L);
        when(statMapper.totalPlatformIncome()).thenReturn(0L);

        AdminFinanceDashboardResp resp = service.dashboard();

        assertThat(resp.gmv()).isEqualTo("0");
        assertThat(resp.platformIncome()).isEqualTo("0");
    }

    // ========== payments ==========

    @Test
    void paymentsMapsRecordToStringFields() {
        PayRecord record = new PayRecord();
        record.setId(1L);
        record.setPayNo("PAY20261114001");
        record.setOrderNo("ORD20261114001");
        record.setPayAmount(29900L);
        record.setPayType(1);
        record.setPayStatus(2);
        record.setThirdPayNo("wx-txn-001");
        record.setPaidAt(LocalDateTime.of(2026, 11, 14, 10, 0));
        record.setCreatedAt(LocalDateTime.of(2026, 11, 14, 9, 59));

        Page<PayRecord> page = new Page<>(1, 10);
        page.setRecords(List.of(record));
        page.setTotal(1);
        when(payRecordMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<AdminPaymentResp> result = service.payments(null, 1, 10);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
        AdminPaymentResp resp = result.getList().get(0);
        assertThat(resp.id()).isEqualTo("1");
        assertThat(resp.payAmount()).isEqualTo("29900");
        assertThat(resp.payNo()).isEqualTo("PAY20261114001");
        assertThat(resp.payStatus()).isEqualTo(2);
    }

    @Test
    void paymentsReturnsEmptyPage() {
        Page<PayRecord> page = new Page<>(1, 10);
        page.setRecords(List.of());
        page.setTotal(0);
        when(payRecordMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<AdminPaymentResp> result = service.payments(2, 1, 10);

        assertThat(result.getTotal()).isZero();
        assertThat(result.getList()).isEmpty();
    }

    // ========== splits / settlements ==========

    private SplitRecord sampleSplit() {
        SplitRecord s = new SplitRecord();
        s.setId(5L);
        s.setOrderNo("ORD20261114001");
        s.setPaidAmount(29900L);
        s.setServiceAmount(28900L);
        s.setPlatformAmount(14450L);
        s.setPlatformRate(50);
        s.setMerchantAmount(0L);
        s.setTherapistAmount(14450L);
        s.setTravelFeeShare(1000L);
        s.setChannelCode("WECHAT_PAY");
        s.setIsSplitDone(2);
        s.setCreatedAt(LocalDateTime.of(2026, 11, 14, 11, 0));
        return s;
    }

    @Test
    void splitsMapsRecordToStringFields() {
        Page<SplitRecord> page = new Page<>(1, 10);
        page.setRecords(List.of(sampleSplit()));
        page.setTotal(1);
        when(splitRecordMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<AdminSplitResp> result = service.splits(null, 1, 10);

        assertThat(result.getList()).hasSize(1);
        AdminSplitResp resp = result.getList().get(0);
        assertThat(resp.id()).isEqualTo("5");
        assertThat(resp.paidAmount()).isEqualTo("29900");
        assertThat(resp.platformAmount()).isEqualTo("14450");
        assertThat(resp.therapistAmount()).isEqualTo("14450");
        assertThat(resp.travelFeeShare()).isEqualTo("1000");
        assertThat(resp.isSplitDone()).isEqualTo(2);
    }

    @Test
    void settlementsQueriesSplitDoneRecords() {
        Page<SplitRecord> page = new Page<>(1, 20);
        page.setRecords(List.of(sampleSplit()));
        page.setTotal(1);
        when(splitRecordMapper.selectPage(any(), any())).thenReturn(page);

        PageResult<AdminSplitResp> result = service.settlements(1, 20);

        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).isSplitDone()).isEqualTo(2);
    }

    // ========== platformIncome ==========

    @Test
    void platformIncomeConvertsMixedTypesToString() {
        List<Map<String, Object>> rows = List.of(
                Map.of(
                        "stat_date", "2026-11-14",
                        "platform_amount", new BigDecimal("1500"),
                        "merchant_amount", 500L,
                        "therapist_amount", 300,
                        "order_count", 2L),
                Map.of(
                        "stat_date", "2026-11-13",
                        "platform_amount", 1200L,
                        "merchant_amount", new BigDecimal("400"),
                        "therapist_amount", 600,
                        "order_count", 1));
        when(statMapper.dailyIncome()).thenReturn(rows);

        List<AdminPlatformIncomeResp> result = service.platformIncome();

        assertThat(result).hasSize(2);
        AdminPlatformIncomeResp day1 = result.get(0);
        assertThat(day1.statDate()).isEqualTo("2026-11-14");
        assertThat(day1.platformAmount()).isEqualTo("1500");
        assertThat(day1.merchantAmount()).isEqualTo("500");
        assertThat(day1.therapistAmount()).isEqualTo("300");
        assertThat(day1.orderCount()).isEqualTo(2);

        AdminPlatformIncomeResp day2 = result.get(1);
        assertThat(day2.platformAmount()).isEqualTo("1200");
        assertThat(day2.orderCount()).isEqualTo(1);
    }

    @Test
    void platformIncomeHandlesNullAmountAsZero() {
        List<Map<String, Object>> rows = List.of(
                Map.of("stat_date", "2026-11-14", "order_count", 0L));
        when(statMapper.dailyIncome()).thenReturn(rows);

        List<AdminPlatformIncomeResp> result = service.platformIncome();

        assertThat(result.get(0).platformAmount()).isEqualTo("0");
        assertThat(result.get(0).merchantAmount()).isEqualTo("0");
        assertThat(result.get(0).therapistAmount()).isEqualTo("0");
        assertThat(result.get(0).orderCount()).isZero();
    }
}