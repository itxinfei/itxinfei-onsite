/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：T+1 分账定时兜底任务（M1 替代 RocketMQ 定时消息 + XXL-Job 扫表）。
 */
package com.itxinfei.onsite.modules.order.job;

import com.itxinfei.onsite.modules.order.service.SplitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * T+1 分账定时兜底任务（M1 用 @Scheduled 替代 RocketMQ 定时消息 + XXL-Job，基建未引入）。
 *
 * <p>两段巡检（08 §5.12 / 29 §5）：
 * <ul>
 *   <li>7→8：已完成（7）完成超 N 小时（commission.settlement_hours_after_complete，
 *       35 #15 默认 24h）无售后 → TRIGGER_SETTLE 进入待分账 + 建分账记录</li>
 *   <li>8→13：待分账（8）is_split_done=0 兜底补偿触发分账
 *       （settlement.retry_interval_minutes=5min 周期，35 #13）</li>
 * </ul>
 *
 * <p>M2 切 RocketMQ 逐单定时消息主触发后本类降级为纯兜底（23 §2.2）。
 * fixedDelay 300s = 35 #13 默认 5min 扫表周期。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Component
public class SplitSettleJob {

    private final SplitService splitService;

    public SplitSettleJob(SplitService splitService) {
        this.splitService = splitService;
    }

    /** T+1 结算 + 分账兜底巡检（fixedDelay 5min）。 */
    @Scheduled(fixedDelay = 300_000L, initialDelay = 60_000L)
    public void scanSplit() {
        int settled = splitService.settleTimeoutScan();
        if (settled > 0) {
            log.info("[SplitSettleJob] 本轮 T+1 进入待分账 {} 单", settled);
        }
        int split = splitService.compensateSplitScan();
        if (split > 0) {
            log.info("[SplitSettleJob] 本轮兜底完成分账 {} 单", split);
        }
    }
}
