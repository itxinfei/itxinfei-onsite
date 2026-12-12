<script lang="ts" setup>
import type { TabKey } from './types'

/**
 * 详情页 Tab 栏（sticky）：服务项目 / 用户评价 / TA 的排班。
 * props：modelValue 当前 Tab
 * emits：update:modelValue 切换（v-model 用法）
 */
defineProps<{ modelValue: TabKey }>()

const emit = defineEmits<{ 'update:modelValue': [key: TabKey] }>()

const tabs: { key: TabKey, label: string }[] = [
  { key: 'services', label: '服务项目' },
  { key: 'reviews', label: '用户评价' },
  { key: 'schedule', label: 'TA 的排班' },
]
</script>

<template>
  <nav class="detail-tabs rise rise--d3">
    <view
      v-for="t in tabs"
      :key="t.key"
      class="detail-tab"
      :class="{ 'is-on': modelValue === t.key }"
      @tap="emit('update:modelValue', t.key)"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      {{ t.label }}
    </view>
  </nav>
</template>

<style lang="scss" scoped>
.detail-tabs {
  position: sticky;
  top: 58px;
  z-index: var(--z-sticky);
  display: flex;
  gap: var(--space-lg);
  padding: 0 var(--space-md);
  background: var(--color-paper);
  border-bottom: 1px solid var(--color-rule);
}

.detail-tab {
  position: relative;
  padding: var(--space-sm) 0;
  font-size: var(--text-md);
  font-weight: 500;
  color: var(--color-muted);
  transition:
    transform var(--dur-micro) var(--ease-out),
    color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.96);
  }
}

/* 切 Tab 只换字色，不做整块底色（原型：选中态靠字重 + 下划线，不是胶囊） */
@media (hover: hover) {
  .detail-tab:hover {
    color: var(--color-accent-deep);
  }
}

.detail-tab.is-on {
  font-weight: 700;
  color: var(--color-ink);
}

.detail-tab.is-on::after {
  position: absolute;
  bottom: -1px;
  left: 50%;
  width: var(--space-lg);
  height: 2px;
  content: '';
  background: var(--color-accent);
  border-radius: 2px;
  transform: translateX(-50%);
}
</style>
