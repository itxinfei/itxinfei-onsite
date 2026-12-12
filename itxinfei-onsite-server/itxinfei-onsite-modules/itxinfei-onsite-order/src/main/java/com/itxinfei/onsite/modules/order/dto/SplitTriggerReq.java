/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：T+1 分账触发请求（08 §5.12 admin/order/{orderNo}/trigger-split）。
 */
package com.itxinfei.onsite.modules.order.dto;

/**
 * T+1 分账触发请求（08 §5.12；订单号取路径参数，不在此重复）。
 *
 * <p>调用方：M1 运营后台「分账重试」按钮 + 定时兜底（CRON）；
 * M2 由 RocketMQ 定时消息主触发（23 §2.2），不暴露给 C 端/技师端。
 *
 * @param triggerSource    触发来源（MANUAL/CRON/MQ；可空默认 MANUAL）
 * @param idempotencyKey   幂等键（08 §5.12：split-yyyymmdd-orderNo-vN；可空）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SplitTriggerReq(
        String triggerSource,
        String idempotencyKey
) {
}
