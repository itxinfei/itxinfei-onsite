/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：阶梯抽佣档位响应（08 §5.4 commission-tier/{id}）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.math.BigDecimal;

/**
 * 阶梯抽佣档位响应（07 commission_tier_rule：scope_type/merchant_id/
 * tier_min_gmv/tier_max_gmv/platform_rate/stat_period/status）。
 *
 * <p>ID 出参 String（10 §1）；GMV 阈值单位分、String 出参（10 §1 金额口径）。
 *
 * @param id           档位 ID
 * @param scopeType    作用域类型（0 全局默认 / 1 商户专属，07 语义）
 * @param merchantId   商户 ID（scope_type=1 时非空）
 * @param tierMinGmv   GMV 阶梯下限（分）
 * @param tierMaxGmv   GMV 阶梯上限（分，null=无上限）
 * @param platformRate 平台抽佣比例（0-1 小数）
 * @param statPeriod   统计周期
 * @param status       状态（1 启用 / 0 停用）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record CommissionTierResp(
        String id,
        Integer scopeType,
        String merchantId,
        String tierMinGmv,
        String tierMaxGmv,
        BigDecimal platformRate,
        Integer statPeriod,
        Integer status
) {
}
