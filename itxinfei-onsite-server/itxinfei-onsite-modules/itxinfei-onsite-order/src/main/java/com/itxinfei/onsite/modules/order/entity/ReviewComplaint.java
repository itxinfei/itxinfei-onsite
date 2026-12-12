/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：投诉工单实体（07 §2.7 review_complaint 表）。
 */
package com.itxinfei.onsite.modules.order.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 投诉工单实体（07 §2.7 {@code review_complaint} 表）。
 *
 * <p>status：0 待处理 / 1 处理中 / 2 已处理 / 3 已关闭；
 * after_sale_sub_status 承载 25 §8 售后裁决子状态（90-95，由 itxinfei-onsite-ticket 域联动，本模块只读不写）。
 * images 为 JSON 列，实体侧以 String 承载（M1 简化，同 Review 惯例）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("review_complaint")
public class ReviewComplaint {

    /** 投诉单 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单 ID。 */
    private Long orderId;

    /** 投诉用户 ID。 */
    private Long userId;

    /** 被投诉方类型：1 技师 / 2 商户。 */
    private Integer againstType;

    /** 被投诉方 ID。 */
    private Long againstId;

    /** 投诉类型：1 服务态度 / 2 价格争议 / 3 人身安全 / 4 财物纠纷 / 5 爽约。 */
    private Integer type;

    /** 投诉描述。 */
    private String description;

    /** 证据图片 JSON。 */
    private String images;

    /** 状态：0 待处理 / 1 处理中 / 2 已处理 / 3 已关闭。 */
    private Integer status;

    /** 售后裁决子状态（25 §8：90-95，ticket 域联动）。 */
    private Integer afterSaleSubStatus;

    /** 处理人（运营账号 ID）。 */
    private Long handlerId;

    /** 处理结果。 */
    private String handleResult;

    /** 处理时间。 */
    private LocalDateTime handledAt;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}
