<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { getOrderList } from '@/api/order'
import type { IOrderListItem } from '@/api/types/order'
import { ORDER_STATUS } from '@/api/types/order'
import { formatPrice } from '@/utils'
import { useTokenStore } from '@/stores/token'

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
  if (s === ORDER_STATUS.PENDING_PAY) return '#e8730c'
  if (s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.IN_SERVICE) return '#0c6b50'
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
    <view v-else-if="!loading" class="empty-state">
      <text class="empty-icon">📋</text>
      <text class="empty-text">暂无订单</text>
      <text class="empty-sub">下单后可在此查看订单进度</text>
      <navigator url="/pages/index/index" open-type="switchTab" class="empty-btn">
        去首页看看
      </navigator>
    </view>

    <!-- 未登录 -->
    <view v-if="!tokenStore.hasLogin" class="empty-state">
      <text class="empty-icon">🔒</text>
      <text class="empty-text">请先登录</text>
      <navigator url="/pages/login/index" class="empty-btn">
        去登录
      </navigator>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.order-list-page {
  min-height: 100vh;
  background: #f5f6f8;
}

.tab-bar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;

  .tab-item {
    position: relative;
    flex: 1;
    padding: 24rpx 0;
    text-align: center;

    .tab-label {
      font-size: 28rpx;
      color: #666;
    }

    &--active .tab-label {
      font-weight: 600;
      color: #0c6b50;
    }

    .tab-indicator {
      position: absolute;
      bottom: 0;
      left: 50%;
      width: 48rpx;
      height: 6rpx;
      background: #0c6b50;
      border-radius: 3rpx;
      transform: translateX(-50%);
    }
  }
}

.order-list {
  padding: 24rpx 32rpx;
}

.order-card {
  margin-bottom: 24rpx;
  padding: 28rpx 32rpx;
  background: #fff;
  border-radius: 20rpx;

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;

    .service-name {
      font-size: 32rpx;
      font-weight: 600;
      color: #1a1a1a;
    }

    .status-label {
      font-size: 26rpx;
      font-weight: 500;
    }
  }

  .card-body {
    margin-top: 20rpx;

    .info-row {
      display: flex;
      margin-bottom: 12rpx;

      &:last-child {
        margin-bottom: 0;
      }

      .info-label {
        width: 140rpx;
        font-size: 26rpx;
        color: #999;
      }

      .info-value {
        flex: 1;
        font-size: 26rpx;
        color: #333;
      }
    }
  }

  .card-footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 24rpx;
    padding-top: 24rpx;
    border-top: 1rpx solid #f5f5f5;

    .amount {
      font-size: 36rpx;
      font-weight: 700;
      color: #1a1a1a;
    }

    .actions {
      display: flex;
      gap: 16rpx;
    }

    .btn {
      padding: 12rpx 32rpx;
      font-size: 26rpx;
      border-radius: 32rpx;

      &--primary {
        color: #fff;
        background: linear-gradient(135deg, #0c6b50, #084b39);
      }

      &--ghost {
        color: #0c6b50;
        border: 1rpx solid #0c6b50;
      }
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;

  .empty-icon {
    font-size: 96rpx;
  }

  .empty-text {
    margin-top: 24rpx;
    font-size: 32rpx;
    font-weight: 600;
    color: #333;
  }

  .empty-sub {
    margin-top: 12rpx;
    font-size: 26rpx;
    color: #999;
  }

  .empty-btn {
    margin-top: 40rpx;
    padding: 20rpx 56rpx;
    font-size: 28rpx;
    color: #fff;
    background: linear-gradient(135deg, #0c6b50, #084b39);
    border-radius: 40rpx;
  }
}
</style>