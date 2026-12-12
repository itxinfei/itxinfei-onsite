/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：数据可携权导出响应（08 §2.9 POST /api/v1/user/privacy/data-export · 19 §7 数据可携权）。
 */
package com.itxinfei.onsite.modules.user.dto;

/**
 * 数据可携权导出响应（08 §2.9 {@code POST /api/v1/user/privacy/data-export} · 19 §7 数据可携权）。
 *
 * <p>异步导出全量数据包（订单+地址+浏览+IM 快照）→ ZIP 加密链接推送至用户消息中心，
 * 24h 内有效、限 7 天/次（19 §7 L293）；写 {@code audit_queue}（request_type=4 数据导出，
 * 08 v1.20 · 07 v1.24 PIPL 三表之一）。下载链接走消息中心推送，不在本响应返回。
 *
 * @param requestId 审计请求 ID（audit_queue.id，String 传输 10 §2）
 * @param status    导出状态：0=处理中 1=可下载 2=过期（19 §7 L293；M1 Mock 通道受理即完成置 1）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record DataExportResp(

        String requestId,

        Integer status

) {
}