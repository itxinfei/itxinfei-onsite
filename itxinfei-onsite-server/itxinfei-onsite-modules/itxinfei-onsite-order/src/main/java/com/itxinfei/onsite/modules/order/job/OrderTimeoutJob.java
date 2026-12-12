/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：验收/评价超时兜底定时任务（25 §2.1 CONFIRM_TIMEOUT / AUTO_REVIEW_TIMEOUT）。
 */
package com.itxinfei.onsite.modules.order.job;

import com.itxinfei.onsite.modules.order.service.FulfillmentService;
import com.itxinfei.onsite.modules.order.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 验收/评价超时兜底定时任务（25 §2.1 CONFIRM_TIMEOUT / AUTO_REVIEW_TIMEOUT）。
 *
 * <p>两段巡检：
 * <ul>
 *   <li>验收超时：status=6 且 fulfill_time 超过 order.seconds_to_auto_complete 配置窗口 → fire CONFIRM_TIMEOUT 6→7 默认通过</li>
 *   <li>评价超时：status=7 且完成超 48h 且无评价 → fire AUTO_REVIEW_TIMEOUT 7→7 + 默认五星好评</li>
 * </ul>
 *
 * <p>M1 用 @Scheduled 替代 XXL-Job（基建未引入）；M2 切 XXL-Job 后本类删除。
 * fixedDelay 60s：上轮执行完毕后间隔 60s 再巡检，避免重叠。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Component
public class OrderTimeoutJob {

    private final FulfillmentService fulfillmentService;
    private final ReviewService reviewService;

    public OrderTimeoutJob(FulfillmentService fulfillmentService, ReviewService reviewService) {
        this.fulfillmentService = fulfillmentService;
        this.reviewService = reviewService;
    }

    /** 验收/评价超时巡检（fixedDelay 60s）。 */
    @Scheduled(fixedDelay = 60_000L, initialDelay = 60_000L)
    public void scanTimeout() {
        int confirmed = fulfillmentService.autoConfirmTimeout();
        if (confirmed > 0) {
            log.info("[OrderTimeoutJob] 本轮验收超时默认通过 {} 单", confirmed);
        }
        int reviewed = reviewService.autoReviewTimeout();
        if (reviewed > 0) {
            log.info("[OrderTimeoutJob] 本轮评价超时默认好评 {} 单", reviewed);
        }
    }
}