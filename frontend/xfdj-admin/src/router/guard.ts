import type { Router } from 'vue-router'
import { getToken } from '@/utils/request'

/** 免登录白名单；其余路由未持 token 一律回登录页（08 §1.4 鉴权口径） */
const WHITE_LIST = ['/login']

export function setupRouterGuard(router: Router) {
  router.beforeEach((to) => {
    if (WHITE_LIST.includes(to.path) || getToken())
      return true
    return { path: '/login', query: { redirect: to.fullPath } }
  })
}
