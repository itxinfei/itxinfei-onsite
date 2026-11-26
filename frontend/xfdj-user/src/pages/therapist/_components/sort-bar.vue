<script lang="ts" setup>
/**
 * 排序条（原型 6 项：「综合」无箭头，距离/评分带排序箭头）。
 * 只负责展示与点击；不支持的排序项由页面提示（后端 sort 仅 distance/rating/orders）。
 * props：active 当前选中 key
 * emits：select(key)
 */
import type { ISortItem } from './list-types'

defineProps<{ active: string }>()
const emit = defineEmits<{ select: [key: string] }>()

const SORTS: ISortItem[] = [
  { key: 'default', label: '综合', arrow: false },
  { key: 'distance', label: '距离', arrow: true },
  { key: 'rating', label: '评分', arrow: true },
  { key: 'good', label: '好评率', arrow: false },
  { key: 'orders', label: '接单量', arrow: false },
  { key: 'new', label: '新人', arrow: false },
]
</script>

<template>
  <view class="sort-bar">
    <view
      v-for="s in SORTS"
      :key="s.key"
      class="sort-btn"
      :class="{ 'is-on': active === s.key }"
      @tap="emit('select', s.key)"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      {{ s.label }}
      <image
        v-if="s.arrow"
        class="icon"
        :src="active === s.key ? '/static/proto/icons/i-sort-accent.svg' : '/static/proto/icons/i-sort-ink2.svg'"
        mode="aspectFit"
      />
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 原型 .sort-bar：padding 8/12、白底、下边框、gap 12 */
.sort-bar {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-xs) var(--page-gutter);
  overflow-x: auto;
  scrollbar-width: none;
  background: var(--color-paper);
  border-bottom: 1px solid var(--color-rule);
}

.sort-bar::-webkit-scrollbar {
  display: none;
}

.sort-btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}
</style>
