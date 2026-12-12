/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：定价建议请求（08 §5.29 G19 第 3 组 pricing-suggest）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 定价建议请求（08 §5.29 G19 第 3 组，POST body 可空）。
 *
 * <p>serviceId 可空：空 = 对该商户全部在架服务项出建议（上限 20）；
 * 非空 = 仅对该服务项（须属该商户且在架）。
 *
 * @param serviceId 服务项 ID（可空）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record PricingSuggestReq(
        Long serviceId
) {
}
