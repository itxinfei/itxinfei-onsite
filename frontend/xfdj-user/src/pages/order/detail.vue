<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onHide, onLoad, onPullDownRefresh, onShow, onUnload } from '@dcloudio/uni-app'
import EmptyState from '@/components/empty-state.vue'
import SosButton from '@/components/SosButton.vue'
import {
  cancelOrder,
  confirmEnd,
  getOrderDetail,
  getOrderTrack,
  refundApply,
  urgeOrder,
} from '@/api/order'
import type { IOrderDetail, IOrderTrack } from '@/api/types/order'
import { ORDER_STATUS } from '@/api/types/order'
import { formatPrice } from '@/utils'
import { callTherapist } from '@/utils/contact'
import DemoBadge from '@/components/demo-badge.vue'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'OrderDetail' })

definePage({
  style: {
    // 自绘 page-head（head-back/head-title/head-action），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '订单详情',
    enablePullDownRefresh: true,
  },
})

const orderNo = ref('')
const loading = ref(false)
// 网络失败与「订单不存在」区分展示，失败给重试入口
const loadError = ref(false)
// 防重复提交：催单接口调用期间锁定（54 报告 U-P1-10）
const urging = ref(false)
const detail = ref<IOrderDetail | null>(null)
const track = ref<IOrderTrack | null>(null)

const tokenStore = useTokenStore()

/**
 * 原型示例订单（c-order-detail.html：服务中）；字段限 OrderDetailResp / OrderTrackResp 契约。
 * 时间基于当前时间动态生成（服务开始 = 现在 - 20min），避免演示态计时出现巨大差值。
 */
function buildDemoData(): { detail: IOrderDetail, track: IOrderTrack } {
  const fmt = (d: Date) =>
    `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:00`
  const now = new Date()
  const start = new Date(now.getTime() - 20 * 60000)
  const arrive = new Date(start.getTime() - 15 * 60000)
  const depart = new Date(arrive.getTime() - 15 * 60000)
  const accept = new Date(depart.getTime() - 5 * 60000)
  const appoint = new Date(start.getTime() - 30 * 60000)
  const pt = (d: Date) => fmt(d)
  return {
    detail: {
      orderId: 'O202610260001',
      orderNo: 'XF202610260001',
      status: ORDER_STATUS.IN_SERVICE,
      statusLabel: '服务中',
      serviceId: 'S20260001',
      serviceName: '中式全身推拿',
      duration: 90,
      amount: '16800',
      travelFee: '0',
      discountAmount: '0',
      payAmount: '16800',
      appointTime: pt(appoint),
      therapistId: 'T20260001',
      merchantId: 'M20260001',
      addressSnapshot: '湖北省武汉市洪山区（演示地址）',
      userRemark: null,
      cancelReason: null,
      payTime: pt(accept),
      createdAt: pt(accept),
    },
    track: {
      orderNo: 'XF202610260001',
      status: ORDER_STATUS.IN_SERVICE,
      therapist: {
        id: 'T20260001',
        name: '王师傅',
        avatar: '/static/proto/avatars/tech-senior.jpg',
        mobileMask: '138****0000',
      },
      tracks: [
        { eventType: 0, eventTypeLabel: '已接单', longitude: null, latitude: null, snapshotImage: null, createdAt: pt(accept) },
        { eventType: 1, eventTypeLabel: '技师出发', longitude: null, latitude: null, snapshotImage: null, createdAt: pt(depart) },
        { eventType: 2, eventTypeLabel: '已到达', longitude: null, latitude: null, snapshotImage: null, createdAt: pt(arrive) },
        { eventType: 3, eventTypeLabel: '服务开始', longitude: null, latitude: null, snapshotImage: null, createdAt: pt(start) },
      ],
      currentLocation: null,
    },
  }
}

/** true = 当前渲染的是原型示例数据（未登录 / 接口失败） */
const isDemo = ref(false)

function useDemo(reason: string) {
  const demo = buildDemoData()
  detail.value = demo.detail
  track.value = demo.track
  loadError.value = false
  isDemo.value = true
  console.warn('订单详情回落原型示例数据：', reason)
}

/** 演示态拦截业务动作（与 order/list 演示态口径一致） */
function demoGuard(): boolean {
  if (!isDemo.value)
    return false
  say('当前为演示数据，登录后操作')
  return true
}

// 轻提示 toast（与全站口径一致：1900ms 自动消失）
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

