/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：站内通知服务（08 §2.9 通知 3 接口：list/read-all/unread-count，G14 消息中心）。
 */
package com.itxinfei.onsite.modules.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itxinfei.onsite.modules.user.dto.NotificationResp;
import com.itxinfei.onsite.modules.user.dto.NotificationUnreadCountResp;

/**
 * 站内通知服务（08 §2.9 通知 3 接口：list/read-all/unread-count，G14 消息中心）。
 *
 * <p>类型口径唯一 = G14 五类（1=售后/2=系统/3=活动/4=工单/5=退款，
 * 07 行900 权威真源 + 14.sql id120-124 种子）；M1 仅消费 recipient_type=1 用户通知。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface NotificationService {

    /** 通知列表（分页 · 支持按类型 1-5 筛选 · 含已读状态与跳转链接）。 */
    IPage<NotificationResp> list(Long userId, Integer type, long pageNum, long pageSize);

    /** 全部已读（G14：批量标记本人所有未读通知为已读，回写 read_at）。 */
    void readAll(Long userId);

    /** 未读计数（G14：角标总数 + 各类型分组计数）。 */
    NotificationUnreadCountResp unreadCount(Long userId);
}
