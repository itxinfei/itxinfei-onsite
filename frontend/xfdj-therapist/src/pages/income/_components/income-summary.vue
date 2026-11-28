<script lang="ts" setup>
/**
 * 收入 · 概览卡（38 §5.2 ①；原型 t-earnings.html 顶部三格）。
 *
 * 用途：本月收入 / 累计收入 / 待结算三格 + 两条竖分隔。
 * props：summary 收入汇总（加载中或失败显示 —，不伪装零收入）。
 * 依赖令牌：style/tokens.scss；.card 外观由 style/app-shell.scss 提供，本组件只覆盖背景与排列。
 */
import type { IIncomeSummary } from '@/api/therapist/types'
import { formatPrice } from '@/utils'

defineProps<{ summary: IIncomeSummary | null }>()
</script>

<template>
  <view class="card summary-card">
    <view class="summary-item">
      <text class="summary-num">{{ summary ? formatPrice(summary.monthIncome, true) : '—' }}</text>
      <text class="summary-label">本月收入</text>
    </view>
    <view class="summary-divider" />
    <view class="summary-item">
      <text class="summary-num">{{ summary ? formatPrice(summary.totalIncome, true) : '—' }}</text>
      <text class="summary-label">累计收入</text>
    </view>
    <view class="summary-divider" />
    <view class="summary-item">
      <text class="summary-num summary-num--pending">{{ summary ? formatPrice(summary.pendingSettle, true) : '—' }}</text>
      <text class="summary-label">待结算</text>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.summary-card {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  background: var(--color-accent-ink);
  border-color: var(--color-accent-ink);
}
.summary-item {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
}
.summary-num {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--color-ink-inverse);
}
.summary-num--pending {
  color: var(--color-accent-mid);
}
.summary-label {
  font-size: var(--text-2xs);
  color: var(--color-accent-mid);
}
.summary-divider {
  width: var(--rule-hair);
  height: var(--space-xl);
  background: oklch(100% 0 0 / 0.18);
}
</style>
