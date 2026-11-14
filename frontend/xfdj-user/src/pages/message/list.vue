<script lang="ts" setup>
import { onMounted, ref } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import {
  getNotificationList,
  getUnreadCount,
  NOTIFICATION_TYPE_MAP,
  readAllNotifications,
} from '@/api/notification'
import type { INotificationItem } from '@/api/notification'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'MessageList' })

definePage({
  style: {
    navigationBarTitleText: '消息中心',
    enablePullDownRefresh: true,
  },
})

const tokenStore = useTokenStore()

// ---- 类型筛选 Tab ----
const tabs = [
  { key: 0, label: '全部' },
  { key: 1, label: '售后' },
  { key: 2, label: '系统' },
  { key: 3, label: '活动' },
  { key: 4, label: '工单' },
  { key: 5, label: '退款' },
] as const

const activeType = ref<number>(0)

// ---- 数据 ----
const loading = ref(false)
const notifications = ref<INotificationItem[]>([])
const pageNum = ref(1)
const pageSize = 10
const hasMore = ref(true)
const unreadTotal = ref(0)

async function loadData(reset = false) {
  if (!tokenStore.hasLogin) return
  if (loading.value) return
  loading.value = true
  try {
    if (reset) {
      pageNum.value = 1
      notifications.value = []
      hasMore.value = true
    }
    const res = await getNotificationList({
      type: activeType.value || undefined,
      pageNum: pageNum.value,
      pageSize,
    })
    const list = res.records || []
    if (reset) {
      notifications.value = list
    }
    else {
      notifications.value.push(...list)
    }
    hasMore.value = notifications.value.length < res.total
    if (hasMore.value) pageNum.value++
    // 刷新未读数
    refreshUnread()
  }
  catch (err) {
    console.error('加载消息列表失败', err)
  }
  finally {
    loading.value = false
  }
}

async function refreshUnread() {
  if (!tokenStore.hasLogin) return
  try {
    const res = await getUnreadCount()
    unreadTotal.value = res.total
  }
  catch {
    // 静默
  }
}

function switchTab(key: number) {
  activeType.value = key
  loadData(true)
}

async function handleReadAll() {
  if (!unreadTotal.value) {
    uni.showToast({ title: '暂无未读消息', icon: 'none' })
    return
  }
  try {
    await readAllNotifications()
    uni.showToast({ title: '全部已读', icon: 'success' })
    loadData(true)
  }
  catch (err) {
    console.error('全部已读失败', err)
  }
}

function handleTapNotification(item: INotificationItem) {
  if (item.link) {
    uni.navigateTo({
      url: item.link,
      fail: () => {
        uni.switchTab({ url: item.link!, fail: () => {} })
      },
    })
  }
}

function typeLabel(type: number): string {
  return NOTIFICATION_TYPE_MAP[type] || '通知'
}

function typeColor(type: number): string {
  const map: Record<number, string> = {
    1: '#e8730c',
    2: '#1890ff',
    3: '#722ed1',
    4: '#0c6b50',
    5: '#f5222d',
  }
  return map[type] || '#999'
}

onMounted(() => {
  loadData(true)
})

onPullDownRefresh(async () => {
  await loadData(true)
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  if (hasMore.value) loadData()
})
</script>

<template>
  <view class="message-page">
    <!-- 类型 Tab -->
    <view class="tab-bar">
      <view
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-item"
        :class="{ 'tab-item--active': activeType === tab.key }"
        @tap="switchTab(tab.key)"
      >
        <text class="tab-label">{{ tab.label }}</text>
        <view v-if="activeType === tab.key" class="tab-indicator" />
      </view>
    </view>

    <!-- 全部已读 -->
    <view v-if="unreadTotal > 0" class="read-all-bar" @tap="handleReadAll">
      <text class="unread-badge">{{ unreadTotal }} 条未读</text>
      <text class="read-all-btn">全部已读 ›</text>
    </view>

    <!-- 消息列表 -->
    <view v-if="notifications.length" class="message-list">
      <view
        v-for="item in notifications"
        :key="item.id"
        class="message-card"
        :class="{ 'message-card--unread': item.isRead === 0 }"
        @tap="handleTapNotification(item)"
      >
        <view class="card-left">
          <view class="type-badge" :style="{ background: typeColor(item.type) }">
            {{ typeLabel(item.type) }}
          </view>
        </view>
        <view class="card-content">
          <view class="card-header">
            <text class="msg-title">{{ item.title }}</text>
            <view v-if="item.isRead === 0" class="unread-dot" />
          </view>
          <text class="msg-body">{{ item.body }}</text>
          <text class="msg-time">{{ item.createdAt }}</text>
        </view>
      </view>
      <!-- 加载更多 -->
      <view v-if="loading" class="load-more">
        <text class="load-text">加载中...</text>
      </view>
      <view v-else-if="!hasMore" class="load-more">
        <text class="load-text">没有更多了</text>
      </view>
    </view>

    <!-- 空状态 -->
    <view v-else-if="!loading" class="empty-state">
      <text class="empty-icon">🔔</text>
      <text class="empty-text">暂无消息</text>
      <text class="empty-sub">订单通知、活动消息将显示在这里</text>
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
.message-page {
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
      font-size: 26rpx;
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
      width: 40rpx;
      height: 6rpx;
      background: #0c6b50;
      border-radius: 3rpx;
      transform: translateX(-50%);
    }
  }
}

.read-all-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 24rpx 32rpx 0;
  padding: 20rpx 28rpx;
  background: #fff;
  border-radius: 16rpx;

  .unread-badge {
    font-size: 26rpx;
    color: #e8730c;
  }

  .read-all-btn {
    font-size: 26rpx;
    color: #0c6b50;
  }
}

.message-list {
  padding: 24rpx 32rpx;
}

.message-card {
  display: flex;
  margin-bottom: 20rpx;
  padding: 24rpx 28rpx;
  background: #fff;
  border-radius: 20rpx;

  &--unread {
    border-left: 6rpx solid #0c6b50;
  }

  .card-left {
    flex-shrink: 0;
    margin-right: 20rpx;

    .type-badge {
      padding: 8rpx 16rpx;
      font-size: 22rpx;
      color: #fff;
      border-radius: 8rpx;
    }
  }

  .card-content {
    flex: 1;
    min-width: 0;

    .card-header {
      display: flex;
      align-items: center;

      .msg-title {
        flex: 1;
        overflow: hidden;
        font-size: 28rpx;
        font-weight: 600;
        color: #1a1a1a;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .unread-dot {
        flex-shrink: 0;
        width: 16rpx;
        height: 16rpx;
        margin-left: 12rpx;
        background: #f5222d;
        border-radius: 50%;
      }
    }

    .msg-body {
      display: -webkit-box;
      overflow: hidden;
      margin-top: 10rpx;
      font-size: 26rpx;
      color: #666;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }

    .msg-time {
      display: block;
      margin-top: 12rpx;
      font-size: 22rpx;
      color: #bbb;
    }
  }
}

.load-more {
  padding: 24rpx 0;
  text-align: center;

  .load-text {
    font-size: 24rpx;
    color: #999;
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