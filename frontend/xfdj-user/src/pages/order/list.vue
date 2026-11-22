<script lang="ts" setup>
/**
 * 我的订单列表 —— 复刻 docs/prototypes/c-order-list.html
 * 结构：page-head（返回 + 客服置灰）→ filter-tabs（全部/待付款/进行中/待确认/退款）
 *       → order-card 列表（cover + 项目 + 状态 tag + 预约时间/订单号/金额 + 状态操作）
 * 口径：状态 14 态归 5 组（25 §1.1）；进行中 1..6（含 6a 子态）；退款 9..11。
 */
import { computed, onMounted, ref } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { cancelOrder, confirmStart, getOrderList } from '@/api/order'
import type { IOrderListItem } from '@/api/types/order'
import { ORDER_STATUS } from '@/api/types/order'
import { formatPrice } from '@/utils'
import { useTokenStore } from '@/stores/token'
import EmptyState from '@/components/empty-state.vue'
import SkeletonList from '@/components/skeleton-list.vue'

defineOptions({ name: 'OrderList' })

/**
 * 字段口径（不得自造接口，缺口登记 45 §8）：
 *   08 §2.5 OrderListResp 只有 orderNo/status/statusLabel/serviceName/payAmount/
 *   appointTime/createdAt，没有 technicianName / duration / 封面，
 *   所以技师行降级为「下单时间」、封面按订单号散列取图。
 */

definePage({
  style: {
    // 原型 page-head 自带返回 + 标题，需自定义导航避免出现双层标题栏
    navigationStyle: 'custom',
    navigationBarTitleText: '我的订单',
    enablePullDownRefresh: true,
  },
})

const tokenStore = useTokenStore()
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

// ---- 状态 Tab（原型 5 组） ----
type TabKey = 'all' | 'pay' | 'doing' | 'confirm' | 'refund'
const tabs: { key: TabKey, label: string }[] = [
  { key: 'all', label: '全部' },
  { key: 'pay', label: '待付款' },
  { key: 'doing', label: '进行中' },
  { key: 'confirm', label: '待确认' },
  { key: 'refund', label: '退款' },
]
const activeTab = ref<TabKey>('all')

type OrderItem = IOrderListItem

function inGroup(item: OrderItem, key: TabKey): boolean {
  const s = item.status
  switch (key) {
    case 'pay': return s === ORDER_STATUS.PENDING_PAY
    case 'doing': return s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.IN_SERVICE
    case 'confirm': return s === ORDER_STATUS.PENDING_CONFIRM
    case 'refund': return s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.REFUNDED
    default: return true
  }
}

const allOrders = ref<OrderItem[]>([])

function tabCount(key: TabKey): number {
  return allOrders.value.filter(o => inGroup(o, key)).length
}

/** 原型仅「待付款 / 进行中」带数量角标 */
function showCount(key: TabKey): boolean {
  return key === 'pay' || key === 'doing'
}

// ---- 数据 ----
const loading = ref(false)
const loadError = ref(false)
// 防重复提交：确认验收接口调用期间锁定该订单（54 报告 U-P1-10）
const confirmingOrderNo = ref('')

const filteredOrders = computed(() => allOrders.value.filter(o => inGroup(o, activeTab.value)))

async function loadData() {
  if (!tokenStore.hasLogin) {
    allOrders.value = []
    return
  }
  loading.value = true
  loadError.value = false
  try {
    allOrders.value = await getOrderList()
  }
  catch (err) {
    console.error('加载订单列表失败', err)
    loadError.value = true
    allOrders.value = []
    say('订单列表加载失败，请稍后重试')
  }
  finally {
    loading.value = false
  }
}

function switchTab(key: TabKey) {
  activeTab.value = key
}

// ---- 展示映射 ----
const COVERS = ['deal-tuina.jpg', 'deal-shoulder.jpg', 'deal-thai.jpg', 'deal-head.jpg', 'deal-spine.jpg']

/** 真实数据无封面字段（45 §8 缺口），按订单号散列取图 */
function coverOf(o: OrderItem): string {
  let h = 0
  for (let i = 0; i < o.orderNo.length; i++) h = (h * 31 + o.orderNo.charCodeAt(i)) % 9973
  return `/static/proto/deals/${COVERS[h % COVERS.length]}`
}

/** 头像字：取项目名首字 */
function avatarTextOf(o: OrderItem): string {
  return (o.serviceName || '服').slice(0, 1)
}

