<script lang="ts" setup>
/**
 * 订单中心 —— 38 §3（4 Tab：待处理 / 进行中 / 已完成 / 已取消）
 * 数据：08 §3.4 new-pool + dispatch-list + order/list（第 154 批补录）
 * 状态映射（25 §1.1）：待处理 1·2 / 进行中 3·4·5·6 / 已完成 7·8·13 / 已取消 9·10·11·12
 */
import type { IDispatchOrder } from '@/api/therapist/types'
import { computed, ref } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import {
  acceptOrder,
  arriveOrder,
  completeOrder,
  departOrder,
  extendOrder,
  getDispatchList,
  getMyOrders,
  getNewPool,
  grabOrder,
  rejectOrder,
  startOrder,
  userConfirmEnd,
} from '@/api/therapist/order'
import { ORDER_STATUS } from '@/api/therapist/types'
import { formatHm, formatMd, formatPrice } from '@/utils'

defineOptions({ name: 'OrderCenter' })

definePage({
  style: {
    // 自绘顶栏（原型 t-orders.html:140 tt-header，标题 + 搜索入口）
    navigationStyle: 'custom',
    navigationBarTitleText: '订单中心',
    enablePullDownRefresh: true,
  },
})

type TabKey = 'pending' | 'doing' | 'done' | 'closed'

const tabs: { key: TabKey, label: string }[] = [
  { key: 'pending', label: '待处理' },
  { key: 'doing', label: '进行中' },
  { key: 'done', label: '已完成' },
  { key: 'closed', label: '已取消' },
]

const activeTab = ref<TabKey>('pending')
const newPool = ref<IDispatchOrder[]>([])
const dispatchList = ref<IDispatchOrder[]>([])
const myOrders = ref<IDispatchOrder[]>([])

/** 待处理 = 抢单池（status=1）+ 指派给我（status=2），按 orderNo 去重 */
const pendingList = computed(() => {
  const map = new Map<string, IDispatchOrder>()
  dispatchList.value.forEach(item => map.set(item.orderNo, item))
  newPool.value.forEach(item => map.set(item.orderNo, item))
  return Array.from(map.values())
})

function inTab(item: IDispatchOrder, key: TabKey): boolean {
  const s = item.status
  switch (key) {
    case 'doing': return s >= ORDER_STATUS.DEPARTED && s <= ORDER_STATUS.PENDING_CONFIRM
    case 'done': return s === ORDER_STATUS.COMPLETED || s === ORDER_STATUS.SETTLEMENT_PENDING || s === ORDER_STATUS.SETTLED
    case 'closed': return s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.CANCELLED
    default: return s === ORDER_STATUS.PENDING_ACCEPT || s === ORDER_STATUS.DISPATCHED
  }
}

const allOrders = computed(() => {
  const map = new Map<string, IDispatchOrder>()
  myOrders.value.forEach(item => map.set(item.orderNo, item))
  pendingList.value.forEach(item => map.set(item.orderNo, item))
  return Array.from(map.values())
})

const currentList = computed(() => allOrders.value.filter(item => inTab(item, activeTab.value)))

function countOf(key: TabKey) {
  return allOrders.value.filter(item => inTab(item, key)).length
}

async function loadAll() {
  const [poolRes, dispatchRes, listRes] = await Promise.allSettled([
    getNewPool(),
    getDispatchList(),
    getMyOrders(undefined, 1, 50),
  ])
  if (poolRes.status === 'fulfilled')
    newPool.value = poolRes.value
  if (dispatchRes.status === 'fulfilled')
    dispatchList.value = dispatchRes.value
  if (listRes.status === 'fulfilled')
    myOrders.value = listRes.value.list
}

onShow(() => {
  loadAll()
})

onPullDownRefresh(async () => {
  await loadAll()
  uni.stopPullDownRefresh()
})

function switchTab(key: TabKey) {
  activeTab.value = key
}

/** 查看详情：按订单归属切到对应 tab（done/closed），修正原固定跳 done 致已取消误跳 */
function goDetail(item: IDispatchOrder) {
  if (inTab(item, 'done'))
    switchTab('done')
  else if (inTab(item, 'closed'))
    switchTab('closed')
}

