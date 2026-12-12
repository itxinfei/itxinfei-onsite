<script lang="ts" setup>
import { computed } from 'vue'
import { ORDER_STATUS } from '@/api/types/order'

/**
 * 订单态头部：状态标题/副标题/图标随 status 变化。
 * props：status 订单状态（25 状态机 0-13）、orderNo 订单号、
 *        timerText 服务计时文本、showTimer 是否展示计时（态 5 才有）
 * emits：无（纯展示）
 */
const props = defineProps<{
  status: number
  orderNo: string
  timerText: string
  showTimer: boolean
}>()

// 状态文案唯一权威：25 v1.13 §1.1（0-13；6a 为 status=6 + confirm_status=1 子态）
const STATE_TEXT: Record<number, { title: string, sub: string }> = {
  [ORDER_STATUS.PENDING_PAY]: { title: '待支付', sub: '请在 15 分钟内完成支付，超时自动取消' },
  [ORDER_STATUS.PENDING_ACCEPT]: { title: '待接单', sub: '等待商户指派技师' },
  [ORDER_STATUS.DISPATCHED]: { title: '已派单', sub: '技师已接单，等待出发' },
  [ORDER_STATUS.DEPARTED]: { title: '技师出发', sub: '技师正在赶来，请保持电话畅通' },
  [ORDER_STATUS.ARRIVED]: { title: '已到达', sub: '技师已到达服务地址' },
  [ORDER_STATUS.IN_SERVICE]: { title: '服务中', sub: '技师正在为您提供服务' },
  [ORDER_STATUS.PENDING_CONFIRM]: { title: '待用户确认', sub: '服务结束 · 请确认完成（24h 超时默认通过）' },
  [ORDER_STATUS.COMPLETED]: { title: '已完成', sub: '订单已完成，期待您的评价' },
  [ORDER_STATUS.SETTLEMENT_PENDING]: { title: '待分账', sub: '订单已完成，平台结算中' },
  [ORDER_STATUS.AFTER_SALE]: { title: '售后中', sub: '售后处理中，请耐心等待' },
  [ORDER_STATUS.REFUNDING]: { title: '退款中', sub: '退款已受理，等待微信退款回调' },
  [ORDER_STATUS.REFUNDED]: { title: '已退款', sub: '退款已到账' },
  [ORDER_STATUS.CANCELLED]: { title: '已取消', sub: '订单已取消' },
  [ORDER_STATUS.SETTLED]: { title: '已分账', sub: '订单已完成结算' },
}

const stateHead = computed(() => STATE_TEXT[props.status] ?? { title: '订单详情', sub: '' })

// 态 5 用运行图标，其余用完成勾（对齐原型 setState 的 ICON_RUN / ICON_CHECK 切换）
const stateIcon = computed(() =>
  props.status === ORDER_STATUS.PENDING_CONFIRM || props.status >= ORDER_STATUS.COMPLETED
    ? '/static/proto/icons/i-48.svg'
    : '/static/proto/icons/i-52.svg',
)
</script>

<template>
  <view class="state-head rise" aria-label="订单状态">
    <view class="state-head__top">
      <view class="state-dot">
        <image class="icon" :src="stateIcon" mode="aspectFit" />
      </view>
      <view class="state-head__text">
        <text class="state-head__title">{{ stateHead.title }}</text>
        <text class="state-head__sub">{{ stateHead.sub }}</text>
      </view>
      <text v-if="showTimer" class="state-head__timer">{{ timerText }}</text>
    </view>
    <view class="state-head__orderno">
      订单号 <text class="b">{{ orderNo }}</text>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.state-head {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.state-head__top {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.state-dot {
  display: grid;
  flex: none;
  place-items: center;
  width: 40px;
  height: 40px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.state-dot .icon {
  width: var(--icon-md);
  height: var(--icon-md);
}

/* 原型为匿名 div（flex item）；显式 flex:1 + min-width:0 保证长标题不顶开 timer */
.state-head__text {
  flex: 1;
  min-width: 0;
}

.state-head__title {
  display: block;
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink-deep);
}

.state-head__sub {
  display: block;
  margin-top: var(--space-3xs);
  font-size: var(--text-sm);
  color: var(--color-muted);
}

.state-head__timer {
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-xl);
  font-weight: 700;
  color: var(--color-accent-ink);
  font-variant-numeric: tabular-nums;
}

.state-head__orderno {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-rule);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

/* 原型 <b> 走 app.css:9 strong,b{font-weight:600}，vue 用 .b 需显式补齐数字字体 */
.state-head__orderno .b {
  font-family: var(--font-num);
  font-weight: 600;
  color: var(--color-ink);
}
</style>