async function loadData() {
  if (!orderNo.value || isDemo.value)
    return
  // 未登录直接展示原型示例（与 order/list 同口径），避免空等接口超时
  if (!tokenStore.hasLogin) {
    useDemo('未登录')
    return
  }
  loading.value = true
  loadError.value = false
  try {
    const [d, t] = await Promise.all([
      getOrderDetail(orderNo.value),
      getOrderTrack(orderNo.value).catch(() => null),
    ])
    detail.value = d
    track.value = t
    isDemo.value = false
  }
  catch (err) {
    console.error('加载订单详情失败', err)
    useDemo('接口不可用')
    say('订单详情加载失败，已显示示例订单')
  }
  finally {
    loading.value = false
  }
}

// ---- 状态（唯一权威 25 v1.13 §1.1：0-13，6a 为 status=6 + confirm_status=1 子态） ----
const status = computed(() => detail.value?.status ?? -1)

const STATE_TEXT: Record<number, { title: string, sub: string }> = {
  [ORDER_STATUS.PENDING_PAY]: { title: '待支付', sub: '请在 15 分钟内完成支付，超时自动取消' },
  [ORDER_STATUS.PENDING_ACCEPT]: { title: '待接单', sub: '等待商户指派技师' },
  [ORDER_STATUS.DISPATCHED]: { title: '已派单', sub: '技师已接单，等待出发' },
  [ORDER_STATUS.DEPARTED]: { title: '技师出发', sub: '技师正在赶来，请保持电话畅通' },
  [ORDER_STATUS.ARRIVED]: { title: '已到达', sub: '技师已到达服务地址' },
  [ORDER_STATUS.IN_SERVICE]: { title: '服务中', sub: '技师正在为您提供服务' },
  [ORDER_STATUS.PENDING_CONFIRM]: { title: '待用户确认', sub: '服务结束 · 请确认完成（24h 超时默认通过）' },
  [ORDER_STATUS.COMPLETED]: { title: '已完成', sub: '订单已完成，期待您的评价' },
  [ORDER_STATUS.SETTLEMENT_PENDING]: { title: '待分账', sub: '订单已完成，平台结算中' },
  [ORDER_STATUS.AFTER_SALE]: { title: '售后中', sub: '售后处理中，请耐心等待' },
  [ORDER_STATUS.REFUNDING]: { title: '退款中', sub: '退款已受理，等待微信退款回调' },
  [ORDER_STATUS.REFUNDED]: { title: '已退款', sub: '退款已到账' },
  [ORDER_STATUS.CANCELLED]: { title: '已取消', sub: '订单已取消' },
  [ORDER_STATUS.SETTLED]: { title: '已分账', sub: '订单已完成结算' },
}

const stateHead = computed(() => STATE_TEXT[status.value] ?? { title: '订单详情', sub: '' })

/** 一键报警状态域（08 §5.28 / 05 ⑰：仅 status∈[2,5]；状态 6+ 走客服工单分流） */
const SOS_AVAILABLE_STATUS: number[] = [ORDER_STATUS.DISPATCHED, ORDER_STATUS.DEPARTED, ORDER_STATUS.ARRIVED, ORDER_STATUS.IN_SERVICE]
const sosDisabled = computed(() => !SOS_AVAILABLE_STATUS.includes(status.value))
const showTimer = computed(() => status.value === ORDER_STATUS.IN_SERVICE)
// 态 5 用运行图标，其余用完成勾（对齐原型 setState 的 ICON_RUN / ICON_CHECK 切换）
const stateIcon = computed(() =>
  status.value === ORDER_STATUS.PENDING_CONFIRM || status.value >= ORDER_STATUS.COMPLETED
    ? '/static/proto/icons/i-48.svg'
    : '/static/proto/icons/i-52.svg',
)

// ---- 服务计时（态 5）：起点取履约轨迹「服务开始」事件，无轨迹时归零 ----
// computed 依赖 Date.now() 不会自动重算，需响应式 now 由 interval 每秒驱动
const now = ref(Date.now())
let tickTimer: ReturnType<typeof setInterval> | undefined

onShow(() => {
  now.value = Date.now()
  tickTimer = setInterval(() => {
    now.value = Date.now()
  }, 1000)
})

onHide(stopTick)
onUnload(stopTick)

function stopTick() {
  if (tickTimer) {
    clearInterval(tickTimer)
    tickTimer = undefined
  }
}

