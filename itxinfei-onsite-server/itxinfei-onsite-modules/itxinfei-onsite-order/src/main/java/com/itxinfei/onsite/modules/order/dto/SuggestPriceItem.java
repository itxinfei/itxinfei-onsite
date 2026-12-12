/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：逐服务项定价建议（08 §5.29 G19 第 3 组 pricing-suggest）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 逐服务项定价建议（08 §5.29 G19 第 3 组）。
 *
 * <p>金额单位分、String 出参（10 §1）；无城市均价基准时建议区间为 null。
 *
 * @param serviceId        服务项 ID
 * @param serviceName      服务项名称
 * @param currentPriceFen  当前售价（分）
 * @param suggestedMinFen  建议下限（分）
 * @param suggestedMaxFen  建议上限（分）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SuggestPriceItem(
        String serviceId,
        String serviceName,
        String currentPriceFen,
        String suggestedMinFen,
        String suggestedMaxFen
) {
}
