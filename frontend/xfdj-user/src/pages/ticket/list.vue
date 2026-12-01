<script lang="ts" setup>
/**
 * 我的工单（C 端）—— 08 §5.27 `GET /api/v1/customer/cs/tickets`（TicketListResp）。
 *
 * 结构：page-head（返回 + 标题）→ 骨架屏 / 空态 / 错误态 → 工单卡列表
 *       （工单号 · 标题 · 类型/优先级/状态标签 · 创建时间）。
 * 口径：六态 90-95 标签取 25 §8.1（utils/ticket）；状态推进由运营端驱动，C 端只读。
 * 入口：投诉创建成功态「查看工单详情」→ 详情页；本页由详情页返回时经 onShow 刷新。
 */
import { onLoad, onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import EmptyState from '@/components/empty-state.vue'
import SkeletonList from '@/components/skeleton-list.vue'
import { getMyTickets, TICKET_PRIORITY_MAP, TICKET_TYPE_MAP } from '@/api/ticket'
import type { ITicketListItem } from '@/api/ticket'
import { TICKET_STATUS_LABEL } from '@/utils/ticket'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'TicketList' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '我的工单',
    enablePullDownRefresh: true,
  },
})

const tokenStore = useTokenStore()
const loading = ref(false)
const loadError = ref(false)
const tickets = ref<ITicketListItem[]>([])
/** 是否已完成过首屏加载（onShow 首次与 onLoad 同帧，避免重复请求） */
const loaded = ref(false)

/** 状态标签：优先后端下发 statusLabel，缺失时本地按 25 §8.1 兜底 */
function statusLabelOf(t: ITicketListItem): string {
  return t.statusLabel || TICKET_STATUS_LABEL[t.status] || '处理中'
}

function metaOf(t: ITicketListItem): string {
  const type = TICKET_TYPE_MAP[t.ticketType] || '工单'
  const priority = TICKET_PRIORITY_MAP[t.priority] || ''
  return [type, priority].filter(Boolean).join(' · ')
}

async function loadData() {
  if (!tokenStore.hasLogin) {
    tickets.value = []
    loaded.value = true
    return
  }
  loading.value = true
  loadError.value = false
  try {
    tickets.value = await getMyTickets() || []
  }
  catch (e) {
    console.error('加载我的工单失败:', e)
    loadError.value = true
  }
  finally {
    loading.value = false
    loaded.value = true
    uni.stopPullDownRefresh()
  }
}

function goDetail(t: ITicketListItem) {
  uni.navigateTo({ url: `/pages/ticket/detail?ticketNo=${t.ticketNo}` })
}

onLoad(loadData)
// 从详情页返回时刷新列表状态（运营侧可能已推进）
onShow(() => {
  if (loaded.value)
    void loadData()
})
onPullDownRefresh(loadData)
</script>

<template>
  <view class="app">
    <text class="visually-hidden">我的工单</text>

    <app-page-head title="我的工单" />

    <SkeletonList v-if="loading && !loaded" :rows="3" />

    <EmptyState
      v-else-if="!tokenStore.hasLogin"
      icon="lock"
      text="请先登录"
      subtext="登录后可查看投诉工单的处理进度"
    >
      <template #action>
        <navigator url="/pages/login/index" class="empty-state__btn">
          <text>去登录</text>
        </navigator>
      </template>
    </EmptyState>

    <EmptyState
      v-else-if="loadError"
      icon="no-result"
      text="加载失败"
      subtext="网络异常，请下拉重试"
    />

    <EmptyState
      v-else-if="loaded && !tickets.length"
      icon="no-content"
      text="暂无工单"
      subtext="提交投诉后可在工单详情查看处理进度"
    >
      <template #action>
        <navigator url="/pages/index/index" switch-tab class="empty-state__btn">
          <text>去下单</text>
        </navigator>
      </template>
    </EmptyState>

    <view v-else class="ticket-list" aria-label="工单列表">
      <view
        v-for="t in tickets"
        :key="t.ticketNo"
        class="ticket-row"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="goDetail(t)"
      >
        <view class="ticket-row__head">
          <text class="ticket-row__title">{{ t.title }}</text>
          <text class="tag" :class="t.status === 95 ? 'tag--done' : 'tag--warn'">{{ statusLabelOf(t) }}</text>
        </view>
        <text class="ticket-row__meta">{{ metaOf(t) }}</text>
        <view class="ticket-row__foot">
          <text class="ticket-row__no">{{ t.ticketNo }}</text>
          <text class="ticket-row__time">{{ t.createdAt }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 列表卡形态沿用原型 .list-row 家族（favorites/footprint 同款），全 token */
.ticket-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--page-gutter) var(--space-lg);
}

.ticket-row {
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.ticket-row__head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  min-width: 0;
}

.ticket-row__title {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink-deep);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ticket-row__meta {
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.ticket-row__foot {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: var(--space-sm);
}

.ticket-row__no,
.ticket-row__time {
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
</style>
