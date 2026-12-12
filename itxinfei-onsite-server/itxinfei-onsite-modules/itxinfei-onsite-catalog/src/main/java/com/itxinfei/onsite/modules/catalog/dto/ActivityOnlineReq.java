/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端活动上线请求（08 §5.8 PUT /api/v1/admin/activity/{id}/online，含定时开始）。
 */
package com.itxinfei.onsite.modules.catalog.dto;

import java.time.LocalDateTime;

/**
 * 运营端活动上线请求（08 §5.8 PUT /api/v1/admin/activity/{id}/online，含定时开始）。
 *
 * <p>startTime 为空=立即上线（status→1 进行中）；传入则同步更新 07 §2.8
 * `marketing_activity.start_time` 列（定时开始由调度按 start_time 判定，列已存在）。
 *
 * @param startTime 定时开始时间（可空）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ActivityOnlineReq(

        LocalDateTime startTime
) {
}
