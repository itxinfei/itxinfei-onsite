import { http } from '@/utils/request'

/** 通知列表项（NotificationResp，08 §2.9） */
export interface INotificationItem {
  id: string
  type: number // 1=售后 2=系统 3=活动 4=工单 5=退款
  title: string
  body: string
  link: string | null
  isRead: number // 0未读 1已读
  readAt: string | null
  createdAt: string
}

/** 未读计数响应（NotificationUnreadCountResp，G14 Tab 角标） */
export interface INotificationUnreadCount {
  total: number
  unreadByType: Record<string, number> // key=类型 1-5
}

/** 通知类型标签 */
export const NOTIFICATION_TYPE_MAP: Record<number, string> = {
  1: '售后',
  2: '系统',
  3: '活动',
  4: '工单',
  5: '退款',
}

/** MyBatis-Plus IPage 分页结构（后端返回） */
export interface IPageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

/** 通知列表（08 §2.9 GET /api/v1/user/notification/list） */
export function getNotificationList(params: { type?: number, pageNum?: number, pageSize?: number }) {
  return http.get<IPageResult<INotificationItem>>('/api/v1/user/notification/list', params)
}

/** 全部已读（08 §2.9 PUT /api/v1/user/notification/read-all） */
export function readAllNotifications() {
  return http.put<void>('/api/v1/user/notification/read-all')
}

/** 未读计数（08 §2.9 GET /api/v1/user/notification/unread-count） */
export function getUnreadCount() {
  return http.get<INotificationUnreadCount>('/api/v1/user/notification/unread-count')
}

/** 消息 Tab 未读数（08 §2.9 GET /api/v1/user/message/unread-count） */
export function getMessageUnreadCount() {
  return http.get<{ total: number }>('/api/v1/user/message/unread-count')
}
