/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：未读计数出参（08 §2.9 `GET /user/notification/unread-count`，G14 Tab 角标）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.util.Map;

/**
 * 未读计数出参（08 §2.9 `GET /user/notification/unread-count`，G14 Tab 角标）。
 *
 * <p>总数 + 各类型分组计数（key=类型 1-5：售后/系统/活动/工单/退款）。
 *
 * @param total       未读总数（角标红点数字）
 * @param unreadByType 各类型未读计数（key 为类型 1-5 的字符串）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record NotificationUnreadCountResp(
        long total,
        Map<String, Long> unreadByType) {
}
