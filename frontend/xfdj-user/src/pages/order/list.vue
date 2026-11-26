<script lang="ts" setup>
/**
 * 我的订单列表 —— 复刻 docs/prototypes/c-order-list.html
 * 结构：page-head（返回 + 客服置灰）→ filter-tabs（全部/待付款/进行中/待确认/退款）
 *       → order-card 列表（cover + 项目 + 状态 tag + 预约时间/订单号/金额 + 状态操作）
 * 口径：状态 14 态归 5 组（25 §1.1）；进行中 1..6（含 6a 子态）；退款 9..11。
 * 拆分：数据与动作在 _components/use-order-list.ts，展示映射在 order-display.ts，
 *       Tab 条与卡片各自成组件（13 §19.2 页面 ≤400 行）。
 */
import { computed, ref } from 'vue'
import { useTokenStore } from '@/stores/token'
import DemoBadge from '@/components/demo-badge.vue'
import EmptyState from '@/components/empty-state.vue'
import SkeletonList from '@/components/skeleton-list.vue'
import OrderCard from './_components/order-card.vue'
import OrderFilterTabs from './_components/order-filter-tabs.vue'
import { type FootAction, type OrderItem, type TabKey, TABS } from './_components/order-display'
import { useOrderList } from './_components/use-order-list'

defineOptions({ name: 'OrderList' })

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

const {
  activeTab,
  filteredOrders,
  loading,
  loadError,
  isDemo,
  tabCount,
  switchTab,
  loadData,
  footActions,
  runAction,
  goDetail,
} = useOrderList(say)

/** Tab 数量角标只算「待付款 / 进行中」两组（原型口径） */
const counts = computed(() => {
  const out = { all: 0, pay: 0, doing: 0, confirm: 0, refund: 0 } as Record<TabKey, number>
  for (const t of TABS) out[t.key] = tabCount(t.key)
  return out
})

function actsOf(o: OrderItem): FootAction[] {
  return footActions(o)
}

function onAct(payload: { key: FootAction['key'], order: OrderItem }) {
  runAction(payload.order, payload.key)
}

/** 空态文案：Tab 名插在「暂无…订单」中间 */
const emptyText = computed(() =>
  `暂无${activeTab.value === 'all' ? '' : TABS.find(t => t.key === activeTab.value)?.label || ''}订单`,
)
</script>

<template>
  <view class="app">
    <text class="visually-hidden">我的订单</text>
    <app-page-head title="我的订单">
      <template #right>
        <view class="head-action" @tap="say('在线客服暂未开放，后续版本接入')" hover-class="press-hover" :hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-57.svg" mode="aspectFit" />客服
        </view>
      </template>
    </app-page-head>

    <!-- 状态筛选 -->
    <OrderFilterTabs :active="activeTab" :counts="counts" @hit="switchTab" />

    <!-- 演示数据角标（56 计划 §5-Q3 甲） -->
    <view v-if="isDemo" class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">未登录或接口不可用，当前展示原型示例订单</text>
    </view>

    <!-- 订单卡列表 -->
    <view v-if="(tokenStore.hasLogin || isDemo) && filteredOrders.length" class="order-list rise">      <OrderCard
        v-for="order in filteredOrders"
        :key="order.orderNo"
        :order="order"
        :actions="actsOf(order)"
        @open="goDetail"
        @act="onAct"
      />
    </view>

    <!-- 加载骨架屏（首屏异步占位，54 报告阶段二 #6） -->
    <SkeletonList v-else-if="loading" :rows="3" />

    <!-- 加载失败 -->
    <EmptyState
      v-else-if="!loading && loadError"
      icon="no-content"
      text="订单列表加载失败"
      subtext="请检查网络后重试"
    >
      <template #action>
        <view class="empty-state__btn" @tap="loadData" hover-class="press-hover" :hover-stay-time="80">
          重新加载
        </view>
      </template>
    </EmptyState>

    <!-- 空态 -->
    <EmptyState
      v-else-if="!loading && tokenStore.hasLogin && !isDemo"
      icon="no-result"
      :text="emptyText"
      subtext="下单后可在此查看订单进度"
    >
      <template #action>
        <navigator url="/pages/index/index" open-type="switchTab" class="empty-state__btn">
          去下单
        </navigator>
      </template>
    </EmptyState>

    <app-toast ref="toastRef" />
  </view>
</template>

<!-- 样式统一：共享类（page-head/head-action/filter-tabs/order-card/meta-row/avatar/tag 变体）
 * 全部由全局 style/ 提供；入场动效走共享层 `.rise`，按压反馈走全局 `hover-class="press-hover"`，
 * 本页无私有样式。 -->
