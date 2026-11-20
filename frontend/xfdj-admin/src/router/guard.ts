import type { Router } from 'vue-router'
import { getToken } from '@/utils/request'
import { useAuthStore } from '@/store/auth'

/** 免登录白名单；其余路由未持 token 一律回登录页（08 §1.4 鉴权口径） */
const WHITE_LIST = ['/login', '/403']

export function setupRouterGuard(router: Router) {
  router.beforeEach(async (to) => {
    if (WHITE_LIST.includes(to.path)) return true
    if (!getToken()) return { path: '/login', query: { redirect: to.fullPath } }

    // 确保权限已加载（幂等；路由 meta.permCode 为 14.sql 已注册码）
    const auth = useAuthStore()
    if (!auth.loaded) {
      try {
        await auth.init()
      } catch (e) {
        // 初始化失败留痕，便于排障（不静默吞错）
        console.error('运营后台权限初始化失败:', e)
      }
    }

    const permCode = to.meta.permCode as string | undefined
    if (permCode && !auth.hasPermission(permCode)) return { path: '/403' }
    return true
  })
}
