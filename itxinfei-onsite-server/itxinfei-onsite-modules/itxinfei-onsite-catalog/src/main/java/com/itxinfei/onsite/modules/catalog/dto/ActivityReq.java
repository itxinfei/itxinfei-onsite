/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端营销活动创建/修改请求（08 §5.8 activity/create、PUT/{id}）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 运营端营销活动创建/修改请求（08 §5.8 activity/create、PUT/{id}）。
 *
 * <p>字段投影自 07 §2.8 `marketing_activity` 可写列；PUT 采用全量覆盖语义。
 * rule_json 以 String 承载（M1 简化，同 MarketingActivity 实体惯例）。
 *
 * @param name      活动名称
 * @param type      活动类型：1 秒杀 / 2 直降 / 3 邀请有礼 / 4 新人礼包 / 5 拼团
 * @param banner    Banner 图 URL
 * @param ruleJson  活动规则 JSON
 * @param startTime 开始时间
 * @param endTime   结束时间
 * @param status    状态：0 待生效 / 1 进行中 / 2 已结束 / 3 暂停
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ActivityReq(

        @NotBlank(message = "活动名称不能为空") String name,

        @NotNull(message = "活动类型不能为空") Integer type,

        String banner,

        @NotBlank(message = "活动规则不能为空") String ruleJson,

        @NotNull(message = "开始时间不能为空") LocalDateTime startTime,

        @NotNull(message = "结束时间不能为空") LocalDateTime endTime,

        @NotNull(message = "状态不能为空") Integer status
) {
}
