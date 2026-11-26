<script lang="ts" setup>
/**
 * 我的 · 城市快讯条（左标题 + 右开城动态）。
 * props：无（开城数据未接口化，沿用原型文案）
 * emits：tap（示例数据，点击由页面提示）
 */
const emit = defineEmits<{ tap: [] }>()
</script>

<template>
  <section class="news-card rise rise--d4" aria-label="城市快讯">
    <text class="news-title">城市<text class="em">快讯</text></text>
    <view class="news-link" hover-class="press-hover" :hover-stay-time="80" @tap="emit('tap')">
      毕节于2025-05-16日开通服务 ›
    </view>
  </section>
</template>

<style lang="scss" scoped>
.news-card {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  height: var(--geo-news-card-h);
  margin: var(--space-xs) var(--page-gutter) 0;
  padding: 6px var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.news-title {
  flex: none;
  font-size: var(--text-lg);
  font-weight: 800;

  .em {
    font-style: normal;
    color: var(--color-accent-deep);
  }
}

.news-link {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: flex-end;
  gap: var(--space-2xs);
  min-width: 0;
  overflow: hidden;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-accent-deep);
  white-space: nowrap;
  transition:
    transform var(--dur-micro) var(--ease-out),
    color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}
</style>
