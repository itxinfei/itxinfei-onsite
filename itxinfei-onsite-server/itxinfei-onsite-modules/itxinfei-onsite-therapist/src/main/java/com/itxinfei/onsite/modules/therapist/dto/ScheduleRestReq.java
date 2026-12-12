/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：排班休息设置请求（08 §3.6 POST /api/v1/therapist/schedule/rest）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

/**
 * 排班休息设置请求（08 §3.6 POST /api/v1/therapist/schedule/rest）。
 *
 * <p>批量清空指定日期的排班（休假）。dates 中已过期的日期直接忽略，
 * 不抛 30023（休息对历史日无意义，幂等跳过）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ScheduleRestReq(
        @NotEmpty(message = "休息日期列表不能为空")
        @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "日期须为 yyyy-MM-dd")
        List<String> dates
) {
}