/** 真实接口没有 technicianName / duration（45 §8 缺口），降级为下单时间 */
function techTextOf(o: OrderItem): string {
  return `${mdTime(o.createdAt || '')} 下单`
}

function mdTime(s: string): string {
  if (!s)
    return '-'
  // "2026-10-27 14:30:00.000" -> "10-27 14:30"
  const m = s.match(/(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})/)
  return m ? `${m[2]}-${m[3]} ${m[4]}:${m[5]}` : s
}

/** 状态标签文案（tag 语义色 09 §2.9） */
function tagClass(s: number): string {
  if (s === ORDER_STATUS.PENDING_PAY)
    return 'tag--pay'
  if (s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.IN_SERVICE)
    return 'tag--doing'
  if (s === ORDER_STATUS.PENDING_CONFIRM)
    return 'tag--confirm'
  if (s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.REFUNDED)
    return 'tag--refund'
  if (s === ORDER_STATUS.COMPLETED || s === ORDER_STATUS.SETTLEMENT_PENDING || s === ORDER_STATUS.SETTLED)
    return 'tag--done'
  return ''
}

/** 金额行标签随状态（原型：应付/实付/退款金额） */
function amountLabel(s: number): string {
  if (s === ORDER_STATUS.PENDING_PAY)
    return '应付金额'
  if (s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.REFUNDED)
    return '退款金额'
  return '实付金额'
}

interface FootAction { text: string, variant: 'primary' | 'quiet', run: (o: OrderItem) => void }

function footActions(o: OrderItem): FootAction[] {
  const s = o.status
  const detail: FootAction = { text: '查看进度', variant: 'quiet', run: () => goDetail(o.orderNo) }
  const contact: FootAction = { text: '联系技师', variant: 'primary', run: () => say('虚拟号拨号：M1 未接入，后续版本开通') }
  const pay: FootAction = { text: '立即支付', variant: 'primary', run: () => goPay(o.orderNo) }
  const refund: FootAction = { text: '申请退款', variant: 'quiet', run: () => goDetail(o.orderNo) }
  const confirm: FootAction = { text: '确认验收', variant: 'primary', run: () => handleConfirm(o) }
  const review: FootAction = { text: '去评价', variant: 'primary', run: () => goReview(o.orderNo) }
  const service: FootAction = { text: '联系客服', variant: 'primary', run: () => say('在线客服 M1 置灰，后续版本接入') }
  const extend: FootAction = { text: '加钟', variant: 'quiet', run: () => say('加钟由技师发起，请在订单详情等待技师发起后确认') }
  const cancel: FootAction = { text: '取消', variant: 'quiet', run: () => handleCancel(o) }

  if (s === ORDER_STATUS.PENDING_PAY)
    return [cancel, pay]
  if (s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.DEPARTED)
    return [detail, contact]
  if (s === ORDER_STATUS.ARRIVED || s === ORDER_STATUS.IN_SERVICE)
    return [extend, contact]
  if (s === ORDER_STATUS.PENDING_CONFIRM)
    return [confirm, refund]
  if (s === ORDER_STATUS.COMPLETED)
    return [review, refund]
  if (s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.REFUNDED)
    return [detail, service]
  return []
}

// ---- 动作 ----
function goDetail(orderNo: string) {
  uni.navigateTo({ url: `/pages/order/detail?orderNo=${orderNo}` })
}

function goPay(orderNo: string) {
  uni.navigateTo({ url: `/pages/order/pay?orderNo=${orderNo}` })
}

function goReview(orderNo: string) {
  uni.navigateTo({ url: `/pages/review/submit?orderNo=${orderNo}` })
}

async function handleConfirm(o: OrderItem) {
  if (confirmingOrderNo.value)
    return
  confirmingOrderNo.value = o.orderNo
  try {
    await confirmStart(o.orderNo)
    say('已确认开始验收')
    loadData()
  }
  catch (err) {
    console.error('确认验收失败', err)
  }
  finally {
    confirmingOrderNo.value = ''
  }
}

function handleCancel(o: OrderItem) {
  uni.showModal({
    title: '取消订单',
    editable: true,
    placeholderText: '请填写取消原因',
    success: async (res) => {
      if (!res.confirm)
        return
      try {
        await cancelOrder(o.orderNo, res.content || '用户取消')
        say('订单已取消')
        loadData()
      }
      catch (err) {
        console.error('取消订单失败', err)
      }
    },
  })
}

