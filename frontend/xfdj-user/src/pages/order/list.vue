<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { getOrderList } from '@/api/order'
import type { IOrderListItem } from '@/api/types/order'
import { ORDER_STATUS } from '@/api/types/order'
import { formatPrice } from '@/utils'
import { useTokenStore } from '@/stores/token'
import EmptyState from '@/components/empty-state.vue'

defineOptions({ name: 'OrderList' })

definePage({
  style: {
    navigationBarTitleText: '我的订单',
    enablePullDownRefresh: true,
  },
})

const tokenStore = useTokenStore()

// ---- 状态 Tab（14 态归 5 组） ----
const tabs = [
  { key: 'all', label: '全部' },
  { key: 'pendingPay', label: '待支付' },
  { key: 'ongoing', label: '进行中' },
  { key: 'completed', label: '已完成' },
  { key: 'afterSale', label: '售后' },
] as const

type TabKey = typeof tabs[number]['key']
const activeTab = ref<TabKey>('all')

function tabFilter(item: IOrderListItem): boolean {
  const s = item.status
  switch (activeTab.value) {
    case 'pendingPay': return s === ORDER_STATUS.PENDING_PAY
    case 'ongoing': return s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.IN_SERVICE
    case 'completed': return s === ORDER_STATUS.COMPLETED || s === ORDER_STATUS.SETTLEMENT_PENDING || s === ORDER_STATUS.SETTLED
    case 'afterSale': return s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.CLOSED
    default: return true
  }
}

// ---- 数据 ----
const loading = ref(false)
const allOrders = ref<IOrderListItem[]>([])

const filteredOrders = computed(() => allOrders.value.filter(tabFilter))

async function loadData() {
  if (!tokenStore.hasLogin) return
  loading.value = true
  try {
    allOrders.value = await getOrderList()
  }
  catch (err) {
    console.error('加载订单列表失败', err)
  }
  finally {
    loading.value = false
  }
}

function switchTab(key: TabKey) {
  activeTab.value = key
}

function goDetail(orderNo: string) {
  uni.navigateTo({ url: `/pages/order/detail?orderNo=${orderNo}` })
}

function goPay(orderNo: string) {
  uni.navigateTo({ url: `/pages/order/pay?orderNo=${orderNo}` })
}

// 状态颜色
function statusColor(s: number): string {
  if (s === ORDER_STATUS.PENDING_PAY) return 'var(--color-alert-cta)'
  if (s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.IN_SERVICE) return 'var(--color-accent-ink)'
  if (s === ORDER_STATUS.COMPLETED) return '#333'
  return '#999'
}

onMounted(loadData)
onShow(loadData)
onPullDownRefresh(async () => {
  await loadData()
  uni.stopPullDownRefresh()
})
</script>

<template>
  <view class="order-list-page">
    <!-- 状态 Tab -->
    <view class="tab-bar">
      <view
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-item"
        :class="{ 'tab-item--active': activeTab === tab.key }"
        @tap="switchTab(tab.key)"
      >
        <text class="tab-label">{{ tab.label }}</text>
        <view v-if="activeTab === tab.key" class="tab-indicator" />
      </view>
    </view>

    <!-- 订单列表 -->
    <view v-if="filteredOrders.length" class="order-list">
      <view
        v-for="order in filteredOrders"
        :key="order.orderNo"
        class="order-card"
        @tap="goDetail(order.orderNo)"
      >
        <view class="card-header">
          <text class="service-name">{{ order.serviceName || '服务订单' }}</text>
          <text class="status-label" :style="{ color: statusColor(order.status) }">{{ order.statusLabel }}</text>
        </view>
        <view class="card-body">
          <view class="info-row">
            <text class="info-label">预约时间</text>
            <text class="info-value">{{ order.appointTime }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">订单编号</text>
            <text class="info-value">{{ order.orderNo }}</text>
          </view>
        </view>
        <view class="card-footer">
          <text class="amount">{{ formatPrice(order.payAmount, true) }}</text>
          <view class="actions">
            <view
              v-if="order.status === ORDER_STATUS.PENDING_PAY"
              class="btn btn--primary"
              @tap.stop="goPay(order.orderNo)"
            >
              去支付
            </view>
            <view class="btn btn--ghost">
              查看详情
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 空状态 -->
    <EmptyState
      v-else-if="!loading"
      icon="no-result"
      text="暂无订单"
      subtext="下单后可在此查看订单进度"
    >
      <template #action>
        <navigator url="/pages/index/index" open-type="switchTab" class="empty-state__btn">去首页看看</navigator>
      </template>
    </EmptyState>

    <!-- 未登录 -->
    <EmptyState v-if="!tokenStore.hasLogin" icon="lock" text="请先登录">
      <template #action>
        <navigator url="/pages/login/index" class="empty-state__btn">去登录</navigator>
      </template>
    </EmptyState>
  </view>
</template>

<style lang="scss" scoped>
.order-list-page {
  min-height: 100vh;
  background: var(--color-page-bg);
}

.tab-bar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  background: #fff;
  border-bottom: 1rpx solid var(--color-rule);

  .tab-item {
    position: relative;
    flex: 1;
    padding: $space-sm 0;
    text-align: center;

    .tab-label {
      font-size: $text-md;
      color: #666;
    }

    &--active .tab-label {
      font-weight: 600;
      color: var(--color-accent-ink);
    }

    .tab-indicator {
      position: absolute;
      bottom: 0;
      left: 50%;
      width: 48rpx;
      height: 6rpx;
      background: var(--color-accent-ink);
      border-radius: $radius-2xs;
      transform: translateX(-50%);
    }
  }
}

.order-list {
  padding: $space-sm $space-md;
}

.order-card {
  margin-bottom: $space-sm;
  padding: $space-md $space-md;
  background: #fff;
  border-radius: $radius-card;

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;

    .service-name {
      font-size: $text-base;
      font-weight: 600;
      color: var(--color-ink);
    }

    .status-label {
      font-size: $text-sm;
      font-weight: 500;
    }
  }

  .card-body {
    margin-top: $space-snug;

    .info-row {
      display: flex;
      margin-bottom: $space-tight;

      &:last-child {
        margin-bottom: 0;
      }

      .info-label {
        width: 140rpx;
        font-size: $text-sm;
        color: #999;
      }

      .info-value {
        flex: 1;
        font-size: $text-sm;
        color: #333;
      }
    }
  }

  .card-footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: $space-sm;
    padding-top: $space-sm;
    border-top: 1rpx solid var(--color-paper-2);

    .amount {
      font-size: $text-lg;
      font-weight: 700;
      color: var(--color-ink);
    }

    .actions {
      display: flex;
      gap: $space-xs;
    }

    .btn {
      padding: $space-tight $space-md;
      font-size: $text-sm;
      border-radius: $radius-pill;

      &--primary {
        color: #fff;
        background: linear-gradient(135deg, var(--color-accent-ink), var(--color-accent-ink));
      }

      &--ghost {
        color: var(--color-accent-ink);
        border: 1rpx solid var(--color-accent-ink);
      }
    }
  }
}

/* 空态样式已上移共享组件 @/components/empty-state.vue（P0 共享组件层） */
</style>