const timerText = computed(() => {
  const start = track.value?.tracks?.find(t => t.eventType === 3)?.createdAt
  let sec = 0
  if (start) {
    const t = Date.parse(start.replace(' ', 'T'))
    if (!Number.isNaN(t))
      sec = Math.max(0, Math.floor((now.value - t) / 1000))
  }
  const hh = String(Math.floor(sec / 3600)).padStart(2, '0')
  const mm = String(Math.floor((sec % 3600) / 60)).padStart(2, '0')
  const ss = String(sec % 60).padStart(2, '0')
  return `${hh}:${mm}:${ss}`
})

// ---- 履约信息 ----
const therapist = computed(() => track.value?.therapist ?? null)

// "2026-10-26 19:00:00.000" -> "10-26 19:00"
function mdTime(s?: string | null) {
  if (!s)
    return ''
  const m = s.match(/(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})/)
  return m ? `${m[2]}-${m[3]} ${m[4]}:${m[5]}` : s
}
function hm(s?: string | null) {
  if (!s)
    return ''
  const m = s.match(/(\d{2}):(\d{2})/)
  return m ? `${m[1]}:${m[2]}` : s
}

const fulfillSub = computed(() => {
  if (!detail.value)
    return ''
  return `${detail.value.serviceName} ${detail.value.duration} 分钟 · ${mdTime(detail.value.appointTime)}`
})

const timeRange = computed(() => {
  if (!detail.value?.appointTime)
    return '-'
  const start = hm(detail.value.appointTime)
  const m = detail.value.appointTime.match(/(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})/)
  if (!m)
    return start
  const end = new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]), Number(m[4]), Number(m[5]))
  end.setMinutes(end.getMinutes() + Number(detail.value.duration || 0))
  return `${start} - ${String(end.getHours()).padStart(2, '0')}:${String(end.getMinutes()).padStart(2, '0')}`
})

// ---- 地址快照解析 ----
const addressText = computed(() => {
  if (!detail.value?.addressSnapshot)
    return '-'
  try {
    const snap = JSON.parse(detail.value.addressSnapshot)
    return [snap.province, snap.city, snap.district, snap.detail].filter(Boolean).join('')
  }
  catch {
    return detail.value.addressSnapshot
  }
})

// ---- 履约进度时间轴（4 节点固定，按状态 + 轨迹时间渲染） ----
const timelineNodes = computed(() => {
  const s = status.value
  const times = track.value?.tracks ?? []
  const at = (type: number) => mdTime(times.find(t => t.eventType === type)?.createdAt)
  const appoint = hm(detail.value?.appointTime)
  const dur = Number(detail.value?.duration || 0)
  let end = appoint
  if (appoint) {
    const m = detail.value!.appointTime.match(/(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})/)
    if (m) {
      const d = new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]), Number(m[4]), Number(m[5]))
      d.setMinutes(d.getMinutes() + dur)
      end = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
    }
  }
  return [
    {
      key: 'accept',
      state: s >= ORDER_STATUS.DISPATCHED ? 'is-done' : 'is-pending',
      title: '技师已接单',
      time: at(0) || '等待接单',
    },
    {
      key: 'arrive',
      state: s >= ORDER_STATUS.ARRIVED ? 'is-done' : 'is-pending',
      title: '技师已到达',
      time: at(2) || '等待出发',
    },
    {
      key: 'start',
      state: s >= ORDER_STATUS.PENDING_CONFIRM ? 'is-done' : (s === ORDER_STATUS.IN_SERVICE ? 'is-now' : 'is-pending'),
      title: '服务开始',
      // 原型态 5 当前节点时间后缀「· 进行中」
      time: (() => {
        const t = at(3)
        if (t)
          return s === ORDER_STATUS.IN_SERVICE ? `${t} · 进行中` : t
        return s >= ORDER_STATUS.IN_SERVICE ? '进行中' : '等待开始'
      })(),
    },
    {
      key: 'end',
      state: s >= ORDER_STATUS.COMPLETED ? 'is-done' : 'is-pending',
      title: '服务结束',
      time: s >= ORDER_STATUS.COMPLETED ? (at(4) || '已完成') : `预计 ${end}`,
    },
  ]
})

// ---- 操作按钮区（按态动态；5/6 两组对齐原型，其余态按 25 状态机扩展） ----
interface ActionBtn { key: string, label: string, cls: string, handler: () => void }

function goPay() {
  if (demoGuard())
    return
  uni.navigateTo({ url: `/pages/order/pay?orderNo=${orderNo.value}` })
}

function handleBack() {
  uni.navigateBack()
}

