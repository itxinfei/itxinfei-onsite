/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：定价建议响应（08 §5.29 G19 第 3 组 pricing-suggest）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 定价建议响应（08 §5.29 G19 第 3 组：区域均价 + 自身评分 + 供需比 → 建议定价区间）。
 *
 * <p>M1 口径：建议区间 = 城市在架均价 × 90%–110%（固定带，M2 随评分/供需加权）；
 * 供需比 = 城市在册技师数 / 商户近 7 天订单数。金额单位分、String 出参（10 §1）。
 * 「采纳后更新 service.price」动作 = M2（08 未定义采纳端点，M1 不发明）。
 *
 * @param merchantId        商户 ID
 * @param cityId            城市 ID
 * @param cityAvgPriceFen   城市在架均价（分）
 * @param merchantRating    商户近 30 天技师平均 overallRating（1-5）
 * @param supplyDemandRatio 供需比（供给/需求）
 * @param items             逐服务项建议（suggestedMin/Max 无城市均价基准时为 null）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record PricingSuggestResp(
        String merchantId,
        String cityId,
        String cityAvgPriceFen,
        BigDecimal merchantRating,
        BigDecimal supplyDemandRatio,
        List<SuggestPriceItem> items
) {
}
