/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师排班单测（08 §3.6）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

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
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleBatchUpdateReq;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleBatchUpdateReq.SlotReq;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleDayResp;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleRestReq;
import com.itxinfei.onsite.modules.therapist.entity.TherapistSchedule;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistScheduleMapper;

/**
 * 技师排班单测（08 §3.6）。
 *
 * <p>覆盖：排班查询、按日覆盖（先删后插）、日期过期校验（30023）、
 * 时段结束早于开始校验、时段重叠校验、休息日期过滤。
 *
 * @author itxinfei-onsite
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

    /** 指定日期的排班时段（区间查询用）。 */
    private TherapistSchedule slotOn(String date, String start, String end, int available) {
        TherapistSchedule s = new TherapistSchedule();
        s.setTherapistId(THERAPIST_A);
        s.setScheduleDate(LocalDate.parse(date));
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

    // --- getScheduleRange（08 §3.6 区间查询，周视图） ---

    @Test
    void getScheduleRangeReturnsDailySlotsWithEmptyDays() {
        // 区间 12-29~12-31 三天，仅 29 与 31 有排班，30 为空日
        when(scheduleMapper.selectList(any())).thenReturn(List.of(
                slotOn("2099-12-29", "09:00", "10:00", 1),
                slotOn("2099-12-31", "14:00", "15:00", 1)));

        List<ScheduleDayResp> days = service.getScheduleRange(THERAPIST_A, "2099-12-29", "2099-12-31");

        assertThat(days).hasSize(3);
        assertThat(days.get(0).date()).isEqualTo("2099-12-29");
        assertThat(days.get(0).slots()).hasSize(1);
        // 空日补齐：12-30 无排班，仍返回空 slots 供前端稳定渲染
        assertThat(days.get(1).date()).isEqualTo("2099-12-30");
        assertThat(days.get(1).slots()).isEmpty();
        assertThat(days.get(2).date()).isEqualTo("2099-12-31");
        assertThat(days.get(2).slots()).hasSize(1);
    }

    @Test
    void getScheduleRangeRejectsEndBeforeStart() {
        assertThatThrownBy(() -> service.getScheduleRange(THERAPIST_A, "2099-12-31", "2099-12-29"))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("endDate 不得早于");
        verify(scheduleMapper, never()).selectList(any());
    }

    @Test
    void getScheduleRangeRejectsOverlongRange() {
        // 2099-11-01~2099-12-31 = 61 天，超过 31 天上限
        assertThatThrownBy(() -> service.getScheduleRange(THERAPIST_A, "2099-11-01", "2099-12-31"))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("31 天");
        verify(scheduleMapper, never()).selectList(any());
    }

    @Test
    void getScheduleRangeRejectsInvalidDateFormat() {
        assertThatThrownBy(() -> service.getScheduleRange(THERAPIST_A, "2099/12/31", "2099-12-31"))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("格式非法");
        verify(scheduleMapper, never()).selectList(any());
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