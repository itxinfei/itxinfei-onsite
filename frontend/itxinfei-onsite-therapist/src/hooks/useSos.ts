import { ref } from 'vue'
import { sosAlert } from '@/api/safety'
import { errorMessage, getGps } from '@/utils/safety'

/**
 * 技师端一键呼救（08 §5.28 `POST /api/v1/therapist/safety/sos-alert`）。
 *
 * 用途：工作台浮动 SOS 与「我的 · 安全中心 → 一键呼救」两个入口共用同一套
 *      二次确认 + GPS 上报 + P0 工单回执逻辑（13 §19.1：同工程 ≥2 处同款交互
 *      必须抽公共逻辑，禁止两处各写一遍）。
 * 依赖：`@/api/safety` 的 `sosAlert`；`@/utils/safety` 的 `getGps`/`errorMessage`
 *      （GPS 取不到时返回空对象，由后端回退最近轨迹点，见 itxinfei-onsite-safety）。
 */
export function useSos() {
  /** 报警提交中：防连点重复触发 */
  const sosing = ref(false)

  function onSos() {
    if (sosing.value)
      return
    uni.showModal({
      title: '一键呼救',
      content: '确认发送报警？将上报实时位置并通知平台运营与默认紧急联系人（服务中订单才会创建 P0 工单）。',
      confirmText: '立即报警',
      success: async (res) => {
        if (!res.confirm)
          return
        sosing.value = true
        try {
          const resp = await sosAlert(await getGps())
          uni.showModal({
            title: '报警已发送',
            content: `${resp.message}（工单号 ${resp.ticketNo}）`,
            showCancel: false,
            confirmText: '知道了',
          })
        }
        catch (e) {
          console.error('提交一键报警失败:', e)
          uni.showToast({ icon: 'none', title: errorMessage(e, '报警提交失败，请稍后重试') })
        }
        finally {
          sosing.value = false
        }
      },
    })
  }

  return { sosing, onSos }
}
