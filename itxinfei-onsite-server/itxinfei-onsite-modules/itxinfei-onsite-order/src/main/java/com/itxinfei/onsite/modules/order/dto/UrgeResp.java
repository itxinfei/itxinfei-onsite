/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：催单响应（08 §2.7 `POST /api/v1/user/order/{orderNo}/urge` / §4.4 商户端同口径）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * 催单响应（08 §2.7 `POST /api/v1/user/order/{orderNo}/urge` / §4.4 商户端同口径）。
 *
 * @param urgeCount         本订单累计催单次数（Redis RAtomicLong，TTL 24h）
 * @param nextUrgeAfterSec 距下次可催单秒数（频控窗口 300s）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record UrgeResp(

        Integer urgeCount,

        Integer nextUrgeAfterSec
) {
}