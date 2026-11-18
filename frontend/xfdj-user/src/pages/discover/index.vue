<script lang="ts" setup>
import { onLoad } from '@dcloudio/uni-app'

defineOptions({ name: 'Discover' })

definePage({
  style: {
    navigationBarTitleText: '发现',
  },
})

onLoad(() => {})
</script>

<template>
  <view class="discover-page">
    <view class="placeholder">
      <text class="placeholder__title">发现</text>
      <text class="placeholder__desc">页面待按 docs/prototypes/c-discover.html 1:1 复刻</text>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.discover-page {
  min-height: 100vh;
  padding: $space-md $space-sm;
  background: var(--color-page-bg);
}

.placeholder {
  display: flex;
  flex-direction: column;
  gap: $space-xs;
  padding: $space-lg $space-sm;
  text-align: center;
  background: var(--color-paper);
  border-radius: var(--radius-card);

  &__title {
    font-size: $text-xl;
    font-weight: 800;
    color: var(--color-ink-deep);
  }

  &__desc {
    font-size: $text-sm;
    color: var(--color-muted);
  }
}
</style>
