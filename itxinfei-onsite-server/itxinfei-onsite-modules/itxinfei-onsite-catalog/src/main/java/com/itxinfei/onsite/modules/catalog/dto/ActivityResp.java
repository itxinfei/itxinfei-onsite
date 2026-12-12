/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端营销活动响应（08 §5.8 GET /api/v1/admin/activity/list）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 运营端营销活动响应（08 §5.8 GET /api/v1/admin/activity/list）。
 *
 * <p>字段投影自 07 §2.8 `marketing_activity` 表列；Long ID 出参 String（10 §2）。
 *
 * @param id        活动 ID
 * @param name      活动名称
 * @param type      活动类型
 * @param banner    Banner 图 URL
 * @param ruleJson  活动规则 JSON
 * @param startTime 开始时间
 * @param endTime   结束时间
 * @param status    状态
 * @param createdAt 创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ActivityResp(

        String id,

        String name,

        Integer type,

        String banner,

        String ruleJson,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,

        Integer status,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}
