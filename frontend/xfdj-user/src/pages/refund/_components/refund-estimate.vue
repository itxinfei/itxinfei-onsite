<script lang="ts" setup>
/**
 * 退款页 · 预计可退试算卡（原型 c-refund.html `.refund-amount` / `.refund-detail` / `.refund-note`）。
 *
 * props: amount（可退金额文本）、ratioBadge（比例档位文案）、auditBadge（审批档位文案）、
 *        lines（明细行 {label, value}，最后一行按 is-total 汇总渲染）、note（规则说明）
 * 依赖：共享 `.section--panel` / `.sec-label` / `.sec-hint` / `.fee-line`（费用行唯一来源）。
 */
defineOptions({ name: 'RefundEstimate' })

import FeeLines from '@/components/FeeLines.vue'

withDefaults(defineProps<{
  amount: string
  ratioBadge: string
  auditBadge: string
  lines: Array<{ label: string, value: string }>
  note?: string
  /** 待核算态：08 无 C 端试算端点，提交前用中号字展示「待核算」而非大字号金额 */
  pending?: boolean
}>(), { note: '', pending: false })
</script>

<template>
  <section class="section section--panel" aria-label="预计可退试算">
    <view class="sec-label">
      预计可退<text class="sec-hint">{{ pending ? '提交后核算' : '实时试算' }}</text>
    </view>
    <view class="refund-amount">
      <text :class="['refund-amount__num', { 'refund-amount__num--pending': pending }]">
        <text v-if="!pending" class="refund-amount__unit">¥</text>{{ amount }}
      </text>
      <view class="refund-badges">
        <text class="tier-badge">{{ ratioBadge }}</text>
        <text class="tier-badge tier-badge--audit">{{ auditBadge }}</text>
      </view>
    </view>
    <view class="refund-detail">
      <FeeLines :lines="lines" gap="var(--space-2xs)" />
    </view>
    <view v-if="note" class="refund-note">
      <image class="icon" src="/static/proto/icons/i-complaint-ink2.svg" mode="aspectFit" />
      {{ note }}
    </view>
  </section>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-refund.html（组件私有；提示图标 14 等固定值按原型） */
.refund-amount {
  display: flex;
  align-items: baseline;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.refund-amount__num {
  font-family: var(--font-num);
  font-size: var(--text-display-xl);
  font-weight: 800;
  line-height: 1;
  color: var(--color-alert);
}

.refund-amount__unit {
  font-size: var(--text-xl);
}

/* 待核算：不用 display-xl 大字号，避免中文撑成两行 */
.refund-amount__num--pending {
  font-size: var(--text-xl);
  font-weight: 700;
  color: var(--color-warn-text);
}

.refund-badges {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-2xs);
}

.tier-badge {
  padding: var(--space-3xs) var(--space-sm);
  font-size: var(--text-xs);
  font-weight: 600;
  background: var(--color-warn-soft);
  border-radius: var(--radius-xs);
  color: var(--color-warn-text);
}

.tier-badge--audit {
  background: var(--color-success-soft);
  color: var(--color-success-text);
}

.refund-detail {
  margin-top: var(--space-md);
}

.refund-note {
  display: inline-flex;
  align-items: flex-start;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
  padding: var(--space-2xs) var(--space-sm);
  font-size: var(--text-xs);
  background: var(--color-accent-soft-2);
  border-radius: var(--radius-xs);
  color: var(--color-accent-ink);
}

.refund-note .icon {
  flex: none;
  width: 14px;
  height: 14px;
  margin-top: var(--space-3xs);
}
</style>
