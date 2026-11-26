<script lang="ts" setup>
import { allowGuest } from '@/utils/guest'
import { computed, ref } from 'vue'
import { onHide, onLoad, onPullDownRefresh, onShow, onUnload } from '@dcloudio/uni-app'
import EmptyState from '@/components/empty-state.vue'
import DemoBadge from '@/components/demo-badge.vue'
import { getOrderDetail, getOrderTrack, refundApply } from '@/api/order'
import type { IOrderDetail, IOrderTrack } from '@/api/types/order'
import { ORDER_STATUS } from '@/api/types/order'
import { formatPrice } from '@/utils'
import { useTokenStore } from '@/stores/token'
import OrderStateHead from './_components/order-state-head.vue'
import OrderFulfill from './_components/order-fulfill.vue'
import OrderTrackMap from './_components/order-track-map.vue'
import OrderTimeline from './_components/order-timeline.vue'
import OrderFee from './_components/order-fee.vue'
import OrderActions from './_components/order-actions.vue'
import OrderSafety from './_components/order-safety.vue'
import OrderRefundModal from './_components/order-refund-modal.vue'
import { buildDemoOrder } from './_components/demo-order'
import { useOrderActions } from './_components/use-order-actions'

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
const detail = ref<IOrderDetail | null>(null)
const track = ref<IOrderTrack | null>(null)
const refundVisible = ref(false)

const tokenStore = useTokenStore()

/** true = 当前渲染的是原型示例数据（未登录 / 接口失败） */
const isDemo = ref(false)

// 轻提示 toast（与全站口径一致：1900ms 自动消失）
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function useDemo(reason: string) {
  const demo = buildDemoOrder()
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

async function loadData() {
  if (!orderNo.value || isDemo.value)
    return
  // 未登录直接展示原型示例（与 order/list 同口径），避免空等接口超时
  if (!tokenStore.hasLogin && !allowGuest()) {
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

const status = computed(() => detail.value?.status ?? -1)

/** 一键报警状态域（08 §5.28 / 05 ⑰：仅 status∈[2,5]；状态 6+ 走客服工单分流） */
const SOS_AVAILABLE_STATUS: number[] = [ORDER_STATUS.DISPATCHED, ORDER_STATUS.DEPARTED, ORDER_STATUS.ARRIVED, ORDER_STATUS.IN_SERVICE]
const sosDisabled = computed(() => !SOS_AVAILABLE_STATUS.includes(status.value))
const showTimer = computed(() => status.value === ORDER_STATUS.IN_SERVICE)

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

const therapist = computed(() => track.value?.therapist ?? null)
const tracks = computed(() => track.value?.tracks ?? [])

// ---- 操作区（按钮清单与点击动作统一在 use-order-actions.ts） ----
const {
  buttons: actionButtons,
  handleBack,
  handleContact,
  handleIm,
  handleService,
  handleTicket,
} = useOrderActions({
  orderNo,
  detail,
  demoGuard,
  say,
  reload: () => loadData(),
  openRefund,
})

// ---- 退款申请 ----
function openRefund() {
  if (demoGuard())
    return
  refundVisible.value = true
}

async function submitRefund(reason: string) {
  if (!reason) {
    uni.showToast({ title: '请填写退款原因', icon: 'none' })
    return
  }
  try {
    const res = await refundApply(orderNo.value, { reason })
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
        <view class="head-action" @tap="handleService" hover-class="press-hover" :hover-stay-time="80">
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

    <!-- 区块按状态错峰入场（.rise / .rise--dN 定义在全局 app-shell.scss） -->
    <template v-if="detail">
      <OrderStateHead
        :status="status"
        :order-no="detail.orderNo"
        :timer-text="timerText"
        :show-timer="showTimer"
      />

      <OrderFulfill
        :therapist="therapist"
        :service-name="detail.serviceName"
        :duration="detail.duration"
        :appoint-time="detail.appointTime"
        :address-snapshot="detail.addressSnapshot"
        @contact="handleContact"
        @im="handleIm"
      />

      <OrderTrackMap
        @refresh="say('刷新技师实时位置')"
        @route="say('查看完整路线规划')"
      />

      <OrderTimeline
        :status="status"
        :tracks="tracks"
        :appoint-time="detail.appointTime"
        :duration="detail.duration"
      />

      <OrderFee
        :service-name="detail.serviceName"
        :duration="detail.duration"
        :amount="detail.amount"
        :travel-fee="detail.travelFee"
        :discount-amount="detail.discountAmount"
        :pay-amount="detail.payAmount"
        :pay-time="detail.payTime"
        @rule="say('出行费规则按项目配置，以项目详情为准')"
      />

      <OrderActions v-if="actionButtons.length" :buttons="actionButtons" />

      <OrderSafety :sos-disabled="sosDisabled" @ticket="handleTicket" />
    </template>

    <!-- 网络失败：可重试，不再与「订单不存在」共用同一空文案 -->
    <EmptyState
      v-if="loadError"
      icon="no-content"
      text="订单加载失败"
      subtext="请检查网络后重试"
    >
      <template #action>
        <view class="empty-state__btn" @tap="loadData" hover-class="press-hover" :hover-stay-time="80">
          重新加载
        </view>
      </template>
    </EmptyState>

    <view v-else-if="!loading && !detail" class="empty-state">
      <text>订单不存在或已删除</text>
    </view>

    <OrderRefundModal
      :visible="refundVisible"
      @close="refundVisible = false"
      @submit="submitRefund"
    />

    <!-- 轻提示 toast -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · C 端订单详情 · 口径唯一来源 docs/prototypes/c-order-detail.html
 * 七个区块已拆到 ./_components/，共享类（page-head/head-action/avatar/icon-btn/btn/
 * fee-line/step-track/timeline-card/.rise）在各全局 style/ 文件里，页面只留加载态。 */

.loading-wrap {
  display: flex;
  justify-content: center;
  padding-top: var(--space-4xl);
}

.loading-text {
  font-size: var(--text-md);
  color: var(--color-muted);
}
</style>
