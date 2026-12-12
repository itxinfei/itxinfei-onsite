<script lang="ts" setup>
/**
 * 工单详情（C 端）—— 08 §5.27 `GET /api/v1/customer/cs/tickets/{ticketNo}`（TicketDetailResp）。
 *
 * 结构：page-head → 六态进度（TicketProgress）→ 工单信息 → 处理结果 → IM 会话（STUB）→ 证据附件（M2）。
 * 口径：六态标签 25 §8.1（utils/ticket）；裁决结果字典 07 ticket.resolution_type；
 *       M1 无 ticket_log，中间节点时间不可得，只展示 createdAt/closedAt，不编造。
 * 边界：附件上传 / 操作时间线 = M2（后端 TicketServiceImpl 明示），本批仅占位说明。
 */
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import EmptyState from '@/components/empty-state.vue'
import SkeletonList from '@/components/skeleton-list.vue'
import TicketImCard from '@/components/ticket-im-card.vue'
import TicketProgress from '@/components/ticket-progress.vue'
import { getTicketDetail, TICKET_PRIORITY_MAP, TICKET_TYPE_MAP } from '@/api/ticket'
import type { ITicketDetailResp } from '@/api/ticket'
import { buildTicketSteps, TICKET_RESOLUTION_MAP, TICKET_STATUS_LABEL } from '@/utils/ticket'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'TicketDetail' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '工单详情',
  },
})

const tokenStore = useTokenStore()
const ticketNo = ref('')
const loading = ref(false)
const loaded = ref(false)
const loadError = ref(false)
const detail = ref<ITicketDetailResp | null>(null)

/** 状态文案：优先后端下发 statusLabel，缺失时本地按 25 §8.1 兜底 */
const statusLabel = computed(() =>
  (detail.value && (detail.value.statusLabel || TICKET_STATUS_LABEL[detail.value.status])) || '',
)

/** 六态进度节点（90-95）；中间节点时间 M1 不可得，buildTicketSteps 已保证留空 */
const steps = computed(() => {
  const d = detail.value
  if (!d)
    return []
  return buildTicketSteps(d.status, d.createdAt, d.closedAt)
})

/** 裁决结果文案（07 resolution_type；未知值回退原数字，不发明文案） */
const resolutionLabel = computed(() => {
  const t = detail.value?.resolutionType
  if (t == null)
    return ''
  return TICKET_RESOLUTION_MAP[t] || `#${t}`
})

/** 处理结果区：三者皆空则不渲染（未裁决/未关闭） */
const showResolution = computed(() => {
  const d = detail.value
  if (!d)
    return false
  return Boolean(resolutionLabel.value || d.resolutionNote || d.closedAt)
})

function metaOf(): string {
  const d = detail.value
  if (!d)
    return ''
  const type = d.ticketTypeLabel || TICKET_TYPE_MAP[d.ticketType] || ''
  const priority = d.priorityLabel || TICKET_PRIORITY_MAP[d.priority] || ''
  return [type, priority].filter(Boolean).join(' · ')
}

async function loadData() {
  if (!tokenStore.hasLogin || !ticketNo.value) {
    loaded.value = true
    return
  }
  loading.value = true
  loadError.value = false
  try {
    detail.value = await getTicketDetail(ticketNo.value)
  }
  catch (e) {
    console.error('加载工单详情失败:', e)
    loadError.value = true
  }
  finally {
    loading.value = false
    loaded.value = true
  }
}

/** IM 通道 M1 为 STUB（35 #23）：发送提示未开放，不报错 */
function handleSendIm() {
  uni.showToast({ title: 'IM 会话尚未开放', icon: 'none' })
}

