/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：G21 偏离路线巡检定时任务（08 §5.29：调用方 = 定时任务 5min）。
 */
package com.itxinfei.onsite.modules.safety.job;

import com.itxinfei.onsite.modules.safety.dto.OffRouteAlertResp;
import com.itxinfei.onsite.modules.safety.service.OffRouteAlertService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * G21 偏离路线巡检定时任务（08 §5.29 调用方列：定时任务 5min）。
 *
 * <p>与运营手动端点（AdminOffRouteAlertController）共用同一巡检服务；
 * 单轮产生预警时 WARN 留痕（M1 无 WS 推送，41 M2 呼叫中心组网补）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Component
public class OffRouteAlertJob {

    private final OffRouteAlertService offRouteAlertService;

    public OffRouteAlertJob(OffRouteAlertService offRouteAlertService) {
        this.offRouteAlertService = offRouteAlertService;
    }

    /** 5 分钟一轮偏离巡检（08 §5.29 G21）。 */
    @Scheduled(fixedDelay = 300_000L, initialDelay = 60_000L)
    public void scan() {
        OffRouteAlertResp resp = offRouteAlertService.scanAndAlert();
        if (resp.alertsCreated() > 0) {
            log.warn("[OffRouteAlertJob] 本轮偏离预警 {} 单: {}", resp.alertsCreated(), resp.alertOrderNos());
        }
    }
}
