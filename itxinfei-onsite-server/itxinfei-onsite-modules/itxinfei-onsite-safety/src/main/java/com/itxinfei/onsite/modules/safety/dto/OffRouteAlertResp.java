/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：偏离路线预警处理响应（08 §5.29 G21 off-route-alert）。
 */
package com.itxinfei.onsite.modules.safety.dto;

import java.util.List;

/**
 * 偏离路线预警处理响应（08 §5.29 G21：定时任务 5min 巡检 / 运营手动触发）。
 *
 * @param checkedOrders  巡检订单数（服务期：4 已到达 / 5 服务中）
 * @param alertsCreated  本轮新建预警数（safety_event + P1 工单）
 * @param alertOrderNos  本轮预警订单号列表
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OffRouteAlertResp(
        Integer checkedOrders,
        Integer alertsCreated,
        List<String> alertOrderNos
) {
}
