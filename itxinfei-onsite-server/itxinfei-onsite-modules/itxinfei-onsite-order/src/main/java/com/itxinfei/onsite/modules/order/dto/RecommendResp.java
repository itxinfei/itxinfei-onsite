/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：首页推荐响应（08 §2.2 GET /api/v1/user/home/recommend）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 首页推荐响应（08 §2.2 GET /api/v1/user/home/recommend）。
 *
 * <p>M1 简化：therapists 按评分降序取前 N（推荐算法 M2 补）；
 * services 返回空数组（推荐项目+套餐卡 M2 扩展，36 §3.1 行 389）——注释留痕。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "首页推荐")
public record RecommendResp(
        @Schema(description = "推荐技师列表")
        List<RecommendTherapist> therapists,

        @Schema(description = "推荐项目列表（M2 扩展）")
        List<Object> services
) {

    /**
     * 推荐技师卡片。
     *
     * @param id     技师 ID（String 传输）
     * @param name   姓名
     * @param avatar 头像
     * @param rating 评分
     * @param tags   标签
     */
    @Schema(description = "推荐技师卡片")
    public record RecommendTherapist(
            @Schema(description = "技师 ID（String 传输）")
            String id,

            @Schema(description = "姓名")
            String name,

            @Schema(description = "头像 URL")
            String avatar,

            @Schema(description = "综合评分")
            BigDecimal rating,

            @Schema(description = "标签列表")
            List<String> tags
    ) {
    }
}