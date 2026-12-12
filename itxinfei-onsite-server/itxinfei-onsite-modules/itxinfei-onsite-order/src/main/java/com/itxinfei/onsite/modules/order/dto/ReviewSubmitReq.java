/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：提交评价请求（08 §2.8 `POST /api/v1/user/review/submit`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 提交评价请求（08 §2.8 `POST /api/v1/user/review/submit`）。
 *
 * @param orderId        订单 ID
 * @param overallRating  总体评分 1-5
 * @param skillRating    技能评分 1-5（可选）
 * @param serviceRating  服务态度评分 1-5（可选）
 * @param punctualRating 准时评分 1-5（可选）
 * @param content        文字评价
 * @param images         图片 URL 列表
 * @param tags           标签列表
 * @param isAnonymous    是否匿名
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ReviewSubmitReq(

        @NotNull Long orderId,

        @NotNull @Min(1) @Max(5) Integer overallRating,

        @Min(1) @Max(5) Integer skillRating,

        @Min(1) @Max(5) Integer serviceRating,

        @Min(1) @Max(5) Integer punctualRating,

        @Size(max = 1024) String content,

        List<String> images,

        @Size(max = 10) List<String> tags,

        Boolean isAnonymous
) {
}