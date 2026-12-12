/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端优惠券模板响应（08 §5.8 GET /api/v1/admin/coupon/templates）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 运营端优惠券模板响应（08 §5.8 GET /api/v1/admin/coupon/templates）。
 *
 * <p>字段投影自 07 §2.8 `coupon_template` 表列；金额分制出参 String、Long ID 出参 String（10 §1/§2）。
 *
 * @param id           模板 ID
 * @param name         模板名称
 * @param type         券类型
 * @param value        面额（String）
 * @param minAmount    门槛（分，String）
 * @param scopeType    适用范围
 * @param scopeId      适用范围 ID
 * @param totalCount   发放总量
 * @param claimedCount 已领取数量
 * @param perUserLimit 每人限领
 * @param validDays    领取后有效天数
 * @param validFrom    绝对有效从
 * @param validUntil   绝对有效至
 * @param sponsorType  补贴承担方
 * @param status       状态
 * @param createdAt    创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record CouponTemplateResp(

        String id,

        String name,

        Integer type,

        String value,

        String minAmount,

        Integer scopeType,

        String scopeId,

        Integer totalCount,

        Integer claimedCount,

        Integer perUserLimit,

        Integer validDays,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime validFrom,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime validUntil,

        Integer sponsorType,

        Integer status,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}
