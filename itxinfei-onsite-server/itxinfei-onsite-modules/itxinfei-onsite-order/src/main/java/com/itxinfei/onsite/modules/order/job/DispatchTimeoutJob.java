/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：派单超时兜底定时任务（11 Week5 任务 3 / 25 §2.1 AUTO_CANCEL_TIMEOUT）。
 */
package com.itxinfei.onsite.modules.order.job;

import com.itxinfei.onsite.modules.order.service.DispatchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 派单超时兜底定时任务（11 Week5 任务 3 / 25 §2.1 AUTO_CANCEL_TIMEOUT）。
 *
 * <p>巡检 status=1 待接单且支付时间超过 {@code order.dispatch_timeout_minutes}（35 #4，默认 10 min）
 * 的订单，逐单触发状态机 1→12 + 全款退 + ¥20 赠券（赠券 M3 补）。
 *
 * <p>M1 用 @Scheduled 替代 XXL-Job（基建未引入）；M2 切 XXL-Job 后本类删除。
 * fixedDelay 60s：上轮执行完毕后间隔 60s 再巡检，避免重叠。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Component
public class DispatchTimeoutJob {

    private final DispatchService dispatchService;

    public DispatchTimeoutJob(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    /** 派单超时巡检（fixedDelay 60s）。 */
    @Scheduled(fixedDelay = 60_000L, initialDelay = 60_000L)
    public void scanTimeout() {
        int canceled = dispatchService.autoCancelTimeout();
        if (canceled > 0) {
            log.info("[DispatchTimeoutJob] 本轮超时取消 {} 单", canceled);
        }
    }
}