function handleContact() {
  if (demoGuard())
    return
  void callTherapist(orderNo.value)
}

function handleIm() {
  say('IM 联系暂未开放，后续版本接入')
}

function handleExtend() {
  // 05 §7 第 7 批：商户代客发起加钟不做；extend 仅技师侧发起，C 端走 extend-confirm 补差
  say('加钟由技师发起，请等待技师操作')
}

function handleTicket() {
  say('提交安全工单并通知紧急联系人')
}

function handleService() {
  say('在线客服暂未开放，后续版本接入')
}

function goReview() {
  if (!detail.value || demoGuard())
    return
  uni.navigateTo({
    url: `/pages/review/submit?orderId=${detail.value.orderId}&orderNo=${orderNo.value}&serviceName=${encodeURIComponent(detail.value.serviceName)}`,
  })
}

async function handleCancel() {
  if (demoGuard())
    return
  uni.showModal({
    title: '取消订单',
    content: '确定取消该订单吗？未支付订单取消无需退款。',
    editable: true,
    placeholderText: '请输入取消原因',
    success: async (res) => {
      if (res.confirm) {
        const reason = res.content || '用户主动取消'
        try {
          await cancelOrder(orderNo.value, reason)
          uni.showToast({ title: '订单已取消', icon: 'success' })
          loadData()
        }
        catch (err) {
          console.error('取消失败', err)
        }
      }
    },
  })
}

async function handleUrge() {
  if (urging.value || demoGuard())
    return
  urging.value = true
  try {
    const res = await urgeOrder(orderNo.value)
    uni.showToast({
      title: res.urgeCount > 1 ? `已催单${res.urgeCount}次` : '催单成功',
      icon: 'success',
    })
  }
  catch (err) {
    console.error('催单失败', err)
  }
  finally {
    urging.value = false
  }
}

async function handleConfirm() {
  if (demoGuard())
    return
  uni.showModal({
    title: '确认完成',
    content: '确认本次服务已完成？',
    success: async (res) => {
      if (res.confirm) {
        try {
          // 08 §2.5：confirm-end 幂等兜底（confirm_status=0 自动补发 confirm-start），6/6a 语义等价
          await confirmEnd(orderNo.value)
          uni.showToast({ title: '服务已完成', icon: 'success' })
          loadData()
        }
        catch (err) {
          console.error('确认完成失败', err)
        }
      }
    },
  })
}

const actionButtons = computed<ActionBtn[]>(() => {
  const s = status.value
  const quiet = 'btn btn--quiet'
  if (s === ORDER_STATUS.PENDING_PAY)
    return [{ key: 'pay', label: '去支付', cls: 'btn btn--block-primary', handler: goPay }, { key: 'cancel', label: '取消订单', cls: quiet, handler: handleCancel }]
  if (s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.DEPARTED)
    return [{ key: 'urge', label: '催单', cls: quiet, handler: handleUrge }, { key: 'cancel', label: '取消订单', cls: quiet, handler: handleCancel }]
  if (s === ORDER_STATUS.ARRIVED)
    return [{ key: 'contact', label: '联系技师', cls: quiet, handler: handleContact }, { key: 'refund', label: '申请退款', cls: quiet, handler: openRefund }]
  if (s === ORDER_STATUS.IN_SERVICE)
    return [{ key: 'contact', label: '联系技师', cls: quiet, handler: handleContact }, { key: 'extend', label: '加钟 +30min', cls: 'btn btn--block-warn', handler: handleExtend }]
  if (s === ORDER_STATUS.PENDING_CONFIRM)
    return [{ key: 'confirm', label: '确认完成', cls: 'btn btn--block-primary', handler: handleConfirm }, { key: 'refund', label: '申请退款', cls: quiet, handler: openRefund }]
  if (s === ORDER_STATUS.COMPLETED)
    return [{ key: 'review', label: '去评价', cls: 'btn btn--block-primary', handler: goReview }, { key: 'refund', label: '申请退款', cls: quiet, handler: openRefund }]
  if (s >= ORDER_STATUS.SETTLEMENT_PENDING && s <= ORDER_STATUS.REFUNDED)
    return [{ key: 'refund', label: '申请退款', cls: quiet, handler: openRefund }, { key: 'ticket', label: '客服工单', cls: quiet, handler: handleTicket }]
  if (s === ORDER_STATUS.CANCELLED)
    return []
  return [{ key: 'service', label: '联系客服', cls: quiet, handler: handleService }]
})

// ---- 退款申请弹窗 ----
const refundVisible = ref(false)
const refundReason = ref('')