function statusClass(status: number) {
  if (status === ORDER_STATUS.PENDING_ACCEPT || status === ORDER_STATUS.DISPATCHED)
    return 'tag tag--warn'
  if (status >= ORDER_STATUS.DEPARTED && status <= ORDER_STATUS.PENDING_CONFIRM)
    return 'tag tag--doing'
  if (status === ORDER_STATUS.COMPLETED || status === ORDER_STATUS.SETTLEMENT_PENDING || status === ORDER_STATUS.SETTLED)
    return 'tag tag--done'
  return 'tag tag--muted'
}

async function run(action: () => Promise<unknown>, successText: string) {
  try {
    await action()
    uni.showToast({ icon: 'none', title: successText })
    await loadAll()
  }
  catch {
    // 业务错误已由请求层 toast，这里只兜住 Promise
  }
}

function onAccept(item: IDispatchOrder) {
  uni.showModal({
    title: '确认接单',
    content: `确认接单 ${item.orderNo}？`,
    success: (res) => {
      if (res.confirm)
        run(() => acceptOrder(item.orderNo), '接单成功')
    },
  })
}

function onGrab(item: IDispatchOrder) {
  run(() => grabOrder(item.orderNo), '抢单成功')
}

function onReject(item: IDispatchOrder) {
  const reasons = ['路程太远', '时间冲突', '用户要求不合理']
  uni.showActionSheet({
    itemList: reasons,
    success: (res) => {
      run(() => rejectOrder(item.orderNo, reasons[res.tapIndex]), '已拒单')
    },
  })
}

function onDepart(item: IDispatchOrder) {
  run(() => departOrder(item.orderNo), '已出发')
}

function getLocation(): Promise<{ longitude: number, latitude: number }> {
  return new Promise((resolve, reject) => {
    uni.getLocation({
      type: 'gcj02',
      success: res => resolve({ longitude: res.longitude, latitude: res.latitude }),
      fail: err => reject(err),
    })
  })
}

async function onArrive(item: IDispatchOrder) {
  try {
    const loc = await getLocation()
    await run(() => arriveOrder(item.orderNo, loc), '到达打卡成功')
  }
  catch {
    uni.showToast({ icon: 'none', title: '请开启定位后再打卡' })
  }
}

function onStart(item: IDispatchOrder) {
  uni.showModal({
    title: '开始服务',
    content: '确认已到达并开始服务？',
    success: (res) => {
      if (res.confirm)
        run(() => startOrder(item.orderNo), '服务已开始')
    },
  })
}

function onComplete(item: IDispatchOrder) {
  uni.showModal({
    title: '完成服务',
    content: '确认服务已完成？完成后将等待用户验收确认。',
    success: (res) => {
      if (res.confirm)
        run(() => completeOrder(item.orderNo), '服务已完成')
    },
  })
}

function onExtend(item: IDispatchOrder) {
  const minutes = [15, 30, 45, 60, 90, 120, 180]
  uni.showActionSheet({
    itemList: minutes.map(m => `加钟 ${m} 分钟`),
    success: async (res) => {
      const addMinutes = minutes[res.tapIndex]
      try {
        const result = await extendOrder(item.orderNo, { addMinutes })
        uni.showModal({
          title: '加钟已发起',
          content: `追加 ${result.addMinutes} 分钟，补差价 ${formatPrice(result.amount, true)}，待用户确认支付后生效。`,
          showCancel: false,
        })
        await loadAll()
      }
      catch {
        // 请求层已提示
      }
    },
  })
}

function onUserConfirmEnd(item: IDispatchOrder) {
  uni.showModal({
    title: '代用户确认验收',
    content: '确认代用户完成验收？该操作将推进订单至已完成。',
    success: (res) => {
      if (res.confirm)
        run(() => userConfirmEnd(item.orderNo), '验收确认成功')
    },
  })
}

function callCustomer() {
  uni.showToast({ icon: 'none', title: '虚拟号通话暂未开放' })
}

