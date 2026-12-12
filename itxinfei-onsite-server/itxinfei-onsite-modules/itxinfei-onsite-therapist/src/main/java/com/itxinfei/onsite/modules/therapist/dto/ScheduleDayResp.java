/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：排班查询响应（08 §3.6 GET /api/v1/therapist/schedule?date=）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 排班查询响应（08 §3.6 GET /api/v1/therapist/schedule?date=）。
 *
 * <p>返回某日全部时段，按 time_slot_start 升序。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "排班查询响应")
public record ScheduleDayResp(
        @Schema(description = "排班日期 yyyy-MM-dd")
        String date,

        @Schema(description = "时段列表")
        List<SlotResp> slots
) {

    /**
     * 时段条目。
     *
     * @param start     开始时间 HH:mm
     * @param end       结束时间 HH:mm
     * @param available 是否可约：1 可约 / 0 占用
     */
    @Schema(description = "时段条目")
    public record SlotResp(
            @Schema(description = "开始时间 HH:mm")
            String start,

            @Schema(description = "结束时间 HH:mm")
            String end,

            @Schema(description = "是否可约：1 可约 / 0 占用")
            Integer available
    ) {
    }
}