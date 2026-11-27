/**
 * 消息未读角标的分类聚合（30 §9.9 通知中心 · 顶部 Tab 与角标）。
 *
 * 口径：四宫格（真机 message.png）合并 08 §2.9 的五类站内信——
 *      订单服务 = 售后(1) + 工单(4) + 退款(5)；活动通知 = 活动(3)；系统通知 = 系统(2)；
 *      在线客服为后续版本入口，不计未读（08 §2.9 无客服未读口径）。
 * 依赖：`INotificationUnreadCount.unreadByType`（key=类型码字符串）。
 */

/** 消息中心四宫格分类键（与 pages/message 的 CAT_TYPES 同源，避免页面各写一份） */
export type NoticeCatKey = 'order' | 'activity' | 'system' | 'service'

/** 各分类对应的 08 type 码（1售后 2系统 3活动 4工单 5退款） */
const CAT_CODES: Record<NoticeCatKey, number[]> = {
  order: [1, 4, 5],
  activity: [3],
  system: [2],
  service: [],
}

/**
 * 由未读计数响应聚合出分类角标。
 * @param unreadByType key=类型码（字符串），值=该类未读数
 */
export function aggregateCatBadges(unreadByType: Record<string, number>): Record<NoticeCatKey, number> {
  const n = (code: number) => Number(unreadByType[String(code)]) || 0
  return {
    order: CAT_CODES.order.reduce((sum, c) => sum + n(c), 0),
    activity: n(3),
    system: n(2),
    service: 0,
  }
}