function onSearch() {
  uni.showToast({ icon: 'none', title: '搜索用户暂未开放' })
}
</script>

<template>
  <view class="page">
    <!-- ① 顶栏（口径 = 原型 t-orders.html:140 .tt-header：标题 + 搜索入口） -->
    <view class="tt-header">
      <text class="tt-header__title">订单中心</text>
      <view class="spacer" />
      <view class="tt-search" aria-label="搜索用户" @click="onSearch">
        <wd-icon name="search" size="20" />
      </view>
    </view>

    <!-- 4 Tab -->
    <view class="tabs">
      <view
        v-for="tab in tabs"
        :key="tab.key"
        class="tab"
        :class="{ 'tab--active': activeTab === tab.key }"
        @click="switchTab(tab.key)"
      >
        <text class="tab-text">{{ tab.label }}</text>
        <text v-if="countOf(tab.key)" class="tab-count">{{ countOf(tab.key) }}</text>
      </view>
    </view>

    <view class="list">
      <view v-for="item in currentList" :key="item.orderNo" class="card">
        <view class="card-head">
          <text :class="statusClass(item.status)">{{ item.statusLabel }}</text>
          <text class="amount">{{ formatPrice(item.payAmount, true) }}</text>
        </view>

        <view class="line-1">
          <text class="service">{{ item.serviceName || '上门服务' }}</text>
          <text class="appoint">{{ formatMd(item.appointTime) }} {{ formatHm(item.appointTime) }}</text>
        </view>
        <view class="addr">
          <wd-icon name="location" class="addr__icon" size="14" /> {{ item.address || '地址待同步' }}
        </view>
        <view class="order-no">
          订单号 {{ item.orderNo }}
        </view>

        <view class="actions">
          <!-- 待处理：1 抢单 / 2 接单 -->
          <template v-if="item.status === ORDER_STATUS.PENDING_ACCEPT">
            <view class="btn btn--ghost" @click="onReject(item)">
              拒绝
            </view>
            <view class="btn btn--primary" @click="onGrab(item)">
              立即抢单
            </view>
          </template>
          <template v-else-if="item.status === ORDER_STATUS.DISPATCHED">
            <view class="btn btn--ghost" @click="onReject(item)">
              拒绝
            </view>
            <view class="btn btn--ghost" @click="onAccept(item)">
              接单确认
            </view>
            <view class="btn btn--primary" @click="onDepart(item)">
              我已出发
            </view>
          </template>
          <!-- 进行中：3 出发后到达 / 4 开始 / 5 完成+加钟 / 6 代用户确认 -->
          <template v-else-if="item.status === ORDER_STATUS.DEPARTED">
            <view class="btn btn--ghost" @click="callCustomer">
              联系用户
            </view>
            <view class="btn btn--primary" @click="onArrive(item)">
              到达打卡
            </view>
          </template>
          <template v-else-if="item.status === ORDER_STATUS.ARRIVED">
            <view class="btn btn--ghost" @click="callCustomer">
              联系用户
            </view>
            <view class="btn btn--primary" @click="onStart(item)">
              开始服务
            </view>
          </template>
          <template v-else-if="item.status === ORDER_STATUS.IN_SERVICE">
            <view class="btn btn--ghost" @click="onExtend(item)">
              加钟
            </view>
            <view class="btn btn--primary" @click="onComplete(item)">
              服务完成
            </view>
          </template>
          <template v-else-if="item.status === ORDER_STATUS.PENDING_CONFIRM">
            <view class="btn btn--ghost" @click="callCustomer">
              联系用户
            </view>
            <view class="btn btn--primary" @click="onUserConfirmEnd(item)">
              代用户确认
            </view>
          </template>
          <template v-else>
            <view class="btn btn--ghost" @click="goDetail(item)">
              查看详情
            </view>
          </template>
        </view>
      </view>

      <view v-if="!currentList.length" class="empty">
        <view class="empty-icon i-carbon-list-boxes" />
        <text class="empty-text">暂无{{ tabs.find(t => t.key === activeTab)?.label }}订单</text>
        <text class="empty-sub">下拉可刷新</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: var(--color-page-bg);
  padding-bottom: calc(var(--tabbar-h) + var(--space-lg));
}

