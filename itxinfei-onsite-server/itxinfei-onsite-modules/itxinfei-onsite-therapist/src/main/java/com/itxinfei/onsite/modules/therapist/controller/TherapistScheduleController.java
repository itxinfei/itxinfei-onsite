/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师排班接口（08 §3.6）。
 */
package com.itxinfei.onsite.modules.therapist.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleBatchUpdateReq;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleDayResp;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleRestReq;
import com.itxinfei.onsite.modules.therapist.service.TherapistScheduleService;
import com.itxinfei.onsite.starter.satoken.TherapistContext;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 技师排班接口（08 §3.6）。
 *
 * <p>鉴权：全局拦截器对 {@code /api/v1/therapist/**} 做双主体登录态兜底（08 §3）；
 * 身份经 {@link TherapistContext} 从会话取。batch-update 为按日覆盖语义；rest 为批量清空指定日期。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/therapist/schedule")
@RequiredArgsConstructor
public class TherapistScheduleController {

    private final TherapistScheduleService scheduleService;
    private final TherapistContext therapistContext;

    /**
     * 查询排班（08 §3.6 GET /schedule）。
     *
     * <p>两种入参：{@code date} 单日；或 {@code startDate + endDate} 区间（≤31 天，周视图用）。
     * 出参统一为「每日排班数组」，单日查询返回长度为 1 的数组，前端只需一套渲染逻辑。
     */
    @GetMapping
    public R<List<ScheduleDayResp>> getSchedules(
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        long therapistId = therapistContext.requireTherapistId();
        if (date != null && !date.isBlank()) {
            return R.ok(List.of(scheduleService.getSchedules(therapistId, date)));
        }
        if (startDate == null || startDate.isBlank() || endDate == null || endDate.isBlank()) {
            throw new ParamException("请传 date，或同时传 startDate 与 endDate");
        }
        return R.ok(scheduleService.getScheduleRange(therapistId, startDate, endDate));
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