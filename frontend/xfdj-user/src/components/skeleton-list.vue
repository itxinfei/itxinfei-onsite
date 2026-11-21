<script lang="ts" setup>
/**
 * 通用列表骨架屏 —— 全端唯一来源。
 *
 * 用途：异步列表首屏加载占位（54 报告阶段二 #6「接口 catch + 错误 toast/重试；补加载骨架屏」）。
 * 设计口径：
 * - 色块一律走 tokens.scss 令牌（--color-rule / --color-paper / --card-border），禁硬编码色值。
 * - 动效用 opacity 呼吸，不用 linear-gradient：项目已裁「四端渐变收敛纯色」
 *   （05 第 165 批，全站 linear-gradient/radial-gradient 清零），shimmer 不例外。
 * - 各行 animation-delay 错开，形成自上而下的波浪，避免整块同步闪烁。
 *
 * 用法：
 *   <SkeletonList :rows="3" />
 *   <SkeletonList :rows="5" :cover="false" />
 */
defineOptions({ name: 'SkeletonList' })

withDefaults(
  defineProps<{
    /** 占位行数 */
    rows?: number
    /** 是否带左侧封面块（列表卡默认带，纯文本行可关） */
    cover?: boolean
  }>(),
  { rows: 3, cover: true },
)
</script>

<template>
  <view class="skeleton" aria-label="加载中" aria-busy="true">
    <view
      v-for="i in rows"
      :key="i"
      class="skeleton__item"
      :style="{ '--sk-delay': `${(i - 1) * 120}ms` }"
    >
      <view v-if="cover" class="skeleton__cover skeleton__shimmer" />
      <view class="skeleton__body">
        <view class="skeleton__line skeleton__line--title skeleton__shimmer" />
        <view class="skeleton__line skeleton__line--sub skeleton__shimmer" />
        <view class="skeleton__line skeleton__line--meta skeleton__shimmer" />
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.skeleton {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--page-gutter) var(--space-xl);
}

.skeleton__item {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
}

.skeleton__cover {
  flex: none;
  width: 56px;
  height: 56px;
  border-radius: var(--radius-sm);
}

.skeleton__body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
}

.skeleton__line {
  height: var(--text-md);
  border-radius: var(--radius-2xs);
}

.skeleton__line--title {
  width: 58%;
}

.skeleton__line--sub {
  width: 38%;
}

.skeleton__line--meta {
  width: 78%;
  height: var(--text-sm);
}

/* 呼吸动效：纯色口径下不用渐变，仅透明度变化（05 第 165 批） */
.skeleton__shimmer {
  background: var(--color-rule);
  animation: skeleton-breath 1.4s var(--ease-in-out) infinite;
  animation-delay: var(--sk-delay, 0ms);
}

@keyframes skeleton-breath {
  0%,
  100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

/* 减少动态：尊重系统「减弱动画」偏好（a11y） */
@media (prefers-reduced-motion: reduce) {
  .skeleton__shimmer {
    animation: none;
  }
}
</style>
