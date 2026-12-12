/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端我的评价列表项（08 §3.8 GET /api/v1/therapist/reviews）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 技师端我的评价列表项（08 §3.8 GET /api/v1/therapist/reviews）。
 *
 * <p>PIPL 露出最小化（19 §3）：评价者昵称脱敏（姓+*），匿名评价显示"匿名用户"，
 * 不露评价者手机号/订单地址。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistReviewResp(
        /** 评价 ID。 */
        String reviewId,
        /** 评价者昵称（脱敏：姓+*；匿名显示"匿名用户"）。 */
        String userName,
        /** 总体评分。 */
        Integer overallRating,
        /** 评价正文。 */
        String content,
        /** 图片列表。 */
        List<String> images,
        /** 标签列表。 */
        List<String> tags,
        /** 商户/技师回复。 */
        String reply,
        /** 评价时间。 */
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}