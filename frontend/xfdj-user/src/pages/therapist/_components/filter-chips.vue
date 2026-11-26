<script lang="ts" setup>
/**
 * 筛选 chip 条（原型 6 项，默认选中：5km 内 / 只看在线）。
 * props：chips（label + on）
 * emits：toggle(index) —— 等级/标签两个 ▼ 项由页面转去打开筛选面板
 */
import type { IChip } from './list-types'

defineProps<{ chips: IChip[] }>()
const emit = defineEmits<{ toggle: [index: number] }>()
</script>

<template>
  <view class="filter-chips">
    <view
      v-for="(c, i) in chips"
      :key="c.label"
      class="chip chip--sm"
      :class="{ 'is-on': c.on }"
      @tap="emit('toggle', i)"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      {{ c.label }}
    </view>
  </view>
</template>

<style lang="scss" scoped>
.filter-chips {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  padding: var(--space-xs) var(--page-gutter);
  overflow-x: auto;
  scrollbar-width: none;
  background: var(--color-page-bg);
}

.filter-chips::-webkit-scrollbar {
  display: none;
}

.chip {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}
</style>
