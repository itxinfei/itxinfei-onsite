/**
 * 开发期「游客直达」开关。
 *
 * 打开后所有「未登录 → 强制跳登录页」的守卫不再拦截，本地可以直接看页面 UI；
 * 数据层仍按未登录处理（演示数据、空态、只读反馈都保持原样），不做任何鉴权绕过：
 * 受保护接口照样 401，写操作照样失败。
 *
 * 生效条件（缺一不可，避免误伤线上）：
 *   1. `VITE_SKIP_LOGIN_GUARD=true`；
 *   2. 构建模式不是 production（`uni build --mode production` 一律关闭）。
 *
 * 开关位置：`env/.env.development`（本地，已被 .gitignore 排除），
 * 样例与说明见 `env/.env.example`。
 */
export const skipLoginGuard
  = import.meta.env.VITE_SKIP_LOGIN_GUARD === 'true' && import.meta.env.MODE !== 'production'

/** 是否允许未登录继续（true = 守卫放行） */
export function allowGuest(): boolean {
  return skipLoginGuard
}
