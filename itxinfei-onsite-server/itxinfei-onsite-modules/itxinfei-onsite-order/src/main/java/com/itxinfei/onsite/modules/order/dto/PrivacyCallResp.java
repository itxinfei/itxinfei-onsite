/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端虚拟号拨打响应（08 §2.5 user/order/{orderNo}/privacy-call）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

/**
 * C 端虚拟号拨打响应（08 §2.5：返回临时中转号，24 码 90013）。
 *
 * @param axbNo    临时中转号（X 号码；M1 Mock 生成，M2 运营商 AXB）
 * @param expireAt 失效时间（订单完成+N小时自动解绑；M1 Mock 24h）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record PrivacyCallResp(
        String axbNo,
        LocalDateTime expireAt
) {
}
