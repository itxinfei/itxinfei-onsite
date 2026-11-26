<script lang="ts" setup>
/**
 * 评价页 · 总体评分卡（原型 c-review.html `.overall`）。
 *
 * props: modelValue（1..5），文案表按原型 TEXT 表
 * emits: update:modelValue
 * 依赖：共享 `.section--panel` / `.sec-label`，星条走 ReviewStars。
 */
defineOptions({ name: 'ReviewOverall' })

import ReviewStars from './review-stars.vue'

const props = defineProps<{ modelValue: number }>()
const emit = defineEmits<{ 'update:modelValue': [value: number] }>()

/** 总体评分文案（原型 TEXT 表） */
const TEXT: Record<number, string> = {
  1: '很不满意',
  2: '不满意',
  3: '一般',
  4: '满意',
  5: '非常满意，推荐体验',
}

function onStar(v: number) {
  emit('update:modelValue', v)
}
</script>

<template>
  <view class="section--panel" aria-label="总体评分">
    <view class="sec-label">
      <image class="icon" src="/static/proto/icons/i-star-accent.svg" mode="aspectFit" /><text>总体评分</text>
    </view>
    <view class="overall">
      <text class="overall__score">{{ props.modelValue.toFixed(1) }}<text class="overall__unit"> / 5.0</text></text>
      <view class="overall__stars">
        <ReviewStars :model-value="modelValue" label="总体评分" @update:model-value="onStar" />
      </view>
      <text class="overall__text">{{ TEXT[modelValue] || '' }}</text>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 总体评分（原型 .overall 系列） */
.overall {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-xs);
  margin-top: var(--space-md);
  text-align: center;
}

.overall__score {
  font-family: var(--font-num);
  font-size: var(--text-display-xl);
  font-weight: 800;
  line-height: 1;
  color: var(--color-alert);
}

.overall__unit {
  font-size: var(--text-base);
  font-weight: 600;
  color: var(--color-muted);
}

.overall__text {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

/* 星条是子组件：uni 会在它外面套一层 uni-view，行盒 descender 会把高度从 20 撑到 27。
 * 这里用自有容器 line-height: 0 把行盒压平（line-height 可继承到那层包裹）。
 * 父级必须是 flex 列，否则 .overall__stars 自身也会被行高撑开。 */
.overall__stars {
  display: flex;
  line-height: 0;
}
</style>
