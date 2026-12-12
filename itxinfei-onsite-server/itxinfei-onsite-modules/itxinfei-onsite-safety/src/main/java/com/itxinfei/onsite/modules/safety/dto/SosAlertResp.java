/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端一键报警响应（08 §5.28 user/safety/sos-alert）。
 */
package com.itxinfei.onsite.modules.safety.dto;

/**
 * C 端一键报警响应（08 §5.28；44 §8.3 步骤 4「已报警」页口径）。
 *
 * @param eventId  安全事件 ID（safety_event.id，String 出参，10 §1 ID 精度安全）
 * @param ticketNo P0 工单编号（TK+yyMMdd+seq，SLA 5min）
 * @param message  提示文案（C 端「已报警」页展示）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SosAlertResp(
        String eventId,
        String ticketNo,
        String message
) {
}
