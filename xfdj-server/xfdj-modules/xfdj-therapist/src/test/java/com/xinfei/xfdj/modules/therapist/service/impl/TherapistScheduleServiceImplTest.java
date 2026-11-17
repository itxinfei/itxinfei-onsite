/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：技师排班单测（08 §3.6）。
 */
package com.xinfei.xfdj.modules.therapist.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.common.error.ParamException;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleBatchUpdateReq;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleBatchUpdateReq.SlotReq;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleDayResp;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleRestReq;
import com.xinfei.xfdj.modules.therapist.entity.TherapistSchedule;
import com.xinfei.xfdj.modules.therapist.error.TherapistErrorCode;
import com.xinfei.xfdj.modules.therapist.mapper.TherapistScheduleMapper;

/**
 * 技师排班单测（08 §3.6）。
 *
 * <p>覆盖：排班查询、按日覆盖（先删后插）、日期过期校验（30023）、
 * 时段结束早于开始校验、时段重叠校验、休息日期过滤。
 *
 * @author xfdj
 * @since 1.0.0
 */
class TherapistScheduleServiceImplTest {

    private static final Long THERAPIST_A = 300L;
    private static final String FUTURE_DATE = "2099-12-31";

    private TherapistScheduleMapper scheduleMapper;
    private TherapistScheduleServiceImpl service;

    @BeforeEach
    void setUp() {
        scheduleMapper = mock(TherapistScheduleMapper.class);
        service = new TherapistScheduleServiceImpl(scheduleMapper);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, TherapistSchedule.class);
    }

    private TherapistSchedule slot(String start, String end, int available) {
        TherapistSchedule s = new TherapistSchedule();
        s.setTherapistId(THERAPIST_A);
        s.setScheduleDate(LocalDate.parse(FUTURE_DATE));
        s.setTimeSlotStart(LocalTime.parse(start));
        s.setTimeSlotEnd(LocalTime.parse(end));
        s.setIsAvailable(available);
        return s;
    }

    // --- getSchedules ---

    @Test
    void getSchedulesReturnsSlotsAscByStart() {
        when(scheduleMapper.selectList(any())).thenReturn(List.of(
                slot("09:00", "10:00", 1),
                slot("10:30", "11:30", 0)));

        ScheduleDayResp resp = service.getSchedules(THERAPIST_A, FUTURE_DATE);

        assertThat(resp.date()).isEqualTo(FUTURE_DATE);
        assertThat(resp.slots()).hasSize(2);
        assertThat(resp.slots().get(0)).satisfies(s -> {
            assertThat(s.start()).isEqualTo("09:00");
            assertThat(s.end()).isEqualTo("10:00");
            assertThat(s.available()).isEqualTo(1);
        });
        assertThat(resp.slots().get(1).start()).isEqualTo("10:30");
    }

    @Test
    void getSchedulesReturnsEmptyWhenNoData() {
        when(scheduleMapper.selectList(any())).thenReturn(List.of());

        ScheduleDayResp resp = service.getSchedules(THERAPIST_A, FUTURE_DATE);

        assertThat(resp.slots()).isEmpty();
    }

    // --- batchUpdate ---

    @Test
    void batchUpdateDeletesThenInserts() {
        service.batchUpdate(THERAPIST_A, new ScheduleBatchUpdateReq(
                FUTURE_DATE,
                List.of(new SlotReq("09:00", "10:00", 1),
                        new SlotReq("14:00", "15:00", 1))));

        // 按日覆盖：1 次 delete + 2 次 insert
        verify(scheduleMapper).delete(any());
        verify(scheduleMapper, times(2)).insert(any(TherapistSchedule.class));
    }

    @Test
    void batchUpdateAcceptsToday() {
        String today = LocalDate.now().toString();
        service.batchUpdate(THERAPIST_A, new ScheduleBatchUpdateReq(
                today,
                List.of(new SlotReq("09:00", "10:00", 1))));
        verify(scheduleMapper).delete(any());
        verify(scheduleMapper).insert(any(TherapistSchedule.class));
    }

    @Test
    void batchUpdateRejectsPastDate() {
        assertThatThrownBy(() -> service.batchUpdate(THERAPIST_A, new ScheduleBatchUpdateReq(
                "2020-01-01",
                List.of(new SlotReq("09:00", "10:00", 1)))))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.SCHEDULE_DATE_EXPIRED));
        verify(scheduleMapper, never()).delete(any());
    }

    @Test
    void batchUpdateRejectsInvalidDateFormat() {
        assertThatThrownBy(() -> service.batchUpdate(THERAPIST_A, new ScheduleBatchUpdateReq(
                "2099/12/31",
                List.of(new SlotReq("09:00", "10:00", 1)))))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("格式非法");
    }

    @Test
    void batchUpdateRejectsEndBeforeStart() {
        assertThatThrownBy(() -> service.batchUpdate(THERAPIST_A, new ScheduleBatchUpdateReq(
                FUTURE_DATE,
                List.of(new SlotReq("10:00", "09:00", 1)))))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("结束时间");
        verify(scheduleMapper, never()).delete(any());
    }

    @Test
    void batchUpdateRejectsOverlappingSlots() {
        // 09:00-10:30 与 10:00-11:00 重叠
        assertThatThrownBy(() -> service.batchUpdate(THERAPIST_A, new ScheduleBatchUpdateReq(
                FUTURE_DATE,
                List.of(new SlotReq("09:00", "10:30", 1),
                        new SlotReq("10:00", "11:00", 1)))))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("重叠");
        verify(scheduleMapper, never()).delete(any());
    }

    @Test
    void batchUpdateAllowsAdjacentSlots() {
        // 09:00-10:00 与 10:00-11:00 相邻不重叠
        service.batchUpdate(THERAPIST_A, new ScheduleBatchUpdateReq(
                FUTURE_DATE,
                List.of(new SlotReq("10:00", "11:00", 1),
                        new SlotReq("09:00", "10:00", 1))));
        verify(scheduleMapper).delete(any());
        verify(scheduleMapper, times(2)).insert(any(TherapistSchedule.class));
    }

    // --- rest ---

    @Test
    void restDeletesOnlyFutureDates() {
        service.rest(THERAPIST_A, new ScheduleRestReq(
                List.of("2020-01-01", "2099-12-31")));

        // 过期日期被过滤，仅对有效日期执行 delete
        verify(scheduleMapper).delete(any());
    }

    @Test
    void restSkipsWhenAllDatesExpired() {
        service.rest(THERAPIST_A, new ScheduleRestReq(
                List.of("2020-01-01", "2021-01-01")));

        verify(scheduleMapper, never()).delete(any());
    }
}