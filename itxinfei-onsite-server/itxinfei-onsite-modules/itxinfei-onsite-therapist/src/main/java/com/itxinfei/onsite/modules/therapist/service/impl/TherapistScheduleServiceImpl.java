/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师排班领域服务实现（08 §3.6）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleBatchUpdateReq;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleDayResp;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleRestReq;
import com.itxinfei.onsite.modules.therapist.entity.TherapistSchedule;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistScheduleMapper;
import com.itxinfei.onsite.modules.therapist.service.TherapistScheduleService;

import lombok.RequiredArgsConstructor;

/**
 * 技师排班领域服务实现（08 §3.6）。
 *
 * <p>batch-update 为按日覆盖：先删当日全部时段再批量插入，
 * 由 uk_therapist_slot 唯一键兜底防并发重复。区间相交在应用层前置校验。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class TherapistScheduleServiceImpl implements TherapistScheduleService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    /** 区间查询上限（天）：一个月视图足够，防大区间拖库。 */
    private static final int MAX_RANGE_DAYS = 31;

    private final TherapistScheduleMapper scheduleMapper;

    @Override
    public ScheduleDayResp getSchedules(Long therapistId, String date) {
        LocalDate scheduleDate = parseDate(date, "date");
        List<TherapistSchedule> schedules = scheduleMapper.selectList(
                new LambdaQueryWrapper<TherapistSchedule>()
                        .eq(TherapistSchedule::getTherapistId, therapistId)
                        .eq(TherapistSchedule::getScheduleDate, scheduleDate)
                        .orderByAsc(TherapistSchedule::getTimeSlotStart));

        List<ScheduleDayResp.SlotResp> slots = schedules.stream()
                .map(s -> new ScheduleDayResp.SlotResp(
                        s.getTimeSlotStart().format(TIME_FMT),
                        s.getTimeSlotEnd().format(TIME_FMT),
                        s.getIsAvailable()))
                .toList();

        return new ScheduleDayResp(date, slots);
    }

    @Override
    public List<ScheduleDayResp> getScheduleRange(Long therapistId, String startDate, String endDate) {
        LocalDate start = parseDate(startDate, "startDate");
        LocalDate end = parseDate(endDate, "endDate");
        if (end.isBefore(start)) {
            throw new ParamException("endDate 不得早于 startDate");
        }
        if (ChronoUnit.DAYS.between(start, end) > MAX_RANGE_DAYS - 1) {
            throw new ParamException("排班查询区间不得超过 " + MAX_RANGE_DAYS + " 天");
        }

        List<TherapistSchedule> schedules = scheduleMapper.selectList(
                new LambdaQueryWrapper<TherapistSchedule>()
                        .eq(TherapistSchedule::getTherapistId, therapistId)
                        .between(TherapistSchedule::getScheduleDate, start, end)
                        .orderByAsc(TherapistSchedule::getScheduleDate)
                        .orderByAsc(TherapistSchedule::getTimeSlotStart));

        // 按日分组；区间内无排班的日期也要返回空日，前端周视图才能稳定渲染
        Map<LocalDate, List<ScheduleDayResp.SlotResp>> byDate = new LinkedHashMap<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            byDate.put(d, new ArrayList<>());
        }
        for (TherapistSchedule s : schedules) {
            List<ScheduleDayResp.SlotResp> slots = byDate.get(s.getScheduleDate());
            if (slots == null) {
                continue;
            }
            slots.add(new ScheduleDayResp.SlotResp(
                    s.getTimeSlotStart().format(TIME_FMT),
                    s.getTimeSlotEnd().format(TIME_FMT),
                    s.getIsAvailable()));
        }
        return byDate.entrySet().stream()
                .map(e -> new ScheduleDayResp(e.getKey().format(DATE_FMT), e.getValue()))
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdate(Long therapistId, ScheduleBatchUpdateReq req) {
        LocalDate scheduleDate = parseAndCheckFuture(req.date());

        // 校验时段合法性 + 区间两两不相交（排序后相邻比较）
        List<SlotRange> ranges = new ArrayList<>();
        for (ScheduleBatchUpdateReq.SlotReq slot : req.slots()) {
            int startMin = toMinutes(slot.start());
            int endMin = toMinutes(slot.end());
            if (endMin <= startMin) {
                throw new ParamException("时段结束时间必须晚于开始时间：" + slot.start() + "-" + slot.end());
            }
            ranges.add(new SlotRange(startMin, endMin, slot.available()));
        }
        ranges.sort(Comparator.comparingInt(SlotRange::startMin));
        for (int i = 1; i < ranges.size(); i++) {
            if (ranges.get(i).startMin() < ranges.get(i - 1).endMin()) {
                throw new ParamException("排班时段存在重叠，请检查后重新提交");
            }
        }

        // 按日覆盖：先删后插
        scheduleMapper.delete(new LambdaQueryWrapper<TherapistSchedule>()
                .eq(TherapistSchedule::getTherapistId, therapistId)
                .eq(TherapistSchedule::getScheduleDate, scheduleDate));

        for (SlotRange range : ranges) {
            TherapistSchedule schedule = new TherapistSchedule();
            schedule.setTherapistId(therapistId);
            schedule.setScheduleDate(scheduleDate);
            schedule.setTimeSlotStart(LocalTime.of(range.startMin() / 60, range.startMin() % 60));
            schedule.setTimeSlotEnd(LocalTime.of(range.endMin() / 60, range.endMin() % 60));
            schedule.setIsAvailable(range.available());
            scheduleMapper.insert(schedule);
        }
    }

    /**
     * 排班时段内部表示（分钟数 + 可约标记），排序用。
     */
    private record SlotRange(int startMin, int endMin, int available) {
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rest(Long therapistId, ScheduleRestReq req) {
        // 过期日期幂等跳过（休息对历史日无意义）
        List<LocalDate> validDates = req.dates().stream()
                .map(d -> LocalDate.parse(d, DATE_FMT))
                .filter(d -> !d.isBefore(LocalDate.now()))
                .toList();
        if (validDates.isEmpty()) {
            return;
        }
        scheduleMapper.delete(new LambdaQueryWrapper<TherapistSchedule>()
                .eq(TherapistSchedule::getTherapistId, therapistId)
                .in(TherapistSchedule::getScheduleDate, validDates));
    }

    private LocalDate parseAndCheckFuture(String date) {
        LocalDate scheduleDate = parseDate(date, "date");
        if (scheduleDate.isBefore(LocalDate.now())) {
            throw new BusinessException(TherapistErrorCode.SCHEDULE_DATE_EXPIRED);
        }
        return scheduleDate;
    }

    /** 解析 yyyy-MM-dd；非法格式统一 10002（与 batch-update 同口径）。 */
    private LocalDate parseDate(String date, String field) {
        try {
            return LocalDate.parse(date, DATE_FMT);
        } catch (Exception e) {
            throw new ParamException(field + " 日期格式非法，须为 yyyy-MM-dd");
        }
    }

    private int toMinutes(String hhmm) {
        try {
            LocalTime time = LocalTime.parse(hhmm, TIME_FMT);
            return time.getHour() * 60 + time.getMinute();
        } catch (Exception e) {
            throw new ParamException("时间格式非法，须为 HH:mm：" + hhmm);
        }
    }
}