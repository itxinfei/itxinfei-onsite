<script lang="ts" setup>
/**
 * 我的 · 功能三栏（收藏 / 足迹 / 投诉）。
 * props：无
 * emits：select(key) —— 页面决定跳转或提示
 */
const emit = defineEmits<{ select: [key: string] }>()

const FNS = [
  { key: 'favorites', label: '收藏', icon: '/static/proto/icons/i-heart-ink2.svg' },
  { key: 'footprint', label: '足迹', icon: '/static/proto/icons/i-footprint-ink2.svg' },
  { key: 'complaint', label: '投诉', icon: '/static/proto/icons/i-complaint-ink2.svg' },
]
</script>

<template>
  <section class="fn-row rise rise--d3" aria-label="个人功能">
    <view
      v-for="f in FNS"
      :key="f.key"
      class="fn"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="emit('select', f.key)"
    >
      <image class="icon" :src="f.icon" mode="aspectFit" />
      {{ f.label }}
    </view>
  </section>
</template>

<style lang="scss" scoped>
.fn-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1px;
  margin: var(--space-xs) var(--page-gutter) 0;
  overflow: hidden;
  background: var(--color-rule);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.fn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--space-2xs);
  padding: var(--space-sm) 0;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
  background: var(--color-paper);
  transition:
    transform var(--dur-micro) var(--ease-out),
    color var(--dur-micro) var(--ease-out);

  .icon {
    width: var(--icon-md);
    height: var(--icon-md);
    color: var(--color-ink-2);
  }

  &:active {
    transform: scale(0.94);
  }
}

@media (hover: hover) {
  .fn:hover {
    color: var(--color-accent-deep);
  }
}
</style>