function openRefund() {
  if (demoGuard())
    return
  refundReason.value = ''
  refundVisible.value = true
}

async function submitRefund() {
  if (!refundReason.value.trim()) {
    uni.showToast({ title: '请填写退款原因', icon: 'none' })
    return
  }
  try {
    const res = await refundApply(orderNo.value, { reason: refundReason.value.trim() })
    refundVisible.value = false
    uni.showModal({
      title: '退款申请已提交',
      content: `退款单号：${res.refundNo}\n退款金额：${formatPrice(res.refundAmount, true)}\n等待审核处理`,
      showCancel: false,
    })
    loadData()
  }
  catch (err) {
    console.error('退款申请失败', err)
  }
}

onLoad((options) => {
  orderNo.value = options?.orderNo || ''
  loadData()
})

onPullDownRefresh(async () => {
  await loadData()
  uni.stopPullDownRefresh()
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">订单详情</text>

    <!-- 顶栏：返回 + 标题 + 客服（原型 @page-head） -->
    <app-page-head title="订单详情" @back="handleBack">
      <template #right>
        <view class="head-action" @tap="handleService" hover-class="press-hover" hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-57.svg" mode="aspectFit" />
          客服
        </view>
      </template>
    </app-page-head>

    <!-- 演示数据角标（56 §5-Q3 甲：未登录/接口不可用时展示原型示例数据） -->
    <view v-if="isDemo" class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">未登录或接口不可用，当前展示原型示例订单</text>
    </view>

    <view v-if="loading && !detail" class="loading-wrap">
      <text class="loading-text">加载中...</text>
    </view>

    <template v-if="detail">
      <!-- ① 订单态头部 -->
      <view class="state-head" aria-label="订单状态">
        <view class="state-head__top">
          <view class="state-dot">
            <image class="icon" :src="stateIcon" mode="aspectFit" />
          </view>
          <view class="state-head__text">
            <text class="state-head__title">{{ stateHead.title }}</text>
            <text class="state-head__sub">{{ stateHead.sub }}</text>
          </view>
          <text v-if="showTimer" class="state-head__timer">{{ timerText }}</text>
        </view>
        <view class="state-head__orderno">
          订单号 <text class="b">{{ detail.orderNo }}</text>
        </view>
      </view>

      <!-- ② 履约信息区 -->
      <view v-if="therapist" class="fulfill-card" aria-label="履约信息">
        <view class="fulfill-top">
          <view class="avatar">
            <image :src="therapist.avatar || '/static/images/default-avatar.png'" mode="aspectFill" />
          </view>
          <view class="fulfill-who">
            <text class="fulfill-who__name">{{ therapist.name }}</text>
            <text class="fulfill-who__sub">{{ fulfillSub }}</text>
          </view>
          <view class="fulfill-actions">
            <view class="icon-btn" aria-label="虚拟号拨号联系技师" @tap="handleContact" hover-class="press-hover" hover-stay-time="80">
              <image class="icon" src="/static/proto/icons/i-phone.svg" mode="aspectFit" />
            </view>
            <view class="icon-btn" aria-label="IM 联系暂未开放，后续版本接入" @tap="handleIm" hover-class="press-hover" hover-stay-time="80">
              <image class="icon" src="/static/proto/icons/i-im.svg" mode="aspectFit" />
            </view>
          </view>
        </view>
        <view class="fulfill-meta">
          <view>服务地址 <text class="b">{{ addressText }}</text></view>
          <view>预约时段 <text class="b">{{ timeRange }}</text></view>
        </view>
      </view>

      <!-- ③ 实时地图追踪区（M1 静态原型口径：固定展示，真实定位后续接入） -->
      <view class="map-card" aria-label="技师实时位置">
        <view class="map-canvas">
          <svg viewBox="0 0 320 200" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
            <defs>
              <pattern id="mapGrid" width="26" height="26" patternUnits="userSpaceOnUse">
                <path d="M26 0H0V26" fill="none" stroke="oklch(88% 0.02 150 / 0.5)" stroke-width="1" />
              </pattern>
            </defs>
            <rect width="320" height="200" fill="url(#mapGrid)" />
            <rect x="20" y="30" width="90" height="56" rx="6" fill="var(--color-rule-strong)" />
            <rect x="130" y="24" width="70" height="66" rx="6" fill="var(--color-rule)" />
            <rect x="220" y="40" width="86" height="50" rx="6" fill="var(--color-rule-strong)" />
            <rect x="30" y="120" width="80" height="60" rx="6" fill="var(--color-rule)" />
            <rect x="140" y="112" width="66" height="70" rx="6" fill="var(--color-rule-strong)" />
            <path d="M0 100 H320 M150 0 V200" stroke="var(--color-paper)" stroke-width="10" stroke-linecap="round" />
            <path d="M180 60 C 200 80, 160 95, 180 130" fill="none" stroke="var(--color-accent)" stroke-width="3" stroke-dasharray="6 5" stroke-linecap="round" />
            <circle cx="180" cy="130" r="7" fill="var(--color-icon-blue)" />
            <circle cx="180" cy="130" r="12" fill="color-mix(in oklab, var(--color-icon-blue) 22%, transparent)" />
            <circle cx="180" cy="60" r="7" fill="var(--color-accent)" />
            <circle cx="180" cy="60" r="12" fill="color-mix(in oklab, var(--color-accent) 28%, transparent)" />
          </svg>
          <view class="map-overlay">
            <!-- 用 view 而非 text：uni-text 编译后内部会多一层匿名 span 包裹，
                 破坏 inline-flex 的子项排列（pill 会被压扁折行） -->
            <view class="map-pill">
              <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />距您<text class="b">0.5 km</text>
            </view>
            <view class="map-pill">
              预计 <text class="b">12 min</text> 后到达
            </view>
          </view>
        </view>
        <view class="map-foot">
          <view class="btn btn--quiet" @tap="say('刷新技师实时位置')" hover-class="press-hover" hover-stay-time="80">
            刷新位置
          </view>
          <view class="btn btn--quiet" @tap="say('查看完整路线规划')" hover-class="press-hover" hover-stay-time="80">
            查看路线
          </view>
        </view>
      </view>

      <!-- ④ 履约进度时间轴 -->
      <view class="timeline-card" aria-label="履约进度">
        <view class="step-track">
          <view
            v-for="node in timelineNodes"
            :key="node.key"
            class="step-track__item"
            :class="node.state"
          >
            <view class="step-track__dot">
              <image v-if="node.state === 'is-done'" class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
              <image v-else-if="node.state === 'is-now'" class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
              <image v-else class="icon" src="/static/proto/icons/i-dot.svg" mode="aspectFit" />
            </view>
            <view class="step-track__body">
              <text class="step-track__title">{{ node.title }}</text>
              <text class="step-track__time">{{ node.time }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- ⑤ 费用结算卡 -->
      <view class="fee-card" aria-label="费用结算">
        <view class="fee-line">
          <text>{{ detail.serviceName }} {{ detail.duration }} 分钟</text><text class="b">{{ formatPrice(detail.amount, true) }}</text>
        </view>
        <view class="fee-line">
          <text @tap="say('出行费规则按项目配置，以项目详情为准')" hover-class="press-hover" hover-stay-time="80">出行费（0.8km × 10 元/km）</text><text class="b">{{ formatPrice(detail.travelFee, true) }}</text>
        </view>
        <view class="fee-line">
          <text>优惠</text><text class="b">−{{ formatPrice(detail.discountAmount, true) }}</text>
        </view>
        <view class="fee-line is-total">
          <text>下单实付</text><text class="b">{{ formatPrice(detail.payAmount, true) }}</text>
        </view>
        <view v-if="detail.payTime" class="fee-paid">
          <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />下单已全额预付
        </view>
      </view>

      <!-- ⑥ 操作按钮区（按态动态） -->
      <view v-if="actionButtons.length" class="action-card" aria-label="订单操作">
        <view class="action-grid">
          <view
            v-for="btn in actionButtons"
            :key="btn.key"
            :class="btn.cls"
            @tap="btn.handler"
            hover-class="press-hover"
            hover-stay-time="80"
          >
            {{ btn.label }}
          </view>
        </view>
      </view>

      <!-- ⑦ 安全保障区（常驻） -->
      <view class="safety-card" aria-label="安全保障">
        <view class="safety-row">
          <view class="safety-icon">
            <svg viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M12 3l7 3v5c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6l7-3Z" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round" /><path d="m9 12 2 2 4-4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" /></svg>
          </view>
          <view class="safety-text">
            <text class="safety-title">平台担保 · 隐私保护 · 轨迹追踪</text>
            <text class="safety-sub">紧急情况可一键报警，全程留痕</text>
          </view>
        </view>
        <view class="safety-actions">
          <SosButton class="btn btn--sos" :disabled="sosDisabled">
            一键报警
          </SosButton>
          <view class="btn btn--quiet" @tap="handleTicket" hover-class="press-hover" hover-stay-time="80">
            客服工单
          </view>
        </view>
      </view>
    </template>

    <!-- 网络失败：可重试，不再与「订单不存在」共用同一空文案 -->
    <EmptyState
      v-if="loadError"
      icon="no-content"
      text="订单加载失败"
      subtext="请检查网络后重试"
    >
      <template #action>
        <view class="empty-state__btn" @tap="loadData" hover-class="press-hover" hover-stay-time="80">
          重新加载
        </view>
      </template>
    </EmptyState>

    <view v-else-if="!loading && !detail" class="empty-state">
      <text>订单不存在或已删除</text>
    </view>

    <!-- 退款弹窗 -->
    <view v-if="refundVisible" class="modal-mask" @tap="refundVisible = false">
      <view class="modal-content" @tap.stop>
        <text class="modal-title">申请退款</text>
        <textarea
          v-model="refundReason"
          class="modal-textarea"
          placeholder="请输入退款原因（必填）"
          :maxlength="500"
        />
        <view class="modal-actions">
          <view class="btn btn--quiet" @tap="refundVisible = false" hover-class="press-hover" hover-stay-time="80">
            取消
          </view>
          <view class="btn btn--block-primary" @tap="submitRefund" hover-class="press-hover" hover-stay-time="80">
            提交申请
          </view>
        </view>
      </view>
    </view>

    <!-- 轻提示 toast -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · C 端订单详情 · 口径唯一来源 docs/prototypes/c-order-detail.html <style>
 * 共享类（.page-head/.head-row/.head-title/.head-action/.head-back/.avatar/.icon-btn/
 * .btn/.btn--quiet/.fee-line/.step-track/.timeline-card）已迁全局 style/，此处只写页面私有组件。 */

.state-head {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.state-head__top {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.state-dot {
  display: grid;
  flex: none;
  place-items: center;
  width: 40px;
  height: 40px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.state-dot .icon {
  width: var(--icon-md);
  height: var(--icon-md);
}

/* 原型为匿名 div（flex item）；显式 flex:1 + min-width:0 保证长标题不顶开 timer */
.state-head__text {
  flex: 1;
  min-width: 0;
}

.state-head__title {
  display: block;
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink-deep);
}

.state-head__sub {
  display: block;
  margin-top: var(--space-3xs);
  font-size: var(--text-sm);
  color: var(--color-muted);
}

.state-head__timer {
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-xl);
  font-weight: 700;
  color: var(--color-accent-ink);
  font-variant-numeric: tabular-nums;
}

.state-head__orderno {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-rule);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

/* 原型 <b> 走 app.css:9 strong,b{font-weight:600}，vue 用 .b 需显式补齐字重与数字字体 */
.state-head__orderno .b,
.fulfill-meta .b {
  font-family: var(--font-num);
  font-weight: 600;
}

/* uni-text 默认 inline：时间轴标题与时间需显式 block，否则两行并排使卡片矮一截 */
.step-track__title,
.step-track__time {
  display: block;
}

.state-head__orderno .b {
  color: var(--color-ink);
}

/* ── 履约信息区 ── */
.fulfill-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.fulfill-top {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.fulfill-top .avatar {
  width: 48px;
  height: 48px;
}

.fulfill-who {
  flex: 1;
  min-width: 0;
}

.fulfill-who__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.fulfill-who__sub {
  display: block;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.fulfill-actions {
  display: flex;
  gap: var(--space-2xs);
}

.fulfill-actions .icon-btn {
  width: 34px;
  height: 34px;

  /* 热区：34×34 → 44×44（09 §1.4.18 透明 ::after 外扩，视觉零变化） */
  &::after {
    content: '';
    position: absolute;
    inset: -5px;
    border-radius: inherit;
  }
}

.fulfill-actions .icon-btn .icon {
  width: 18px;
  height: 18px;
}

.fulfill-meta {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-rule);
}

.fulfill-meta > view {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.fulfill-meta .b {
  color: var(--color-ink);
}

/* ── 实时地图追踪区 ── */
.map-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  overflow: hidden;
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.map-canvas {
  position: relative;
  height: 200px;
  background: var(--color-hero-bg);
}

.map-canvas > svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}

.map-overlay {
  position: absolute;
  right: var(--space-sm);
  bottom: var(--space-sm);
  left: var(--space-sm);
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
}

.map-pill {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  align-self: flex-start;
  padding: var(--space-3xs) var(--space-sm);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-ink);
  background: var(--glass-bg-strong);
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-card);
  backdrop-filter: blur(var(--glass-blur));
}

.map-pill .icon {
  width: 12px;
  height: 12px;
}

.map-pill .b {
  display: block;
  font-family: var(--font-num);
  color: var(--color-accent-ink);
}

.map-foot {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--space-md);
  border-top: 1px solid var(--color-rule);
}

.map-foot .btn {
  flex: 1;
  min-width: 0;
}

/* ── 费用结算卡 ── */
.fee-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.fee-card .fee-line {
  display: flex;
  align-items: center;
}

.fee-card .fee-line > text:first-child {
  flex: 1;
  min-width: 0;
}

.fee-paid {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-success-text);
}

.fee-paid .icon {
  width: 14px;
  height: 14px;
}

/* ── 操作按钮区 ── */
.action-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-sm);
}

