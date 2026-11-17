/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：技师排班接口（08 §3.6）。
 */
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
import com.xinfei.xfdj.starter.satoken.TherapistContext;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 技师排班接口（08 §3.6）。
 *
 * <p>鉴权：全局拦截器对 {@code /api/v1/therapist/**} 做双主体登录态兜底（08 §3）；
 * 身份经 {@link TherapistContext} 从会话取。batch-update 为按日覆盖语义；rest 为批量清空指定日期。
 *
 * @author xfdj
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/therapist/schedule")
@RequiredArgsConstructor
public class TherapistScheduleController {

    private final TherapistScheduleService scheduleService;
    private final TherapistContext therapistContext;

    /** 查询某日排班。 */
    @GetMapping
    public R<ScheduleDayResp> getSchedules(@RequestParam String date) {
        return R.ok(scheduleService.getSchedules(therapistContext.requireTherapistId(), date));
    }

    /** 批量设置排班（按日覆盖）。 */
    @PostMapping("/batch-update")
    public R<Void> batchUpdate(@Valid @RequestBody ScheduleBatchUpdateReq req) {
        scheduleService.batchUpdate(therapistContext.requireTherapistId(), req);
        return R.ok();
    }

    /** 设置休息（批量清空指定日期排班）。 */
    @PostMapping("/rest")
    public R<Void> rest(@Valid @RequestBody ScheduleRestReq req) {
        scheduleService.rest(therapistContext.requireTherapistId(), req);
        return R.ok();
    }
}