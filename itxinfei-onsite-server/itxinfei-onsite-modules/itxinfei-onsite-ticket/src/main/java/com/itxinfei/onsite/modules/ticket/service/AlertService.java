/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：预警中心服务（11 Week4 任务 5：3 类告警规则实时计算）。
 */
package com.itxinfei.onsite.modules.ticket.service;

import java.util.List;

import com.itxinfei.onsite.modules.ticket.dto.AlertItemResp;

/**
 * 预警中心服务（11 Week4 任务 5：3 类告警规则实时计算）。
 *
 * <p>M1 查询型看板（不持久化，07 无告警表）；PagerDuty 对接 M2。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AlertService {

    /**
     * 预警看板：实时计算 3 类告警规则。
     *
     * <ul>
     *   <li>技师在线=0 持续 3 分钟 → P0</li>
     *   <li>城市差评率环比+100%+ 绝对值>5% → P1（M1 无评价数据，返回空）</li>
     *   <li>商户月退款率>20% → P1（M1 退款数据随 M2 真实退款链路）</li>
     * </ul>
     *
     * @return 当前告警列表（实时计算，可能为空）
     */
    List<AlertItemResp> listAlerts();
}