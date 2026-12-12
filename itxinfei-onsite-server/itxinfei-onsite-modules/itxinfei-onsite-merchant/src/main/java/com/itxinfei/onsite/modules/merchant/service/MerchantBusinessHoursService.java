/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：营业时间校验服务（08 §5.29 G7）。
 */
package com.itxinfei.onsite.modules.merchant.service;

import java.time.LocalTime;

import com.itxinfei.onsite.modules.merchant.dto.MerchantBusinessHoursCheckResp;

/**
 * 营业时间校验服务（08 §5.29 G7：商户ID + 当前时段 → 是否在营业时间内）。
 *
 * <p>调用方：C 端下单前置 / 运营后台派单前置（08 §5.29 调用方列）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface MerchantBusinessHoursService {

    /**
     * 营业时间校验（G7）。
     *
     * <p>口径：商户不存在/未过审 → 30001；商户冻结（status=2）→ 非营业；
     * business_hours（如 09:00-23:00）含跨零点区间判定；未配置营业时间默认全天营业（放行）。
     *
     * @param merchantId 商户 ID
     * @param time       校验时点（可空 = 当前时间）
     * @return 校验结果（含夜间标记，M1 夜间恒关闭）
     */
    MerchantBusinessHoursCheckResp check(Long merchantId, LocalTime time);
}
