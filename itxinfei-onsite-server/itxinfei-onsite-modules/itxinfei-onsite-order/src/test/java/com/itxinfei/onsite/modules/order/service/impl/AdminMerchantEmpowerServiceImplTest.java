/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户赋能数据服务单测（08 §5.29 G19，M1 只读聚合）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;
import com.itxinfei.onsite.modules.merchant.api.MerchantApi;
import com.itxinfei.onsite.modules.merchant.api.dto.MerchantDTO;
import com.itxinfei.onsite.modules.order.dto.BusinessReportResp;
import com.itxinfei.onsite.modules.order.dto.CustomerRetentionResp;
import com.itxinfei.onsite.modules.order.dto.MerchantScheduleConfigResp;
import com.itxinfei.onsite.modules.order.dto.PricingSuggestReq;
import com.itxinfei.onsite.modules.order.dto.PricingSuggestResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderTrack;
import com.itxinfei.onsite.modules.order.entity.Review;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderTrackMapper;
import com.itxinfei.onsite.modules.order.mapper.ReviewMapper;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 运营端商户赋能数据服务单测（08 §5.29 G19，M1 只读聚合）。
 *
 * <p>覆盖四组接口：排班/绩效、老客流失、定价建议、经营报告；含空态、上限截断、
 * 周期归一化与比率分支。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminMerchantEmpowerServiceImplTest {

    private static final Long MERCHANT_ID = 10L;
    private static final Long TECH_A = 300L;
    private static final Long TECH_B = 301L;

    private OrderMapper orderMapper;
    private OrderTrackMapper orderTrackMapper;
    private ReviewMapper reviewMapper;
    private CatalogApi catalogApi;
    private TherapistApi therapistApi;
    private MerchantApi merchantApi;
    private AdminMerchantEmpowerServiceImpl service;

    /** MP Lambda 缓存初始化。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, OrderTrack.class);
        TableInfoHelper.initTableInfo(assistant, Review.class);
    }

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        orderTrackMapper = mock(OrderTrackMapper.class);
        reviewMapper = mock(ReviewMapper.class);
        catalogApi = mock(CatalogApi.class);
        therapistApi = mock(TherapistApi.class);
        merchantApi = mock(MerchantApi.class);
        service = new AdminMerchantEmpowerServiceImpl(orderMapper, orderTrackMapper,
                reviewMapper, catalogApi, therapistApi, merchantApi);
    }

    // ==================== 构造器 ====================

    private MerchantDTO merchant(Integer cityId) {
        MerchantDTO m = new MerchantDTO();
        m.setId(MERCHANT_ID);
        m.setCityId(cityId);
        return m;
    }

    private Order order(Long id, Long technicianId, int status) {
        Order o = new Order();
        o.setId(id);
        o.setMerchantId(MERCHANT_ID);
        o.setTherapistId(technicianId);
        o.setStatus(status);
        o.setCreatedAt(LocalDateTime.now().minusDays(1));
        return o;
    }

    private Order retentionOrder(Long userId, String orderNo, LocalDateTime payTime) {
        Order o = new Order();
        o.setId(userId);
        o.setMerchantId(MERCHANT_ID);
        o.setUserId(userId);
        o.setOrderNo(orderNo);
        o.setPayTime(payTime);
        o.setCreatedAt(payTime == null ? LocalDateTime.now() : payTime);
        return o;
    }

    private OrderTrack track(Long orderId, int eventType, LocalDateTime createdAt) {
        OrderTrack t = new OrderTrack();
        t.setId(orderId);
        t.setOrderId(orderId);
        t.setEventType(eventType);
        t.setCreatedAt(createdAt);
        return t;
    }

    private Review review(Long therapistId, Integer rating, LocalDateTime createdAt) {
        Review r = new Review();
        r.setId(therapistId);
        r.setTherapistId(therapistId);
        r.setOverallRating(rating);
        r.setCreatedAt(createdAt);
        return r;
    }

    private ServiceItemDTO serviceItem(Long id, String name, Long price) {
        ServiceItemDTO item = new ServiceItemDTO();
        item.setId(id);
        item.setName(name);
        item.setPrice(price);
        return item;
    }

    private TherapistDTO therapist(Long id, String name) {
        TherapistDTO t = new TherapistDTO();
        t.setId(id);
        t.setName(name);
        return t;
    }

    // ==================== scheduleConfig ====================

    @Test
    void scheduleConfigRejectsMissingMerchant() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.scheduleConfig(MERCHANT_ID, "month"))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("商户不存在");
    }

    @Test
    void scheduleConfigProjectsTechnicianPerformance() {
        LocalDateTime now = LocalDateTime.now();
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(
                List.of(order(1L, TECH_A, OrderStatus.COMPLETED.getValue()),
                        order(2L, TECH_B, OrderStatus.COMPLETED.getValue())),
                List.of(periodOrder(1L, TECH_A, now.plusHours(1)),
                        periodOrder(2L, TECH_A, now.plusHours(2)),
                        periodOrder(3L, TECH_B, null)));
        when(orderTrackMapper.selectList(any())).thenReturn(List.of(
                track(1L, 2, now.plusHours(1).minusMinutes(10)),
                track(2L, 2, now.plusHours(2).minusMinutes(20))));
        when(reviewMapper.selectList(any())).thenReturn(List.of(
                review(TECH_A, 5, now), review(TECH_A, 1, now), review(TECH_B, null, now)));
        when(therapistApi.getById(TECH_A)).thenReturn(therapist(TECH_A, "王技师"));
        when(therapistApi.getById(TECH_B)).thenReturn(null);

        MerchantScheduleConfigResp resp = service.scheduleConfig(MERCHANT_ID, "week");

        assertThat(resp.period()).isEqualTo("week");
        assertThat(resp.totalTechnicians()).isEqualTo(2);
        assertThat(resp.activeTechnicians()).isEqualTo(2);
        assertThat(resp.attendanceRate()).isEqualByComparingTo("1.0000");
        assertThat(resp.technicians()).hasSize(2);

        // 完成单降序：TECH_A(2 单) 在前
        var first = resp.technicians().get(0);
        assertThat(first.therapistId()).isEqualTo(String.valueOf(TECH_A));
        assertThat(first.therapistName()).isEqualTo("王技师");
        assertThat(first.completedOrders()).isEqualTo(2);
        assertThat(first.avgRating()).isEqualByComparingTo("3.00");
        assertThat(first.onTimeRate()).isEqualByComparingTo("1.0000");
        assertThat(first.complaintRate()).isEqualByComparingTo("0.5000");

        var second = resp.technicians().get(1);
        assertThat(second.therapistId()).isEqualTo(String.valueOf(TECH_B));
        assertThat(second.therapistName()).isNull();
        assertThat(second.completedOrders()).isEqualTo(1);
        assertThat(second.onTimeRate()).isNull(); // 无可判准时的预约单
        assertThat(second.complaintRate()).isEqualByComparingTo("0.0000");
    }

    private Order periodOrder(Long id, Long technicianId, LocalDateTime appointTime) {
        Order o = order(id, technicianId, OrderStatus.COMPLETED.getValue());
        o.setAppointTime(appointTime);
        o.setCompleteTime(LocalDateTime.now());
        return o;
    }

    @Test
    void scheduleConfigLateArrivalNotCountedOnTime() {
        LocalDateTime now = LocalDateTime.now();
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(List.of(),
                List.of(periodOrder(1L, TECH_A, now.plusHours(1))));
        when(orderTrackMapper.selectList(any()))
                .thenReturn(List.of(track(1L, 2, now.plusHours(1).plusMinutes(5)))); // 迟到

        MerchantScheduleConfigResp resp = service.scheduleConfig(MERCHANT_ID, "day");

        assertThat(resp.period()).isEqualTo("day");
        assertThat(resp.technicians().get(0).onTimeRate()).isEqualByComparingTo("0.0000");
    }

    @Test
    void scheduleConfigNormalizesPeriodValues() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(List.of());

        assertThat(service.scheduleConfig(MERCHANT_ID, null).period()).isEqualTo("month");
        assertThat(service.scheduleConfig(MERCHANT_ID, "day").period()).isEqualTo("day");
        assertThat(service.scheduleConfig(MERCHANT_ID, "week").period()).isEqualTo("week");
        assertThat(service.scheduleConfig(MERCHANT_ID, "quarter").period()).isEqualTo("month");
    }

    @Test
    void scheduleConfigSkipsDetailQueriesWhenNoPeriodOrders() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(
                List.of(order(1L, TECH_A, OrderStatus.COMPLETED.getValue())), List.of());

        MerchantScheduleConfigResp resp = service.scheduleConfig(MERCHANT_ID, "month");

        assertThat(resp.totalTechnicians()).isEqualTo(1);
        assertThat(resp.activeTechnicians()).isZero();
        assertThat(resp.attendanceRate()).isEqualByComparingTo("0.0000");
        assertThat(resp.technicians()).isEmpty();
        verify(orderTrackMapper, never()).selectList(any());
        verify(reviewMapper, never()).selectList(any());
    }

    @Test
    void scheduleConfigFiltersNullTechnicianId() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(
                List.of(order(1L, TECH_A, OrderStatus.COMPLETED.getValue())),
                List.of(order(2L, null, OrderStatus.COMPLETED.getValue())));
        when(orderTrackMapper.selectList(any())).thenReturn(List.of());

        MerchantScheduleConfigResp resp = service.scheduleConfig(MERCHANT_ID, "month");

        assertThat(resp.technicians()).isEmpty();
        assertThat(resp.attendanceRate()).isEqualByComparingTo("0.0000");
        verify(reviewMapper, never()).selectList(any());
    }

    @Test
    void scheduleConfigCapsTechnicianListAtFifty() {
        List<Order> many = new ArrayList<>();
        for (long i = 1; i <= 51; i++) {
            many.add(periodOrder(i, 1_000L + i, null));
        }
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(List.of(), many);

        MerchantScheduleConfigResp resp = service.scheduleConfig(MERCHANT_ID, "month");

        assertThat(resp.technicians()).hasSize(50);
        assertThat(resp.attendanceRate()).isNull();
    }

    @Test
    void scheduleConfigEmptyResultHasNullAttendance() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(List.of());

        MerchantScheduleConfigResp resp = service.scheduleConfig(MERCHANT_ID, "month");

        assertThat(resp.totalTechnicians()).isZero();
        assertThat(resp.activeTechnicians()).isZero();
        assertThat(resp.attendanceRate()).isNull();
        assertThat(resp.technicians()).isEmpty();
    }

    // ==================== customerRetention ====================

    @Test
    void customerRetentionRejectsMissingMerchant() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.customerRetention(MERCHANT_ID))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("商户不存在");
    }

    @Test
    void customerRetentionComputesBaseLatestPayAndChurnRisk() {
        LocalDateTime now = LocalDateTime.now();
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(List.of(
                retentionOrder(1L, "X1", now.minusDays(10)),   // 老客活跃
                retentionOrder(2L, "X2", now.minusDays(45)),   // 流失风险
                retentionOrder(3L, "X3", now.minusDays(100)),  // 超出基数窗口
                retentionOrder(4L, "X4a", now.minusDays(60)),
                retentionOrder(4L, "X4b", now.minusDays(20)),  // 同客取最近支付
                retentionOrder(null, "X5", now.minusDays(10)), // userId 为空跳过
                retentionOrder(6L, "X6", null)));              // payTime 为空跳过

        CustomerRetentionResp resp = service.customerRetention(MERCHANT_ID);

        assertThat(resp.existingCustomerCount()).isEqualTo(3); // 1/2/4
        assertThat(resp.churnRiskCount()).isEqualTo(1);
        assertThat(resp.details()).hasSize(1);
        assertThat(resp.details().get(0).userId()).isEqualTo("2");
        assertThat(resp.details().get(0).lastOrderNo()).isEqualTo("X2");
        assertThat(resp.details().get(0).daysSinceLastOrder()).isEqualTo(45);
        assertThat(resp.recallRoi()).isNull();
        assertThat(resp.churnRate90d()).isEqualByComparingTo("0.3333");
    }

    @Test
    void customerRetentionReturnsZeroWhenNoPaidOrders() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(List.of());

        CustomerRetentionResp resp = service.customerRetention(MERCHANT_ID);

        assertThat(resp.existingCustomerCount()).isZero();
        assertThat(resp.churnRiskCount()).isZero();
        assertThat(resp.churnRate90d()).isEqualByComparingTo("0.0000");
        assertThat(resp.details()).isEmpty();
        assertThat(resp.recallRoi()).isNull();
    }

    @Test
    void customerRetentionSortsDescAndCapsDetailsAtHundred() {
        LocalDateTime now = LocalDateTime.now();
        List<Order> orders = new ArrayList<>();
        for (int i = 0; i < 101; i++) {
            orders.add(retentionOrder((long) (i + 1), "X" + i, now.minusDays(35 + i / 2)));
        }
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(orders);

        CustomerRetentionResp resp = service.customerRetention(MERCHANT_ID);

        assertThat(resp.existingCustomerCount()).isEqualTo(101);
        assertThat(resp.churnRiskCount()).isEqualTo(100); // 明细截断上限
        assertThat(resp.details()).hasSize(100);
        assertThat(resp.details().get(0).daysSinceLastOrder())
                .isEqualTo(resp.details().get(1).daysSinceLastOrder() + 1);
        assertThat(resp.churnRate90d()).isEqualByComparingTo("0.9901"); // 100/101
    }

    // ==================== pricingSuggest ====================

    @Test
    void pricingSuggestRejectsMissingMerchant() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.pricingSuggest(MERCHANT_ID, null))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("商户不存在");
    }

    @Test
    void pricingSuggestComputesCityAverageBandAndSupplyDemand() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(catalogApi.listOnSale(any(), any(), anyInt())).thenReturn(
                List.of(serviceItem(100L, "全城A", 10_000L), serviceItem(101L, "全城B", 20_000L)),
                List.of(serviceItem(1L, "商户A", 12_000L), serviceItem(2L, "商户B", null)));
        when(orderMapper.selectList(any())).thenReturn(List.of(order(1L, TECH_A, 7)));
        when(reviewMapper.selectList(any())).thenReturn(List.of(
                review(TECH_A, 4, LocalDateTime.now()), review(TECH_A, 5, LocalDateTime.now()),
                review(TECH_A, null, LocalDateTime.now())));
        when(therapistApi.listIdsByCity(11)).thenReturn(List.of(1L, 2L, 3L));
        when(orderMapper.selectCount(any())).thenReturn(2L);

        PricingSuggestResp resp = service.pricingSuggest(MERCHANT_ID, null);

        assertThat(resp.merchantId()).isEqualTo(String.valueOf(MERCHANT_ID));
        assertThat(resp.cityId()).isEqualTo("11");
        assertThat(resp.cityAvgPriceFen()).isEqualTo("15000");
        assertThat(resp.merchantRating()).isEqualByComparingTo("4.50");
        assertThat(resp.supplyDemandRatio()).isEqualByComparingTo("1.50");
        assertThat(resp.items()).hasSize(2);
        assertThat(resp.items().get(0).currentPriceFen()).isEqualTo("12000");
        assertThat(resp.items().get(0).suggestedMinFen()).isEqualTo("13500");
        assertThat(resp.items().get(0).suggestedMaxFen()).isEqualTo("16500");
        assertThat(resp.items().get(1).currentPriceFen()).isNull();
        assertThat(resp.items().get(1).suggestedMinFen()).isEqualTo("13500");
    }

    @Test
    void pricingSuggestFiltersByServiceId() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(catalogApi.listOnSale(any(), any(), anyInt())).thenReturn(List.of(),
                List.of(serviceItem(1L, "商户A", 12_000L), serviceItem(2L, "商户B", 15_000L)));
        when(orderMapper.selectList(any())).thenReturn(List.of());
        when(therapistApi.listIdsByCity(11)).thenReturn(List.of());
        when(orderMapper.selectCount(any())).thenReturn(0L);

        PricingSuggestResp resp = service.pricingSuggest(MERCHANT_ID, new PricingSuggestReq(2L));

        assertThat(resp.items()).hasSize(1);
        assertThat(resp.items().get(0).serviceId()).isEqualTo("2");
    }

    @Test
    void pricingSuggestRejectsUnknownServiceId() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(catalogApi.listOnSale(any(), any(), anyInt())).thenReturn(List.of(),
                List.of(serviceItem(1L, "商户A", 12_000L)));

        assertThatThrownBy(() -> service.pricingSuggest(MERCHANT_ID, new PricingSuggestReq(999L)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("服务项不存在或已下架");
    }

    @Test
    void pricingSuggestHandlesEmptyCityTechsAndNullCounters() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(null));
        when(catalogApi.listOnSale(any(), any(), anyInt())).thenReturn(List.of(),
                List.of(serviceItem(1L, "商户A", 5_000L)));
        when(orderMapper.selectList(any())).thenReturn(List.of());
        when(therapistApi.listIdsByCity(null)).thenReturn(null);
        when(orderMapper.selectCount(any())).thenReturn(null);

        PricingSuggestResp resp = service.pricingSuggest(MERCHANT_ID, null);

        assertThat(resp.cityId()).isNull();
        assertThat(resp.cityAvgPriceFen()).isEqualTo("0");
        assertThat(resp.merchantRating()).isEqualByComparingTo("0.00");
        assertThat(resp.supplyDemandRatio()).isEqualByComparingTo("0.00");
        assertThat(resp.items()).hasSize(1);
        assertThat(resp.items().get(0).suggestedMinFen()).isNull();
        assertThat(resp.items().get(0).suggestedMaxFen()).isNull();
    }

    // ==================== businessReport ====================

    @Test
    void businessReportRejectsMissingMerchant() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.businessReport(MERCHANT_ID, 30))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("商户不存在");
    }

    @Test
    void businessReportComputesGmvComplaintRateAndTrend() {
        LocalDateTime now = LocalDateTime.now();
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        Order paidA = new Order();
        paidA.setPayAmount(10_000L);
        Order paidB = new Order();
        paidB.setPayAmount(20_000L);
        when(orderMapper.selectList(any())).thenReturn(List.of(paidA, paidB),
                List.of(order(1L, TECH_A, 7), order(2L, TECH_B, 7), order(3L, null, 7)));
        when(reviewMapper.selectList(any())).thenReturn(List.of(
                review(TECH_A, 5, now.minusDays(1)),
                review(TECH_A, 1, now.minusDays(1)),
                review(TECH_B, null, now.minusDays(1)),       // 无评分跳过
                review(TECH_B, 3, null),                      // 无时间跳过
                review(TECH_B, 3, now.minusDays(2))));

        BusinessReportResp resp = service.businessReport(MERCHANT_ID, null);

        assertThat(resp.days()).isEqualTo(30);
        assertThat(resp.gmvFen()).isEqualTo("30000");
        assertThat(resp.orderCount()).isEqualTo(3);
        assertThat(resp.avgOrderValueFen()).isEqualTo("10000");
        assertThat(resp.complaintRate()).isEqualByComparingTo("0.3333"); // 低分 1/有效评分 3
        assertThat(resp.avgRating()).isEqualByComparingTo("3.00");
        assertThat(resp.ratingTrend()).hasSize(2);
        assertThat(resp.ratingTrend().get(0).date()).isEqualTo(now.minusDays(2).toLocalDate().toString());
        assertThat(resp.ratingTrend().get(0).reviewCount()).isEqualTo(1);
        assertThat(resp.ratingTrend().get(1).date()).isEqualTo(now.minusDays(1).toLocalDate().toString());
        assertThat(resp.ratingTrend().get(1).reviewCount()).isEqualTo(2);
    }

    @Test
    void businessReportNormalizesDaysWindow() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(List.of());

        assertThat(service.businessReport(MERCHANT_ID, null).days()).isEqualTo(30);
        assertThat(service.businessReport(MERCHANT_ID, 0).days()).isEqualTo(30);
        assertThat(service.businessReport(MERCHANT_ID, -5).days()).isEqualTo(30);
        assertThat(service.businessReport(MERCHANT_ID, 365).days()).isEqualTo(90);
        assertThat(service.businessReport(MERCHANT_ID, 10).days()).isEqualTo(10);
    }

    @Test
    void businessReportHandlesEmptyData() {
        when(merchantApi.getById(MERCHANT_ID)).thenReturn(merchant(11));
        when(orderMapper.selectList(any())).thenReturn(List.of());

        BusinessReportResp resp = service.businessReport(MERCHANT_ID, 30);

        assertThat(resp.gmvFen()).isEqualTo("0");
        assertThat(resp.orderCount()).isZero();
        assertThat(resp.avgOrderValueFen()).isEqualTo("0");
        assertThat(resp.complaintRate()).isEqualByComparingTo("0.0000");
        assertThat(resp.avgRating()).isEqualByComparingTo("0.00");
        assertThat(resp.ratingTrend()).isEmpty();
        verify(reviewMapper, never()).selectList(any());
    }
}
