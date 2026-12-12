/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：排班批量设置请求（08 §3.6 POST /api/v1/therapist/schedule/batch-update）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * 排班批量设置请求（08 §3.6 POST /api/v1/therapist/schedule/batch-update）。
 *
 * <p>语义为「按日覆盖」：以 date 为维度全量替换当日 slots，
 * 上传空数组等效于清空当日排班。Service 层校验：
 * ①date 不得早于今天（30023）；②slots 内部区间两两不相交（10002）；
 * ③start < end 且步长对齐 30 分钟（10002）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ScheduleBatchUpdateReq(
        @NotBlank(message = "排班日期不能为空")
        @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "排班日期须为 yyyy-MM-dd")
        String date,

        @NotEmpty(message = "时段列表不能为空（清空排班请传空数组并使用 rest 接口）")
        @Valid
        List<SlotReq> slots
) {

    /**
     * 单个时段。
     *
     * @param start     开始时间 HH:mm
     * @param end       结束时间 HH:mm
     * @param available 是否可约：1 可约 / 0 占用
     */
    public record SlotReq(
            @NotBlank(message = "开始时间不能为空")
            @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "开始时间须为 HH:mm")
            String start,

            @NotBlank(message = "结束时间不能为空")
            @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "结束时间须为 HH:mm")
            String end,

            @NotNull(message = "可约标记不能为空")
            Integer available
    ) {
    }
}