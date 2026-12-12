<script lang="ts" setup>
/**
 * 收入 · 结算说明卡（38 §5.2 ②；M1 为说明态，不展示虚构数字）。
 *
 * 用途：T+1 自动结算标题 + 模拟结算标签 + 可结算余额 + 到账口径提示。
 * props：summary 收入汇总（取 pendingSettle 作为可结算余额）。
 * 依赖令牌：style/tokens.scss；.card 外观由 style/app-shell.scss 提供。
 */
import type { IIncomeSummary } from '@/api/therapist/types'
import { formatPrice } from '@/utils'

defineProps<{ summary: IIncomeSummary | null, error?: boolean }>()
</script>

<template>
  <view class="card settle-card">
    <view class="settle-head">
      <text class="settle-title">T+1 自动结算</text>
      <text class="settle-tag">模拟结算</text>
    </view>
    <view class="settle-line">
      可结算余额：<text class="settle-amount">{{ error ? '—' : summary ? formatPrice(summary.pendingSettle, true) : '—' }}</text>
    </view>
    <view class="settle-tip">
      实际到账以运营结算单为准，结算周期以平台规则为准。
    </view>
  </view>
</template>

<style lang="scss" scoped>
.settle-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.settle-title {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}
.settle-tag {
  padding: var(--space-3xs) var(--space-xs);
  border-radius: var(--radius-xs);
  background: var(--color-accent-mid);
  color: var(--color-accent-ink);
  font-size: var(--text-2xs);
  font-weight: 600;
}
.settle-line {
  margin-top: var(--space-tight);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.settle-amount {
  font-family: var(--font-num);
  font-weight: 600;
  color: var(--color-alert-strong);
}
.settle-tip {
  margin-top: var(--space-2xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
  line-height: var(--leading-snug);
}
</style>
