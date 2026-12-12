/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户经营报告响应（08 §5.29 G19 第 4 组 business-report）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商户经营报告响应（08 §5.29 G19 第 4 组：GMV/客单价/投诉率/评分趋势，PDF 导出 = M2）。
 *
 * <p>M1 口径（运营后台代查，JSON 数据）：GMV = 窗口内已支付订单 ΣpayAmount（分）；
 * 客单价 = GMV/周期订单数（分，整数）；投诉率 = 低分评价（overallRating≤2）占比
 * （M1 口径，投诉工单表 againstType 语义未定版不采用）；评分趋势 = 按评价日聚合。
 * 金额单位分、String 出参（10 §1）。
 *
 * @param merchantId        商户 ID
 * @param days              统计窗口天数（1-90，默认 30）
 * @param gmvFen            GMV（分）
 * @param orderCount        周期订单数（全状态）
 * @param avgOrderValueFen  客单价（分）
 * @param complaintRate     投诉率（低分占比，0-1）
 * @param avgRating         周期平均 overallRating（1-5，无评价为 0）
 * @param ratingTrend       按日评分趋势（仅含评价日，日期升序）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record BusinessReportResp(
        String merchantId,
        Integer days,
        String gmvFen,
        Integer orderCount,
        String avgOrderValueFen,
        BigDecimal complaintRate,
        BigDecimal avgRating,
        List<RatingTrendItem> ratingTrend
) {
}