.action-grid .btn {
  width: 100%;
}

.btn--block-primary {
  font-weight: 700;
  color: var(--color-on-accent);
  background: var(--color-accent);
  border-color: var(--color-accent);
}

.btn--block-warn {
  font-weight: 700;
  /* 白字压 --color-orange-deep 仅 2.6:1 不达标，改深珊瑚 --color-alert-strong（白字 4.88），口径同 .btn--sos */
  color: var(--color-ink-inverse);
  background: var(--color-alert-strong);
  border-color: transparent;
}

/* ── 安全保障区 ── */
.safety-card {
  margin: var(--space-sm) var(--page-gutter) var(--space-xl);
  padding: var(--space-md);
  background: var(--color-card-green);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.safety-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.safety-icon {
  display: grid;
  flex: none;
  place-items: center;
  width: 40px;
  height: 40px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.safety-icon svg {
  width: var(--icon-md);
  height: var(--icon-md);
}

.safety-text {
  flex: 1;
  min-width: 0;
}

.safety-title {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

/* 原型为匿名 div 内的裸 <span>（inline，行盒随父级 16px/1.6 = 25.6），
 * 故此处保持 inline，不能 block，否则 safety-row 高度少 6.4px */
.safety-sub {
  display: inline;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.safety-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.btn--sos {
  font-weight: 700;
  color: var(--color-ink-inverse);
  background: var(--color-alert-strong);
  border-color: transparent;
}

/* ── 加载 / 空态 ── */
.loading-wrap {
  display: flex;
  justify-content: center;
  padding-top: var(--space-4xl);
}

.loading-text {
  font-size: var(--text-md);
  color: var(--color-muted);
}

/* ── 退款弹窗 ── */
.modal-mask {
  position: fixed;
  inset: 0;
  z-index: var(--z-modal);
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.5);
}

.modal-content {
  /* fixed 视口弹窗不用 rpx（宽窗口会随视口放大失真），300px 上限并留出两侧 lg 间距 */
  width: min(300px, calc(100vw - var(--space-lg) * 2));
  padding: var(--space-lg);
  background: var(--color-paper);
  border-radius: var(--radius-card);
}

.modal-title {
  font-size: var(--text-base);
  font-weight: 600;
  color: var(--color-ink);
  text-align: center;
}

.modal-textarea {
  width: 100%;
  height: 100px;
  margin-top: var(--space-sm);
  padding: var(--space-snug);
  font-size: var(--text-sm);
  background: var(--color-page-bg);
  border-radius: var(--radius-2xs);
}

.modal-actions {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-md);
}

.modal-actions .btn {
  flex: 1;
  padding: var(--space-snug) 0;
  font-size: var(--text-md);
  text-align: center;
  border-radius: var(--radius-pill);
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：订单详情各区块加载即错峰轻升（仅一次）。
 * 点按反馈：顶栏操作、功能钮、底部按钮按下微缩，过渡走令牌。 */
@keyframes od-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > section,
.app > .order-progress {
  animation: od-rise var(--dur-long) var(--ease-out) both;
}

.app > section:nth-of-type(1) {
  animation-delay: 0ms;
}
.app > section:nth-of-type(2) {
  animation-delay: 60ms;
}
.app > section:nth-of-type(3) {
  animation-delay: 120ms;
}
.app > section:nth-of-type(4) {
  animation-delay: 180ms;
}

.head-action,
.icon-btn,
.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
  }
}

.btn--primary:active,
.btn--sos:active {
  box-shadow: var(--shadow-btn-press);
}
</style>
