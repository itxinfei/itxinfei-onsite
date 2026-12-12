/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端当前进行中订单响应（08 §5.28 user/safety/current-trip）。
 */
package com.itxinfei.onsite.modules.safety.dto;

import java.time.LocalDateTime;

/**
 * C 端当前进行中订单响应（08 §5.28 user/safety/current-trip，行程分享面板用）。
 *
 * @param orderNo         订单编号
 * @param status          订单状态值（2/3/4/5）
 * @param statusLabel     状态中文
 * @param appointTime     预约/期望服务时间（ETA 口径）
 * @param serviceName     服务项名称
 * @param therapistName   技师姓名
 * @param addressSnapshot 地址快照
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record CurrentTripResp(
        String orderNo,
        Integer status,
        String statusLabel,
        LocalDateTime appointTime,
        String serviceName,
        String therapistName,
        String addressSnapshot
) {
}
