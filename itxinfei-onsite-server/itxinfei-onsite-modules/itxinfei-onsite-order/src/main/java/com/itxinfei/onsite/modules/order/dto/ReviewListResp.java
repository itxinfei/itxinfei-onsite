/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：我的评价列表项（08 §2.8 `GET /api/v1/user/review/list`）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 我的评价列表项（08 §2.8 `GET /api/v1/user/review/list`）。
 *
 * <p>ID 转 String（AGENTS §3.8 / 10 §1）；匿名评价昵称/头像脱敏为"匿名用户"。
 *
 * @param reviewId       评价 ID
 * @param orderId        订单 ID
 * @param therapistId    技师 ID
 * @param therapistName  技师姓名（匿名时仍展示技师名，隐藏的是评价者身份）
 * @param overallRating  总体评分
 * @param skillRating    技能评分
 * @param serviceRating  服务态度
 * @param punctualRating 准时评分
 * @param content        评价正文
 * @param images         图片列表
 * @param tags           标签列表
 * @param isAnonymous    是否匿名
 * @param reply          商户/技师回复
 * @param createdAt      评价时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ReviewListResp(

        String reviewId,

        String orderId,

        String therapistId,

        String therapistName,

        Integer overallRating,

        Integer skillRating,

        Integer serviceRating,

        Integer punctualRating,

        String content,

        List<String> images,

        List<String> tags,

        Boolean isAnonymous,

        String reply,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}