/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：优惠券模板实体（07 §2.8 coupon_template 表）。
 */
package com.itxinfei.onsite.modules.catalog.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 优惠券模板实体（07 §2.8 {@code coupon_template} 表）。
 *
 * <p>value 为面额（分或%，按 type 语义）；status：1 上架 / 0 下架；
 * claimed_count 由领取流程累计，非人工入参。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("coupon_template")
public class CouponTemplate {

    /** 模板 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 模板名称。 */
    private String name;

    /** 券类型：1 满减 / 2 折扣 / 3 立减 / 4 新人礼包。 */
    private Integer type;

    /** 面额（分或%）。 */
    private Long value;

    /** 使用门槛（分）。 */
    private Long minAmount;

    /** 适用范围：1 全平台 / 2 商户 / 3 类目。 */
    private Integer scopeType;

    /** 适用范围 ID（scope_type=2/3 时）。 */
    private Long scopeId;

    /** 发放总量（NULL=不限）。 */
    private Integer totalCount;

    /** 已领取数量。 */
    private Integer claimedCount;

    /** 每人限领。 */
    private Integer perUserLimit;

    /** 领取后有效天数。 */
    private Integer validDays;

    /** 绝对有效从。 */
    private LocalDateTime validFrom;

    /** 绝对有效至。 */
    private LocalDateTime validUntil;

    /** 补贴承担方：1 平台承担 / 2 商户承担。 */
    private Integer sponsorType;

    /** 状态：1 上架 / 0 下架。 */
    private Integer status;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}
