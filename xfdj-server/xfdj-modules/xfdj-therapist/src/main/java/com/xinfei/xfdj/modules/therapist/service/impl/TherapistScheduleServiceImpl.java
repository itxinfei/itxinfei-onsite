/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：技师排班领域服务实现（08 §3.6）。
 */
package com.xinfei.xfdj.modules.therapist.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.common.error.ParamException;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleBatchUpdateReq;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleDayResp;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleRestReq;
import com.xinfei.xfdj.modules.therapist.entity.TherapistSchedule;
import com.xinfei.xfdj.modules.therapist.error.TherapistErrorCode;
import com.xinfei.xfdj.modules.therapist.mapper.TherapistScheduleMapper;
import com.xinfei.xfdj.modules.therapist.service.TherapistScheduleService;

import lombok.RequiredArgsConstructor;

/**
 * 技师排班领域服务实现（08 §3.6）。
 *
 * <p>batch-update 为按日覆盖：先删当日全部时段再批量插入，
 * 由 uk_therapist_slot 唯一键兜底防并发重复。区间相交在应用层前置校验。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class TherapistScheduleServiceImpl implements TherapistScheduleService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final TherapistScheduleMapper scheduleMapper;

    @Override
    public ScheduleDayResp getSchedules(Long therapistId, String date) {
        LocalDate scheduleDate = LocalDate.parse(date, DATE_FMT);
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
        LocalDate scheduleDate;
        try {
            scheduleDate = LocalDate.parse(date, DATE_FMT);
        } catch (Exception e) {
            throw new ParamException("排班日期格式非法，须为 yyyy-MM-dd");
        }
        if (scheduleDate.isBefore(LocalDate.now())) {
            throw new BusinessException(TherapistErrorCode.SCHEDULE_DATE_EXPIRED);
        }
        return scheduleDate;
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