/* ① 顶栏（口径 = app.css .tt-header：accent 渐变 + 反白；原型 t-orders.html:140） */
.tt-header {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: calc(var(--status-bar-height, 0px) + var(--space-md)) var(--page-gutter) var(--space-md);
  background: var(--color-accent-gradient);
  color: var(--color-ink-inverse);
}
.tt-header__title {
  font-size: var(--text-lg);
  font-weight: 700;
  letter-spacing: -0.01em;
  color: inherit;
}
.spacer {
  flex: 1;
  min-width: 0;
}
/* 原型 .tt-search：36x36 圆底反白 15%（t-orders.html:18） */
.tt-search {
  display: grid;
  flex: none;
  place-items: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: color-mix(in oklab, var(--color-ink-inverse) 15%, transparent);
  color: inherit;
}

/* 4 Tab */
.tabs {
  position: sticky;
  top: var(--status-bar-height, 0px);
  z-index: var(--z-sticky);
  display: flex;
  gap: var(--space-2xs);
  padding: var(--space-xs) var(--page-gutter);
  background: var(--color-paper);
  border-bottom: var(--rule-hair) solid var(--color-rule);
}
.tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-3xs);
  height: var(--control-h-sm);
  border-radius: var(--radius-pill);
  background: transparent;
}
.tab--active {
  background: var(--color-accent-mid);
}
.tab-text {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.tab--active .tab-text {
  color: var(--color-accent-ink);
  font-weight: 600;
}
.tab-count {
  min-width: var(--icon-sm);
  padding: 0 var(--space-2xs);
  border-radius: var(--radius-pill);
  background: var(--color-accent);
  color: var(--color-on-accent);
  font-size: var(--text-2xs);
  text-align: center;
  line-height: var(--icon-sm);
}

.list {
  padding: var(--space-sm) var(--page-gutter) 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.card {
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  padding: var(--space-sm);
}
.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-tight);
}
.tag {
  padding: var(--space-3xs) var(--space-xs);
  border-radius: var(--radius-xs);
  font-size: var(--text-2xs);
  font-weight: 600;
}
.tag--warn {
  background: var(--color-warn-soft);
  color: var(--color-warn-text);
}
.tag--doing {
  background: var(--color-icon-blue-bg);
  color: var(--color-icon-blue);
}
.tag--done {
  background: var(--color-accent-mid);
  color: var(--color-accent-ink);
}
.tag--muted {
  background: var(--color-paper-3);
  color: var(--color-muted);
}
.amount {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 600;
  color: var(--color-ink);
}

.line-1 {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: var(--space-xs);
}
.service {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
  min-width: 0;
}
.appoint {
  flex: none;
  font-family: var(--font-num);
  font-size: var(--text-xs);
  color: var(--color-ink-2);
}
.addr {
  display: flex;
  align-items: center;
  gap: var(--space-3xs);
  margin-top: var(--space-tight);
  font-size: var(--text-xs);
  color: var(--color-muted);
  line-height: var(--leading-snug);
}

.addr__icon {
  flex: none;
  color: var(--color-muted);
}
.order-no {
  margin-top: var(--space-2xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

.actions {
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: var(--rule-hair) solid var(--color-rule);
  display: flex;
  gap: var(--space-snug);
}
.btn {
  flex: 1;
  height: var(--control-h-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-pill);
  font-size: var(--text-sm);
  font-weight: 600;
}
.btn--ghost {
  border: var(--rule-hair) solid var(--color-rule-strong);
  color: var(--color-ink-2);
}
.btn--primary {
  background: var(--color-accent);
  color: var(--color-on-accent);
}

.empty {
  padding: var(--space-3xl) 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-xs);
}
.empty-icon {
  font-size: 40px;
  color: var(--color-rule-strong);
}
.empty-text {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.empty-sub {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
</style>
