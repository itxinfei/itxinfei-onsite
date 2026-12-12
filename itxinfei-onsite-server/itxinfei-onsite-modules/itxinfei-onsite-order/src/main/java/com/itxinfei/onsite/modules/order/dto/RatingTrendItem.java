/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：按日评分趋势项（08 §5.29 G19 第 4 组 business-report）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;

/**
 * 按日评分趋势项（08 §5.29 G19 第 4 组：评分趋势）。
 *
 * @param date        评价日期（yyyy-MM-dd）
 * @param avgRating   当日平均 overallRating（1-5）
 * @param reviewCount 当日评价数
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record RatingTrendItem(
        String date,
        BigDecimal avgRating,
        Integer reviewCount
) {
}