onLoad((options) => {
  ticketNo.value = options?.ticketNo || ''
  void loadData()
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">工单详情</text>

    <app-page-head title="工单详情" />

    <SkeletonList v-if="loading && !loaded" :rows="4" :cover="false" />

    <EmptyState
      v-else-if="!tokenStore.hasLogin"
      icon="lock"
      text="请先登录"
      subtext="登录后可查看工单处理进度"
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
      subtext="网络异常，请返回重试"
    />

    <EmptyState
      v-else-if="loaded && !detail"
      icon="no-content"
      text="工单不存在"
      subtext="链接已失效或工单已被删除"
    />

    <template v-else-if="detail">
      <TicketProgress :no="detail.ticketNo" :status-label="statusLabel" :nodes="steps" />

      <!-- 工单信息 -->
      <section class="info-card rise rise--d1" aria-label="工单信息">
        <text class="info-card__title">{{ detail.title }}</text>
        <view class="info-card__meta">
          <text class="tag" :class="detail.status === 95 ? 'tag--done' : 'tag--warn'">{{ statusLabel }}</text>
          <text class="info-card__meta-text">{{ metaOf() }}</text>
        </view>
        <view class="info-row">
          <text class="info-row__label">工单号</text>
          <text class="info-row__value">{{ detail.ticketNo }}</text>
        </view>
        <view v-if="detail.orderNo" class="info-row">
          <text class="info-row__label">关联订单</text>
          <text class="info-row__value">{{ detail.orderNo }}</text>
        </view>
        <view class="info-row">
          <text class="info-row__label">提交时间</text>
          <text class="info-row__value">{{ detail.createdAt }}</text>
        </view>
        <view class="info-row info-row--top">
          <text class="info-row__label">问题描述</text>
          <text class="info-row__value info-row__value--wrap">{{ detail.description }}</text>
        </view>
      </section>

      <!-- 处理结果：未裁决/未关闭时不渲染 -->
      <section v-if="showResolution" class="info-card rise rise--d2" aria-label="处理结果">
        <text class="info-card__heading">处理结果</text>
        <view v-if="resolutionLabel" class="info-row">
          <text class="info-row__label">裁决类型</text>
          <text class="info-row__value">{{ resolutionLabel }}</text>
        </view>
        <view v-if="detail.resolutionNote" class="info-row info-row--top">
          <text class="info-row__label">裁决说明</text>
          <text class="info-row__value info-row__value--wrap">{{ detail.resolutionNote }}</text>
        </view>
        <view v-if="detail.closedAt" class="info-row">
          <text class="info-row__label">关闭时间</text>
          <text class="info-row__value">{{ detail.closedAt }}</text>
        </view>
      </section>

      <!-- IM 会话流：M1 仅展示，发送置灰（35 #23 STUB） -->
      <TicketImCard empty="暂无会话消息" @send="handleSendIm" />

      <!-- 证据附件：M2 开放，当前仅占位说明 -->
      <section class="attach-card rise rise--d3" aria-label="证据附件">
        <text class="attach-card__title">证据附件</text>
        <text class="attach-card__hint">补充举证与附件管理将在后续版本开放</text>
      </section>
    </template>
  </view>
</template>

<style lang="scss" scoped>
/* 形态沿用工单域卡片家族（ticket-progress / ticket-im-card 同款），全 token */
.info-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.info-card__title {
  font-size: var(--text-md);
  font-weight: 700;
  line-height: var(--leading-tight);
  color: var(--color-ink-deep);
}

.info-card__heading {
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.info-card__meta {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.info-card__meta-text {
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.info-row {
  display: flex;
  align-items: baseline;
  gap: var(--space-sm);
}

.info-row--top {
  align-items: flex-start;
}

.info-row__label {
  flex: none;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.info-row__value {
  flex: 1;
  min-width: 0;
  font-family: var(--font-num);
  font-size: var(--text-xs);
  color: var(--color-ink);
  text-align: right;
}

.info-row__value--wrap {
  font-family: var(--font-text);
  line-height: var(--leading-normal);
  white-space: pre-wrap;
  word-break: break-word;
  text-align: left;
}

.attach-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin: var(--space-sm) var(--page-gutter) var(--space-lg);
  padding: var(--space-md);
  background: var(--color-paper-2);
  border-radius: var(--radius-card);
}

.attach-card__title {
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.attach-card__hint {
  font-size: var(--text-xs);
  color: var(--color-muted);
}
</style>
