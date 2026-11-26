<script lang="ts" setup>
/**
 * 退款页 · 审批分级四档（原型 c-refund.html `.tier-list` / `.tier-item`）。
 *
 * props: items（{ range, level, time }）、current（当前档下标，高亮用 is-now）
 * 依赖：共享 `.section--panel` / `.sec-label` / `.sec-hint`。
 */
defineOptions({ name: 'RefundTiers' })

withDefaults(defineProps<{
  items: Array<{ range: string, level: string, time: string }>
  current?: number
}>(), { current: 0 })
</script>

<template>
  <section class="section section--panel" aria-label="审批分级">
    <view class="sec-label">
      审批分级<text class="sec-hint">按退款金额</text>
    </view>
    <view class="tier-list">
      <view
        v-for="(item, i) in items"
        :key="item.range"
        class="tier-item"
        :class="{ 'is-now': i === current }"
      >
        <text class="tier-item__range">{{ item.range }}</text>
        <text class="tier-item__level">{{ item.level }}</text>
        <text class="tier-item__time">{{ item.time }}</text>
      </view>
    </view>
  </section>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-refund.html（组件私有；范围列 116 按原型字面值） */
.tier-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
}

.tier-item {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-2xs) var(--space-sm);
  border: 1px solid var(--color-rule);
  border-radius: var(--radius-xs);
}

.tier-item.is-now {
  background: var(--color-accent-soft);
  border-color: var(--color-accent-deep);
}

.tier-item__range {
  flex: none;
  width: 116px;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}

.tier-item__level {
  flex: 1;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.tier-item__time {
  flex: none;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.tier-item.is-now .tier-item__level {
  font-weight: 600;
  color: var(--color-accent-ink);
}
</style>
