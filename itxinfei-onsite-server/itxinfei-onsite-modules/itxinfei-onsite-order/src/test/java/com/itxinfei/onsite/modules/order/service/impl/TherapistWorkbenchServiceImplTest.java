/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师工作台单测（08 §3.3）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.order.dto.WorkbenchResp;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.error.DispatchErrorCode;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;

/**
 * 技师工作台单测（08 §3.3）。
 *
 * <p>覆盖：getWorkbench 技师不存在 → 30005、正常聚合统计
 * （今日单量/今日收入/进行中/本月单量/本月收入/评分）、monthOrders null 兜底 0。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class TherapistWorkbenchServiceImplTest {

    private static final Long THERAPIST_A = 300L;

    private OrderMapper orderMapper;
    private TherapistApi therapistApi;
    private TherapistWorkbenchServiceImpl service;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        therapistApi = mock(TherapistApi.class);
        service = new TherapistWorkbenchServiceImpl(orderMapper, therapistApi);
    }

    private TherapistDTO sampleTherapist() {
        TherapistDTO t = new TherapistDTO();
        t.setId(THERAPIST_A);
        t.setName("王师傅");
        t.setMonthOrders(25);
        t.setGradeScore(new BigDecimal("4.80"));
        return t;
    }

    @Test
    void getWorkbenchRejectsMissingTherapist() {
        when(therapistApi.getById(THERAPIST_A)).thenReturn(null);
        assertThatThrownBy(() -> service.getWorkbench(THERAPIST_A))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(DispatchErrorCode.THERAPIST_NOT_FOUND));
    }

    @Test
    void getWorkbenchReturnsAggregatedStats() {
        when(therapistApi.getById(THERAPIST_A)).thenReturn(sampleTherapist());
        when(orderMapper.countCompleted(eq(THERAPIST_A), any())).thenReturn(3L);
        when(orderMapper.sumCompletedPayAmount(eq(THERAPIST_A), any())).thenReturn(89700L);
        when(orderMapper.countPending(THERAPIST_A)).thenReturn(2L);

        WorkbenchResp resp = service.getWorkbench(THERAPIST_A);

        assertThat(resp.todayOrders()).isEqualTo(3);
        assertThat(resp.todayIncome()).isEqualTo("89700");
        assertThat(resp.pendingOrders()).isEqualTo(2);
        assertThat(resp.monthOrders()).isEqualTo(25);
        assertThat(resp.monthIncome()).isEqualTo("89700");
        assertThat(resp.rating()).isEqualByComparingTo("4.80");
        assertThat(resp.notifications()).isEmpty();
    }

    @Test
    void getWorkbenchDefaultsNullMonthOrdersToZero() {
        TherapistDTO t = sampleTherapist();
        t.setMonthOrders(null);
        when(therapistApi.getById(THERAPIST_A)).thenReturn(t);
        when(orderMapper.countCompleted(eq(THERAPIST_A), any())).thenReturn(0L);
        when(orderMapper.sumCompletedPayAmount(eq(THERAPIST_A), any())).thenReturn(0L);
        when(orderMapper.countPending(THERAPIST_A)).thenReturn(0L);

        WorkbenchResp resp = service.getWorkbench(THERAPIST_A);

        assertThat(resp.monthOrders()).isZero();
        assertThat(resp.todayIncome()).isEqualTo("0");
        assertThat(resp.monthIncome()).isEqualTo("0");
    }

    @Test
    void getWorkbenchCallsCountersWithTimeBoundaries() {
        when(therapistApi.getById(THERAPIST_A)).thenReturn(sampleTherapist());
        when(orderMapper.countCompleted(eq(THERAPIST_A), any())).thenReturn(1L);
        when(orderMapper.sumCompletedPayAmount(eq(THERAPIST_A), any())).thenReturn(100L);
        when(orderMapper.countPending(THERAPIST_A)).thenReturn(0L);

        service.getWorkbench(THERAPIST_A);

        // countCompleted 1 次（今日），sumCompletedPayAmount 2 次（今日+本月），countPending 1 次
        verify(orderMapper).countCompleted(eq(THERAPIST_A), any());
        verify(orderMapper, org.mockito.Mockito.times(2))
                .sumCompletedPayAmount(eq(THERAPIST_A), any());
        verify(orderMapper).countPending(THERAPIST_A);
    }
}