/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端技师列表卡片（08 §2.3 GET /api/v1/user/therapist/list）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.math.BigDecimal;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * C 端技师列表卡片（08 §2.3 GET /api/v1/user/therapist/list）。
 *
 * <p>雪花 ID 统一以 String 传输（10 §2）；金额分制 String 出参（10 §1）；
 * tags 由 {@code therapist.skill}（逗号分隔）拆分；distance 来自 Redis GEO
 * 召回（无坐标时 null）；isFavorite 需登录态，未登录恒 false。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "C 端技师列表卡片")
public record TherapistListItemResp(
        @Schema(description = "技师 ID（String 传输）")
        String id,

        @Schema(description = "技师姓名")
        String name,

        @Schema(description = "头像 URL")
        String avatar,

        @Schema(description = "性别：1 男 / 2 女")
        Integer gender,

        @Schema(description = "综合评分（0-5）")
        BigDecimal rating,

        @Schema(description = "等级：1 新人 / 2 资深 / 3 专家 / 4 金牌")
        Integer level,

        @Schema(description = "距离（km）；无定位时 null")
        BigDecimal distance,

        @Schema(description = "标签列表（来自 skill 字段拆分）")
        List<String> tags,

        @Schema(description = "已绑定服务项目（前 3 条）")
        List<ServiceBrief> services,

        @Schema(description = "当前用户是否已收藏；未登录恒 false")
        boolean isFavorite
) {

    /**
     * 技师卡片内嵌服务摘要。
     *
     * @param serviceId 项目 ID（String 传输）
     * @param name      项目名称
     * @param duration  时长（分钟）
     * @param price     生效价格（分，String）
     */
    @Schema(description = "服务项目摘要")
    public record ServiceBrief(
            @Schema(description = "项目 ID（String 传输）")
            String serviceId,

            @Schema(description = "项目名称")
            String name,

            @Schema(description = "时长（分钟）")
            Integer duration,

            @Schema(description = "生效价格（分，String）")
            String price
    ) {
    }
}