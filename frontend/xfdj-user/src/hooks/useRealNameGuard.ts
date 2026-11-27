import { useTokenStore } from '@/stores/token'
import { useUserStore } from '@/stores/user'
import { isRealNameVerified } from '@/utils/realname'

/**
 * 下单前实名强校验守卫（30 §1.3.1「首次下单前必填信息（实名强校验）」）。
 *
 * 口径：`realName` 非空 = 已实名（O-121，见 utils/realname.ts）。
 * 行为：未登录 → 放行（由各自页面的登录跳转处理）；本地无实名数据时先拉一次 `GET /user/profile`；
 * 仍未实名 → 弹拦截窗（标题/正文/按钮照 30 §1.3.1），「立即认证」跳 `/pages/realname/index`。
 *
 * 为什么抽 hook：下单入口有 5 处（项目详情 / 技师详情三处 / 技师列表 / 确认订单提交），
 * 同工程 ≥2 处重复须复用（13 §19.1）。判定逻辑本身在 utils/realname.ts，便于单测。
 *
 * 用法：
 *   const { ensureRealName } = useRealNameGuard()
 *   async function onSubmit() {
 *     if (!(await ensureRealName())) return
 *     // ...继续下单
 *   }
 */
export function useRealNameGuard() {
  const tokenStore = useTokenStore()
  const userStore = useUserStore()

  /** 拦截弹窗：无论确认还是取消都返回 false（调用方中止下单） */
  function showRealNameModal(): void {
    uni.showModal({
      title: '请先完成实名认证',
      content: '为保障您的人身与财产安全，心飞到家要求所有用户完成公安实名认证后才能下单。您的信息仅用于实时比对，平台不留存原件。',
      confirmText: '立即认证',
      cancelText: '取消',
      success: (res) => {
        if (res.confirm)
          uni.navigateTo({ url: '/pages/realname/index' })
      },
    })
  }

  /**
   * 确认已实名；未实名时弹拦截窗并返回 false。
   * 接口失败按 fail-closed 处理（合规强校验宁可误阻，不可绕过）。
   */
  async function ensureRealName(): Promise<boolean> {
    // 未登录：交给页面既有的登录跳转，守卫不代拦
    if (!tokenStore.hasLogin)
      return true

    let verified = isRealNameVerified(userStore.userInfo)
    if (!verified) {
      try {
        const info = await userStore.fetchUserInfo()
        verified = isRealNameVerified(info)
      }
      catch (e) {
        console.error('实名状态校验失败：', e)
        uni.showToast({ title: '无法确认实名状态，请稍后重试', icon: 'none' })
        return false
      }
    }
    if (verified)
      return true

    showRealNameModal()
    return false
  }

  return { ensureRealName }
}
