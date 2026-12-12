/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端评价列表项响应（08 §5.9 GET /api/v1/admin/review/list）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 运营端评价列表项响应（08 §5.9 GET /api/v1/admin/review/list）。
 *
 * <p>字段投影自 07 §2.7 `review` 表列；Long ID 出参 String（10 §2）。
 *
 * @param id             评价 ID
 * @param orderId        订单 ID
 * @param userId         评价用户 ID
 * @param therapistId    被评技师 ID
 * @param overallRating  总体评分 1-5
 * @param skillRating    技能评分
 * @param serviceRating  服务态度评分
 * @param punctualRating 准时评分
 * @param content        文字评价
 * @param images         图片列表 JSON
 * @param tags           标签
 * @param isAnonymous    是否匿名：0 否 / 1 是
 * @param reply          商户/技师回复
 * @param isVisible      是否可见：0 隐藏 / 1 可见
 * @param createdAt      创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminReviewResp(

        String id,

        String orderId,

        String userId,

        String therapistId,

        Integer overallRating,

        Integer skillRating,

        Integer serviceRating,

        Integer punctualRating,

        String content,

        String images,

        String tags,

        Integer isAnonymous,

        String reply,

        Integer isVisible,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}
