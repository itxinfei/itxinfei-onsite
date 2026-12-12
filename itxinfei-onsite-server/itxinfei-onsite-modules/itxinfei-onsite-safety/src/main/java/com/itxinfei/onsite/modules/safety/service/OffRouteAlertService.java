/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：偏离路线巡检服务（08 §5.29 G21 off-route-alert）。
 */
package com.itxinfei.onsite.modules.safety.service;

import com.itxinfei.onsite.modules.safety.dto.OffRouteAlertResp;

/**
 * 偏离路线巡检服务（08 §5.29 G21：GPS 轨迹 vs 服务地址距离 > off_route_threshold_m
 * → 安全事件工单（safety_event type=2 / P1 紧急工单））。
 *
 * <p>调用方：5 分钟定时任务（OffRouteAlertJob）+ 运营后台手动触发（08 §5.29 调用方列）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface OffRouteAlertService {

    /**
     * 巡检并告警（G21）。
     *
     * <p>巡检范围：服务期订单（status 4 已到达 / 5 服务中，OrderApi.listInServiceOrders）。
     * 告警条件：技师最新 GPS（TherapistApi，Redis GEO）距服务地址（order.addressSnapshot）
     * 超过 {@code safety.off_route_threshold_m}（35 #37，默认 2000）。
     * 去重：同单存在未处置/处理中偏离事件跳过；当前位置距上次偏离事件快照
     * {@code safety.auto_alert_radius_m}（35 #36，默认 500）内视为 GPS 抖动跳过。
     *
     * @return 巡检结果（巡检单数 / 预警数 / 预警订单号）
     */
    OffRouteAlertResp scanAndAlert();
}
