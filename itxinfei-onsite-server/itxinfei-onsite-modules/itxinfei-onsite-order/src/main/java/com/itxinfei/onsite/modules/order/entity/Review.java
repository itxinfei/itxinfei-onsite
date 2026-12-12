/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单评价实体（07 §2.7 `review` 表）。
 */
package com.itxinfei.onsite.modules.order.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 订单评价实体（07 §2.7 `review` 表）。
 *
 * <p>每单限评 1 次（uk_order 唯一键）；评价提交触发状态机 REVIEW 7→7 附属自环（25 §2.1 行 127），
 * 并增量更新技师综合评分（therapist.grade_score / rating_count）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("review")
public class Review {

    /** 评价 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单 ID（唯一，每单限评 1 次）。 */
    private Long orderId;

    /** 评价用户 ID。 */
    private Long userId;

    /** 被评技师 ID。 */
    private Long therapistId;

    /** 总体评分 1-5。 */
    private Integer overallRating;

    /** 技能评分 1-5（可选）。 */
    private Integer skillRating;

    /** 服务态度评分 1-5（可选）。 */
    private Integer serviceRating;

    /** 准时评分 1-5（可选）。 */
    private Integer punctualRating;

    /** 文字评价。 */
    private String content;

    /** 图片列表 JSON。 */
    private String images;

    /** 标签（多选，逗号分隔）。 */
    private String tags;

    /** 是否匿名：0 否 / 1 是。 */
    private Integer isAnonymous;

    /** 商户/技师回复。 */
    private String reply;

    /** 回复时间。 */
    private LocalDateTime replyAt;

    /** 是否可见：0 隐藏 / 1 可见。 */
    private Integer isVisible;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}