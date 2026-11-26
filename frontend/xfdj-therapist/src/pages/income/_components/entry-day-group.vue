<script lang="ts" setup>
/**
 * 收入 · 按日分组的流水卡（38 §5.2 ③ 瀑布流）。
 *
 * 用途：日头（日期 + 星期）+ 该日全部流水行（类型 / 订单号 / 金额 / 时分）。
 * props：group 单日分组 `{ date, list }`；列表分组与筛选由页面负责，组件只做展示口径。
 * 依赖令牌：style/tokens.scss；.card 外观由 style/app-shell.scss 提供。
 */
import type { IIncomeEntry } from '@/api/therapist/types'
import { formatPrice } from '@/utils'

defineProps<{ group: { date: string, list: IIncomeEntry[] } }>()

function typeLabel(type: string) {
  switch (type) {
    case 'ORDER_INCOME': return '服务报酬'
    default: return '收入'
  }
}

const timeHm = (time: string) => (time ? time.slice(11, 16) : '')

function weekdayOf(date: string): string {
  const d = new Date(`${date}T00:00:00`)
  if (Number.isNaN(d.getTime()))
    return ''
  return ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][d.getDay()]
}
</script>

<template>
  <view class="day-group">
    <view class="day-head">
      <text class="day-date">{{ group.date }}</text>
      <text class="day-week">{{ weekdayOf(group.date) }}</text>
    </view>
    <view class="card entry-card">
      <view v-for="(entry, idx) in group.list" :key="entry.orderNo + idx" class="entry">
        <view class="entry-left">
          <text class="entry-title">{{ typeLabel(entry.type) }}</text>
          <text class="entry-no">订单 {{ entry.orderNo }}</text>
        </view>
        <view class="entry-right">
          <text class="entry-amount">+{{ formatPrice(entry.amount, true) }}</text>
          <text class="entry-time">{{ timeHm(entry.time) }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.day-group {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
}
.day-head {
  display: flex;
  align-items: baseline;
  gap: var(--space-xs);
  padding-left: var(--space-2xs);
}
.day-date {
  font-family: var(--font-num);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-ink-2);
}
.day-week {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.entry-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}
.entry {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-xs);
}
.entry-left {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
}
.entry-title {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}
.entry-no {
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.entry-right {
  flex: none;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: var(--space-3xs);
}
.entry-amount {
  font-family: var(--font-num);
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-accent-ink);
}
.entry-time {
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
</style>
