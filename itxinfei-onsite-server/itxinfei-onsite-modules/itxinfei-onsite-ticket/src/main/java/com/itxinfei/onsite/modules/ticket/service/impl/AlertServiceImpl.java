/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：预警中心服务实现（11 Week4 任务 5：3 类告警规则实时计算）。
 */
package com.itxinfei.onsite.modules.ticket.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.ticket.dto.AlertItemResp;
import com.itxinfei.onsite.modules.ticket.service.AlertService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 预警中心服务实现（11 Week4 任务 5：3 类告警规则实时计算）。
 *
 * <p>M1 查询型看板（不持久化，07 无告警表）；PagerDuty 对接 M2。
 *
 * <p>规则覆盖情况：
 * <ul>
 *   <li>规则 1 技师在线=0 → P0：M1 可实时计算（{@link TherapistApi#countOnline()}），
 *       "持续 3 分钟"需历史快照，M1 简化为当前值=0 即触发，M2 补巡检任务</li>
 *   <li>规则 2 城市差评率环比+100%+绝对值>5% → P1：M1 无评价数据（评价 Week5+），返回空</li>
 *   <li>规则 3 商户月退款率>20% → P1：M1 退款数据随 M2 真实退款链路，返回空</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    /** 规则 1 告警类型。 */
    private static final String TYPE_THERAPIST_OFFLINE = "THERAPIST_OFFLINE";

    private final TherapistApi therapistApi;

    @Override
    public List<AlertItemResp> listAlerts() {
        List<AlertItemResp> alerts = new ArrayList<>();

        // 规则 1：技师在线=0 → P0（11 Week4 任务 5）
        checkTherapistOffline(alerts);

        // 规则 2/3：M1 无数据源（评价 Week5+ / 真实退款 M2），跳过
        log.debug("预警中心: 规则2(城市差评率)/规则3(商户退款率) M1 无数据源，跳过");

        return alerts;
    }

    /** 规则 1：全平台技师在线数=0 触发 P0 告警（M1 简化：当前值=0 即触发，持续 3min 判断 M2）。 */
    private void checkTherapistOffline(List<AlertItemResp> alerts) {
        long onlineCount = therapistApi.countOnline();
        if (onlineCount == 0) {
            alerts.add(new AlertItemResp(
                    TYPE_THERAPIST_OFFLINE,
                    0, // P0
                    null,
                    "全平台",
                    String.valueOf(onlineCount),
                    "0",
                    LocalDateTime.now()
            ));
            log.warn("预警中心触发: 技师在线=0（P0）");
        }
    }
}