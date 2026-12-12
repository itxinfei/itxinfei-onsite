/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端待派单池列表项（08 §5.5 admin/order/pool）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

/**
 * 运营端待派单池列表项（08 §5.5 全量待派单池，status=1）。
 *
 * @param orderNo         订单编号
 * @param serviceName     服务项名称
 * @param addressSnapshot 地址快照（mobile 已脱敏，19 数据分级）
 * @param appointTime     预约/期望服务时间
 * @param createdAt       下单时间（等待时长口径）
 * @param payAmount       实付金额（分，String 出参，10 §1）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminOrderPoolResp(
        String orderNo,
        String serviceName,
        String addressSnapshot,
        LocalDateTime appointTime,
        LocalDateTime createdAt,
        String payAmount
) {
}
