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
import EmptyState from '@/components/empty-state.vue'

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
    1: 'var(--color-alert-cta)',
    2: 'var(--color-icon-blue)',
    3: 'var(--color-tag-purple)',
    4: 'var(--color-accent-ink)',
    5: 'var(--color-alert)',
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
    <EmptyState
      v-else-if="!loading"
      icon="no-message"
      text="暂无消息"
      subtext="订单通知、活动消息将显示在这里"
    />

    <!-- 未登录 -->
    <EmptyState v-if="!tokenStore.hasLogin" icon="lock" text="请先登录">
      <template #action>
        <navigator url="/pages/login/index" class="empty-state__btn">去登录</navigator>
      </template>
    </EmptyState>
  </view>
</template>

<style lang="scss" scoped>
.message-page {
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
      font-size: $text-sm;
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
      width: 40rpx;
      height: 6rpx;
      background: var(--color-accent-ink);
      border-radius: $radius-2xs;
      transform: translateX(-50%);
    }
  }
}

.read-all-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: $space-sm $space-md 0;
  padding: $space-snug $space-md;
  background: #fff;
  border-radius: $radius-xs;

  .unread-badge {
    font-size: $text-sm;
    color: var(--color-alert-cta);
  }

  .read-all-btn {
    font-size: $text-sm;
    color: var(--color-accent-ink);
  }
}

.message-list {
  padding: $space-sm $space-md;
}

.message-card {
  display: flex;
  margin-bottom: $space-snug;
  padding: $space-sm $space-md;
  background: #fff;
  border-radius: $radius-card;

  &--unread {
    border-left: 6rpx solid var(--color-accent-ink);
  }

  .card-left {
    flex-shrink: 0;
    margin-right: $space-snug;

    .type-badge {
      padding: $space-2xs $space-xs;
      font-size: $text-2xs;
      color: #fff;
      border-radius: $radius-2xs;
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
        font-size: $text-md;
        font-weight: 600;
        color: var(--color-ink);
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .unread-dot {
        flex-shrink: 0;
        width: 16rpx;
        height: 16rpx;
        margin-left: $space-tight;
        background: var(--color-alert);
        border-radius: 50%;
      }
    }

    .msg-body {
      display: -webkit-box;
      overflow: hidden;
      margin-top: $space-tight;
      font-size: $text-sm;
      color: #666;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }

    .msg-time {
      display: block;
      margin-top: $space-tight;
      font-size: $text-2xs;
      color: #bbb;
    }
  }
}

.load-more {
  padding: $space-sm 0;
  text-align: center;

  .load-text {
    font-size: $text-xs;
    color: #999;
  }
}

/* 空态样式已上移共享组件 @/components/empty-state.vue（P0 共享组件层） */
</style>