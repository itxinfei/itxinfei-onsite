/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：阶梯抽佣档位调整请求（08 §5.4 commission-tier/{id}）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;

/**
 * 阶梯抽佣档位调整请求（08 §5.4 补充：PUT /api/v1/admin/commission-tier/{id}，
 * 07 commission_tier_rule 三档 50/45/40；v1.5 替代旧 merchant/{id}/rate）。
 *
 * <p>签约时快照至 merchant_contract.platform_rate_snapshot（08 §5.30）；
 * 调整仅影响后续签约/续签快照，不改变已生效合同（快照不可变原则）。
 *
 * @param platformRate 平台抽佣比例（0-1 小数，如 0.45；必填）
 * @param status       档位状态（1 启用 / 0 停用；可空不变）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record CommissionTierUpdateReq(
        BigDecimal platformRate,
        Integer status
) {
}
