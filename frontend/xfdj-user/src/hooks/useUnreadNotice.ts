import { computed, ref } from 'vue'
import { getUnreadCount } from '@/api/notification'
import type { INotificationUnreadCount } from '@/api/notification'
import { useTokenStore } from '@/stores/token'
import { tabbarList, tabbarStore } from '@/tabbar/store'

/**
 * 消息未读角标（30 §9.9；后端 NotificationUnreadCountResp 注释即「G14 Tab 角标」）。
 *
 * 用途：①写 tabbar「消息」项角标 = 未读总数；②给消息中心按类别聚合未读数。
 * 口径：`GET /api/v1/user/notification/unread-count`（@SaCheckLogin）——
 *       未登录一律不发请求（http 层对 401 会自动登出跳登录页，避免误触发），
 *       key=类型 1-5：1 售后 / 2 系统 / 3 活动 / 4 工单 / 5 退款（与消息中心 CAT_TYPES 同源）。
 * 依赖：`@/api/notification` 的 `getUnreadCount`；`@/tabbar/store` 的 `setTabbarItemBadge`
 *       （badge=0 为 falsy 不渲染，天然清零）。
 */

/** tabbar 消息页路径（pages.json tabBar 项，无头斜杠） */
const MESSAGE_TAB_PATH = 'pages/message/list'

export function useUnreadNotice() {
  const tokenStore = useTokenStore()

  /** 分类未读数（key=类型码字符串，值=未读数） */
  const unreadByType = ref<Record<string, number>>({})

  /** 未读总数（后端 total 与本对象求和同值，此处本地再算一次便于模板直用） */
  const total = computed(() =>
    Object.values(unreadByType.value).reduce((sum, n) => sum + (n || 0), 0),
  )

  /** 把未读总数写到 tabbar 消息项（0 = 清除角标） */
  function setTabBadge(count: number) {
    const idx = tabbarList.value.findIndex(
      item => String(item.pagePath).replace(/^\//, '') === MESSAGE_TAB_PATH,
    )
    if (idx >= 0)
      tabbarStore.setTabbarItemBadge(idx, count > 0 ? count : 0)
  }

  /**
   * 刷新未读数（tabbar onShow / 消息中心 onLoad 调用）。
   * 未登录：清空角标且不发请求；请求失败：保留旧角标，避免切页闪烁。
   */
  async function refresh(): Promise<INotificationUnreadCount | null> {
    if (!tokenStore.hasLogin) {
      unreadByType.value = {}
      setTabBadge(0)
      return null
    }
    try {
      const resp = await getUnreadCount()
      unreadByType.value = resp.unreadByType || {}
      setTabBadge(Number(resp.total) || 0)
      return resp
    }
    catch (e) {
      console.error('刷新消息未读数失败:', e)
      return null
    }
  }

  return { unreadByType, total, setTabBadge, refresh }
}
