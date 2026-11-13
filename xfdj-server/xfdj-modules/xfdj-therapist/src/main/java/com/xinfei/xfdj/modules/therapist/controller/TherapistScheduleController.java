package com.xinfei.xfdj.modules.therapist.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xinfei.xfdj.common.web.R;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleBatchUpdateReq;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleDayResp;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleRestReq;
import com.xinfei.xfdj.modules.therapist.service.TherapistScheduleService;
import com.xinfei.xfdj.modules.therapist.util.TherapistContext;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 技师排班接口（08 §3.6）。
 *
 * <p>M1 过渡：以请求头 X-Therapist-Id 标识身份（同入驻接口）。
 * batch-update 为按日覆盖语义；rest 为批量清空指定日期。
 *
 * @author xfdj
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/therapist/schedules")
@RequiredArgsConstructor
public class TherapistScheduleController {

    private final TherapistScheduleService scheduleService;

    /** 查询某日排班。 */
    @GetMapping
    public R<ScheduleDayResp> getSchedules(@RequestParam String date) {
        return R.ok(scheduleService.getSchedules(TherapistContext.requireTherapistId(), date));
    }

    /** 批量设置排班（按日覆盖）。 */
    @PostMapping("/batch-update")
    public R<Void> batchUpdate(@Valid @RequestBody ScheduleBatchUpdateReq req) {
        scheduleService.batchUpdate(TherapistContext.requireTherapistId(), req);
        return R.ok();
    }

    /** 设置休息（批量清空指定日期排班）。 */
    @PostMapping("/rest")
    public R<Void> rest(@Valid @RequestBody ScheduleRestReq req) {
        scheduleService.rest(TherapistContext.requireTherapistId(), req);
        return R.ok();
    }
}