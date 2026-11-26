/**
 * 验收页（G9 双确认）的数据与动作层。
 * 契约：08 §2.5 confirm-start / confirm-end；状态机见 25 §2.1（6a 仅为 logic 子态，DB 仍是 6）。
 * stage 0 = status 6 · confirm_status 0（待用户确认）→ confirm-start（6→6，仅 confirm_status 0→1）
 * stage 1 = status 6 · confirm_status 1（用户确认中）→ confirm-end（6→7）
 * stage 2 = status 7 或 confirm_status 2/3（已通过）
 */
import type { IOrderDetail, IOrderTrack } from '@/api/types/order'
import { computed, ref } from 'vue'
import { confirmEnd, confirmStart, getOrderDetail, getOrderTrack } from '@/api/order'
import { ORDER_STATUS } from '@/api/types/order'
import { formatPrice } from '@/utils'

export function useConfirm() {
  const orderNo = ref('')
  const loading = ref(false)
  const loadError = ref(false)
  const detail = ref<IOrderDetail | null>(null)
  const track = ref<IOrderTrack | null>(null)
  // 防重复提交：confirm-start / confirm-end 调用期间锁定（54 报告 U-P1-10）
  const submitting = ref(false)

  const toastRef = ref<{ show: (text: string) => void } | null>(null)

  function say(msg: string) {
    toastRef.value?.show(msg)
  }

  /** 验收阶段：-1 不在验收流程 / 0 待确认 / 1 验收中 / 2 已通过 */
  const stage = computed<-1 | 0 | 1 | 2>(() => {
    const s = detail.value?.status ?? -1
    const c = detail.value?.confirmStatus ?? 0
    if (s === ORDER_STATUS.COMPLETED || c >= 2)
      return 2
    if (s === ORDER_STATUS.PENDING_CONFIRM && c === 1)
      return 1
    if (s === ORDER_STATUS.PENDING_CONFIRM)
      return 0
    return -1
  })

  const bannerVariant = computed<'' | 'is-doing' | 'is-done'>(() => {
    if (stage.value === 1)
      return 'is-doing'
    if (stage.value === 2)
      return 'is-done'
    return ''
  })

  const bannerTitle = computed(() => {
    if (stage.value === 1)
      return '验收进行中'
    if (stage.value === 2)
      return '验收已通过'
    if (stage.value === -1)
      return '订单暂不支持验收'
    return '待您确认验收'
  })

  const bannerDesc = computed(() => {
    if (stage.value === 1)
      return '您已发起验收，请完成服务验收（确认服务结束）'
    if (stage.value === 2)
      return '订单已完成，可进入评价与结算流程'
    if (stage.value === -1)
      return '当前订单状态不在验收流程内，如有疑问请联系客服'
    return '技师已完成服务，请点击下方按钮开始验收'
  })

  /* ============ 订单 / 技师信息卡 ============ */
  const serviceName = computed(() => {
    const d = detail.value
    if (!d)
      return ''
    return d.duration ? `${d.serviceName} · ${d.duration}min` : (d.serviceName || '')
  })

  const techName = computed(() => track.value?.therapist?.name || '')

  const techInitial = computed(() => techName.value.slice(0, 1) || '技')

  const tagText = computed(() => {
    if (stage.value === 1)
      return '验收进行中'
    if (stage.value === 2)
      return '验收已通过'
    if (stage.value === -1)
      return detail.value?.statusLabel || '不可验收'
    return '待用户确认'
  })

  const tagClass = computed(() => {
    if (stage.value === 1 || stage.value === -1)
      return 'tag tag--warn'
    return 'tag tag--ok'
  })

  const amountText = computed(() => formatPrice(detail.value?.amount, true))

  /** 实际服务时段：取履约轨迹「服务开始(3) / 服务结束(4)」事件时间 */
  const serviceRange = computed(() => {
    const hm = (t?: string | null) => {
      const m = t?.match(/(\d{2}):(\d{2})/)
      return m ? `${m[1]}:${m[2]}` : ''
    }
    const points = track.value?.tracks ?? []
    const start = hm(points.find(t => t.eventType === 3)?.createdAt)
    const end = hm(points.find(t => t.eventType === 4)?.createdAt)
    if (start && end)
      return `${start} - ${end}`
    if (start)
      return `${start} 起`
    return '—'
  })

  /* ============ 阶段面板 / 时间轴 ============ */
  const flowRow2Active = computed(() => stage.value >= 1)

  const tlDoneTime = computed(() => {
    const t = (track.value?.tracks ?? []).find(x => x.eventType === 4)?.createdAt
    const m = t?.match(/(\d{2}):(\d{2})/)
    return m ? `${m[1]}:${m[2]} · 技师提交服务完成` : '技师提交服务完成'
  })

  const tlStartClass = computed(() => (stage.value >= 1 ? 'step-track__item is-done' : 'step-track__item is-todo'))
  const tlStartTime = computed(() => {
    const m = detail.value?.confirmStartTime?.match(/(\d{2}):(\d{2})/)
    return m ? `${m[1]}:${m[2]} · 用户发起验收` : '待发起'
  })
  const tlEndClass = computed(() => (stage.value === 2 ? 'step-track__item is-done' : 'step-track__item is-todo'))
  const tlEndTime = computed(() => {
    const m = detail.value?.confirmEndTime?.match(/(\d{2}):(\d{2})/)
    return m ? `${m[1]}:${m[2]} · 用户确认通过` : '超时将默认通过'
  })

  const barMainText = computed(() => {
    if (stage.value === 1)
      return '确认服务结束'
    if (stage.value === 2)
      return '验收完成'
    return '确认服务开始'
  })

  const barDisabled = computed(() => stage.value === 2 || submitting.value)

  /* ============ 数据加载 ============ */
  async function loadData() {
    if (!orderNo.value || loading.value)
      return
    loading.value = true
    loadError.value = false
    try {
      const [d, t] = await Promise.all([
        getOrderDetail(orderNo.value),
        getOrderTrack(orderNo.value).catch(() => null),
      ])
      detail.value = d
      track.value = t
    }
    catch (err) {
      console.error('加载验收订单失败', err)
      loadError.value = true
    }
    finally {
      loading.value = false
    }
  }

  /** 入参落定：返回 false 表示缺订单号，页面负责提示 */
  function prepare(no?: string): boolean {
    orderNo.value = no || ''
    if (!orderNo.value) {
      say('缺少订单号')
      return false
    }
    loadData()
    return true
  }

  /* ============ 交互 ============ */
  async function handleBarMain() {
    if (submitting.value || !detail.value)
      return
    if (stage.value !== 0 && stage.value !== 1)
      return
    submitting.value = true
    try {
      if (stage.value === 0) {
        await confirmStart(orderNo.value)
        say('已发起验收')
      }
      else {
        await confirmEnd(orderNo.value)
        say('服务已完成')
      }
      await loadData()
    }
    catch (err) {
      console.error('验收操作失败', err)
    }
    finally {
      submitting.value = false
    }
  }

  /** 安全工单：状态 6 不在 sos-alert 状态域（08 §5.28 / 05 ⑰ 唯一口径 status∈[2,5]），引导客服工单页 */
  function handleSafeOrder() {
    uni.navigateTo({ url: '/pages/complaint/index' })
  }

  /** 行程分享：需进行中订单，完成后引导客服工单 */
  function handleShare() {
    say('行程分享仅在服务进行中可用，如需帮助请联系客服')
  }

  function handleComplaint() {
    uni.navigateTo({ url: '/pages/complaint/index' })
  }

  return {
    orderNo,
    loading,
    loadError,
    detail,
    submitting,
    toastRef,
    stage,
    bannerVariant,
    bannerTitle,
    bannerDesc,
    serviceName,
    techName,
    techInitial,
    tagText,
    tagClass,
    amountText,
    serviceRange,
    flowRow2Active,
    tlDoneTime,
    tlStartClass,
    tlStartTime,
    tlEndClass,
    tlEndTime,
    barMainText,
    barDisabled,
    loadData,
    prepare,
    handleBarMain,
    handleSafeOrder,
    handleShare,
    handleComplaint,
  }
}
