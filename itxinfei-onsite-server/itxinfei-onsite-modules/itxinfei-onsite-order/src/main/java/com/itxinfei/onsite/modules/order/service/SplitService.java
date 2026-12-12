/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：T+1 分账服务（08 §5.12 / 29 §4-§5：trigger-split + split-status + 定时兜底）。
 */
package com.itxinfei.onsite.modules.order.service;

import com.itxinfei.onsite.modules.order.dto.SplitStatusResp;
import com.itxinfei.onsite.modules.order.dto.SplitTriggerResp;

/**
 * T+1 分账服务（08 §5.12 分账触发（内部 T+1 专用）+ 29 §4-§5 资金链路）。
 *
 * <p>状态衔接（25 §2.1 / 29 §5）：7 已完成 --(T+1 无售后)--> 8 待分账 --(settle 成功)--> 13 已分账；
 * 分账失败保持 8 挂人工队列，绝不自动降级（29 §5）。
 * M1 Mock 通道恒成功；M2 接 WeChatSplitChannel/AgencySplitChannel（29 §4.0）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface SplitService {

    /**
     * T+1 触发分账（08 §5.12 trigger-split）。
     *
     * <p>前置：订单须处于 8 待分账（7→8 由 {@link #settleTimeoutScan()} T+1 承载）；
     * 已分账（13）幂等返回上次结果（29 §4.3 E7）；非法状态 20007。
     *
     * @param orderNo        订单编号
     * @param triggerSource  触发来源（MANUAL/CRON/MQ，可空默认 MANUAL）
     * @param idempotencyKey 幂等键（可空）
     * @param operatorId     触发人 ID（运营账号；系统触传 0）
     * @return 分账成功响应（含通道流水号与金额快照）
     */
    SplitTriggerResp triggerSplit(String orderNo, String triggerSource, String idempotencyKey, long operatorId);

    /**
     * 查询分账进度（08 §5.12 split-status）。
     *
     * @param orderNo 订单编号
     * @return 分账进度视图（无分账记录时分账字段为 null）
     */
    SplitStatusResp splitStatus(String orderNo);

    /**
     * T+1 结算扫描：已完成（7）且完成超 N 小时（commission.settlement_hours_after_complete，
     * 35 #15 默认 24h）无售后 → fire TRIGGER_SETTLE 7→8 + 建分账记录（is_split_done=0）。
     *
     * <p>M1 以 @Scheduled 替代 RocketMQ 定时消息（23 §2.2 逐单投递，M2 切换）。
     *
     * @return 本轮进入待分账的订单数
     */
    int settleTimeoutScan();

    /**
     * 分账兜底补偿扫描：待分账（8）且 is_split_done=0 → 触发分账（08 §5.12
     * XXL-Job 每 5min 扫表兜底语义，settlement.retry_interval_minutes，35 #13）。
     *
     * @return 本轮完成分账的订单数
     */
    int compensateSplitScan();
}
