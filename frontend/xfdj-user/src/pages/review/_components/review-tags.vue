<script lang="ts" setup>
/**
 * 评价页 · 标签多选卡（原型 c-review.html `.tag-grid`，选中态用 `.chip.is-on`）。
 *
 * props: modelValue（已选标签数组）
 * emits: update:modelValue
 * 依赖：共享 `.section--panel` / `.sec-label` / `.sec-hint` / `.chip`（后者交互口径
 *      含 hover/focus/active，唯一来源 style/controls.scss）。
 */
defineOptions({ name: 'ReviewTags' })

const props = defineProps<{ modelValue: string[] }>()
const emit = defineEmits<{ 'update:modelValue': [tags: string[]] }>()

const OPTIONS = [
  '手法专业',
  '准时',
  '力度好',
  '环境整洁',
  '服务贴心',
  '性价比高',
  '沟通顺畅',
  '会回购',
]

function toggle(tag: string) {
  const next = props.modelValue.includes(tag)
    ? props.modelValue.filter(t => t !== tag)
    : [...props.modelValue, tag]
  emit('update:modelValue', next)
}
</script>

<template>
  <view class="section--panel" aria-label="评价标签">
    <view class="sec-label">
      <text>评价标签</text><text class="sec-hint">可多选</text>
    </view>
    <view class="tag-grid">
      <view
        v-for="tag in OPTIONS"
        :key="tag"
        class="chip"
        :class="{ 'is-on': modelValue.includes(tag) }"
        :aria-pressed="modelValue.includes(tag)"
        @tap="toggle(tag)"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        {{ tag }}
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 标签多选（原型 .tag-grid） */
.tag-grid {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-md);
}
</style>
