import { ref } from 'vue'
import { onHide, onUnload } from '@dcloudio/uni-app'
import { reportFootprint } from '@/api/footprint'
import type { FootprintSource, FootprintTargetType } from '@/api/footprint'
import { useTokenStore } from '@/stores/token'
import { normalizeFootprintSource } from '@/utils/footprint'

/**
 * 浏览足迹上报（08 §2.9 `POST /api/v1/user/footprint`；幂等键 userId+type+targetId+date）。
 *
 * 为什么抽 hook：项目详情与技师详情两处都要「进页面计时、离页上报」，
 * 同工程 ≥2 处重复须复用（13 §19.1 / AGENTS §10）。
 *
 * 口径：
 * - 来源只认路由透传的 `source` 参数且必须落在 1-4 枚举内（utils/footprint.ts）；
 *   无法判定的入口（如普通列表）不传即不上报，不发明来源值。
 * - 未登录不上报（后端按 token 取 userId）。
 * - 停留时长按秒；`onHide`/`onUnload` 结算，只报一次（重复触发不重复计数）。
 *
 * 用法：
 *   const { arm } = useFootprintReport()
 *   onLoad((options) => arm(1, options?.id, options?.source)) // 1=项目 2=技师
 */
export function useFootprintReport() {
  const tokenStore = useTokenStore()

  const armed = ref(false)
  const reported = ref(false)

  let targetType: FootprintTargetType | null = null
  let targetId = ''
  let source: FootprintSource | null = null
  let startAt = 0

  /** 进入页面时布防：非法/缺失来源直接跳过（调用方无需分支判断） */
  function arm(type: FootprintTargetType, id: string | undefined, sourceRaw?: string | number | null): void {
    const normalized = normalizeFootprintSource(sourceRaw)
    if (!id || !normalized)
      return
    targetType = type
    targetId = id
    source = normalized
    startAt = Date.now()
    armed.value = true
    reported.value = false
  }

  /** 结算并上报本次停留时长（秒）；失败放行重试，由下一次离开再报 */
  async function flush(): Promise<void> {
    if (!armed.value || reported.value)
      return
    if (!tokenStore.hasLogin || !targetType || !targetId || !source)
      return
    reported.value = true
    const duration = Math.max(0, Math.round((Date.now() - startAt) / 1000))
    try {
      await reportFootprint({
        type: targetType,
        targetId,
        viewDuration: duration,
        source,
      })
    }
    catch (e) {
      console.error('上报浏览足迹失败:', e)
      reported.value = false
    }
  }

  onHide(() => {
    void flush()
  })
  onUnload(() => {
    void flush()
  })

  return { arm, flush }
}
