/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端技师详情（08 §2.3 GET /api/v1/user/therapist/{id}）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.math.BigDecimal;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * C 端技师详情（08 §2.3 GET /api/v1/user/therapist/{id}）。
 *
 * <p>M1 范围：仅返回 therapist 表自身字段 + 认证徽章布尔化；
 * G11 扩展（good_review_rate / repurchase_rate / qualification_badges[] /
 * service_promises[] / album_photos[] / video_intro）为 M2 范围（45 矩阵 G11 行）。
 * 评价列表聚合需 order 域反向输出（therapist 不依赖 order，避免循环），
 * M1 不含，M2 以聚合层/BFF 解决——注释留痕。
 *
 * <p>PIPL 露出最小化：mobile / idCardNo 不出参（19 §数据分级），
 * 联系走虚拟号隐私通话（08 §2.5 privacy-call）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "C 端技师详情")
public record TherapistDetailResp(
        @Schema(description = "技师 ID（String 传输）")
        String id,

        @Schema(description = "技师姓名")
        String name,

        @Schema(description = "头像 URL")
        String avatar,

        @Schema(description = "性别：1 男 / 2 女")
        Integer gender,

        @Schema(description = "出生年份")
        Integer birthYear,

        @Schema(description = "个人简介")
        String intro,

        @Schema(description = "标签列表（来自 skill 字段拆分）")
        List<String> tags,

        @Schema(description = "从业年限")
        Integer workYears,

        @Schema(description = "等级：1 新人 / 2 资深 / 3 专家 / 4 金牌")
        Integer level,

        @Schema(description = "综合评分（0-5）")
        BigDecimal rating,

        @Schema(description = "评价数")
        Integer ratingCount,

        @Schema(description = "累计接单数")
        Integer totalOrders,

        @Schema(description = "本月接单数")
        Integer monthOrders,

        @Schema(description = "运行态：0 离线 / 1 空闲 / 2 服务中 / 3 忙碌")
        Integer onlineStatus,

        @Schema(description = "人脸认证：true 已认证")
        boolean authFace,

        @Schema(description = "健康证认证：true 已认证")
        boolean authHealth,

        @Schema(description = "技能证认证：true 已认证")
        boolean authSkill,

        @Schema(description = "当前用户是否已收藏；未登录恒 false")
        boolean isFavorite
) {
}