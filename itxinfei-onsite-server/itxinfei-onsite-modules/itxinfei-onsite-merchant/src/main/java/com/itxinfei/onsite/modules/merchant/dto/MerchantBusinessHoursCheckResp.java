/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：营业时间校验响应（08 §5.29 G7 common/merchant/business-hours-check）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import java.math.BigDecimal;

/**
 * 营业时间校验响应（08 §5.29 G7：商户ID + 当前时段 → 是否在营业时间内；
 * 含夜间标记 night_enabled/night_start/night_end/surcharge_ratio）。
 *
 * <p>夜间标记 M1 口径：night_config 未落地（07 v1.25 注：44 §4.1 ALTER 提案待 07 修订），
 * nightEnabled 恒 false、其余为 null（冲突⑥ 裁决：夜间默认放行）。
 *
 * @param inBusinessHours 是否营业中
 * @param reason          非营业原因（营业中为 null）
 * @param nightEnabled    夜间营业开关（M1 恒 false）
 * @param nightStart      夜间开始时间（HH:mm；M1 为 null）
 * @param nightEnd        夜间结束时间（HH:mm；M1 为 null）
 * @param surchargeRatio  夜间加价比例（M1 为 null）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record MerchantBusinessHoursCheckResp(
        Boolean inBusinessHours,
        String reason,
        Boolean nightEnabled,
        String nightStart,
        String nightEnd,
        BigDecimal surchargeRatio
) {
}