onMounted(loadData)
onShow(loadData)
onPullDownRefresh(async () => {
  await loadData()
  uni.stopPullDownRefresh()
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">我的订单</text>
    <app-page-head title="我的订单">
      <template #right>
        <view class="head-action" @tap="say('在线客服 M1 置灰，后续版本接入')">
          <image class="icon" src="/static/proto/icons/i-57.svg" mode="aspectFit" />客服
        </view>
      </template>
    </app-page-head>

    <!-- 状态筛选 -->
    <view class="filter-tabs" aria-label="订单状态筛选">
      <view
        v-for="tab in tabs"
        :key="tab.key"
        class="filter-tab"
        :class="{ 'is-on': activeTab === tab.key }"
        @tap="switchTab(tab.key)"
      >
        {{ tab.label }}<text v-if="showCount(tab.key)" class="filter-tab__count">{{ tabCount(tab.key) }}</text>
      </view>
    </view>

    <!-- 订单卡列表 -->
    <view v-if="filteredOrders.length" class="order-list">
      <view
        v-for="order in filteredOrders"
        :key="order.orderNo"
        class="order-card"
        @tap="goDetail(order.orderNo)"
      >
        <view class="order-card__top">
          <view class="order-card__cover">
            <image :src="coverOf(order)" lazy-load mode="aspectFill" />
          </view>
          <view class="order-card__head">
            <text class="order-card__name">{{ order.serviceName || '服务订单' }}</text>
            <view class="order-card__tech">
              <text class="avatar avatar--sm">{{ avatarTextOf(order) }}</text>
              {{ techTextOf(order) }}
            </view>
          </view>
          <text v-if="tagClass(order.status)" class="tag order-card__status" :class="tagClass(order.status)">{{ order.statusLabel }}</text>
        </view>

        <view class="order-card__meta">
          <view class="meta-row">
            <text class="meta-label">预约时间</text><text class="meta-val">{{ mdTime(order.appointTime) }}</text>
          </view>
          <view class="meta-row">
            <text class="meta-label">订单号</text><text class="meta-val">{{ order.orderNo }}</text>
          </view>
          <view class="meta-row">
            <text class="meta-label">{{ amountLabel(order.status) }}</text><text class="meta-val is-num">{{ formatPrice(order.payAmount, true) }}</text>
          </view>
        </view>

        <view v-if="footActions(order).length" class="order-card__foot">
          <view
            v-for="act in footActions(order)"
            :key="act.text"
            class="btn"
            :class="act.variant === 'primary' ? 'btn--primary' : 'btn--quiet'"
            @tap.stop="act.run(order)"
          >
            {{ act.text }}
          </view>
        </view>
      </view>
    </view>

    <!-- 加载骨架屏（首屏异步占位，54 报告阶段二 #6） -->
    <SkeletonList v-else-if="loading" :rows="3" />

    <!-- 加载失败 -->
    <EmptyState
      v-else-if="loadError"
      icon="no-content"
      text="订单列表加载失败"
      subtext="请检查网络后重试"
    >
      <template #action>
        <view class="empty-state__btn" @tap="loadData">
          重新加载
        </view>
      </template>
    </EmptyState>

    <!-- 空态 -->
    <EmptyState
      v-else-if="tokenStore.hasLogin"
      icon="no-result"
      :text="`暂无${activeTab === 'all' ? '' : tabs.find(t => t.key === activeTab)?.label || ''}订单`"
      subtext="下单后可在此查看订单进度"
    >
      <template #action>
        <navigator url="/pages/index/index" open-type="switchTab" class="empty-state__btn">
          去下单
        </navigator>
      </template>
    </EmptyState>

    <!-- 未登录 -->
    <EmptyState v-else-if="!tokenStore.hasLogin" icon="lock" text="请先登录">
      <template #action>
        <navigator url="/pages/login/index" class="empty-state__btn">
          去登录
        </navigator>
      </template>
    </EmptyState>

    <app-toast ref="toastRef" />
  </view>
</template>

<!-- 样式统一：共享类（page-head/head-back/head-action 及其 icon 尺寸/filter-tabs/order-card/
 * meta-row/avatar/tag 变体）全部由全局 style/ 提供，本页无页面私有样式。 -->

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：订单列表加载即一次轻升（仅一次）。
 * 点按反馈：状态筛选 Tab、订单卡、底部操作按钮、客服入口按下微缩，过渡走令牌。 */
@keyframes ol-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.order-list {
  animation: ol-rise var(--dur-long) var(--ease-out) both;
}

.filter-tab {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}

.order-card {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.985);
    box-shadow: var(--shadow-lift);
  }
}

.btn,
.head-action {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
  }

  &.btn--primary:active {
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
