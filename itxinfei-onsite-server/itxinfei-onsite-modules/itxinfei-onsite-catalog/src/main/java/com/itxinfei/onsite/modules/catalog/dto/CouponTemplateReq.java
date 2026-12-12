/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端优惠券模板创建/修改请求（08 §5.8 coupon/template/create、PUT/{id}）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 运营端优惠券模板创建/修改请求（08 §5.8 coupon/template/create、PUT/{id}）。
 *
 * <p>字段投影自 07 §2.8 `coupon_template` 可写列；PUT 采用全量覆盖语义
 * （08 §5.8「修改/上下架模板」），claimed_count 由领取流程累计、不入参。
 *
 * @param name         模板名称
 * @param type         券类型：1 满减 / 2 折扣 / 3 立减 / 4 新人礼包
 * @param value        面额（分或%）
 * @param minAmount    使用门槛（分）
 * @param scopeType    适用范围：1 全平台 / 2 商户 / 3 类目
 * @param scopeId      适用范围 ID
 * @param totalCount   发放总量（null=不限）
 * @param perUserLimit 每人限领
 * @param validDays    领取后有效天数
 * @param validFrom    绝对有效从
 * @param validUntil   绝对有效至
 * @param sponsorType  补贴承担方：1 平台 / 2 商户
 * @param status       状态：1 上架 / 0 下架
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record CouponTemplateReq(

        @NotBlank(message = "模板名称不能为空") String name,

        @NotNull(message = "券类型不能为空") Integer type,

        @NotNull(message = "面额不能为空") @Min(value = 0, message = "面额不能为负") Long value,

        Long minAmount,

        Integer scopeType,

        Long scopeId,

        Integer totalCount,

        Integer perUserLimit,

        Integer validDays,

        LocalDateTime validFrom,

        LocalDateTime validUntil,

        Integer sponsorType,

        @NotNull(message = "状态不能为空") Integer status
) {
}
