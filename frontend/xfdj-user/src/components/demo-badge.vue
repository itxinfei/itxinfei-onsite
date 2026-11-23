<script lang="ts" setup>
/**
 * 演示数据角标 —— 页面展示原型示例数据（非真实接口）时标注，避免误导。
 * 口径：56-C端App与原型差异修复计划 §5-Q3 甲「示例数据 + 角标『演示』」。
 */
defineOptions({ name: 'DemoBadge' })
withDefaults(defineProps<{ text?: string }>(), { text: '演示数据' })
</script>

<template>
  <text class="demo-badge">{{ text }}</text>
</template>

<style scoped lang="scss">
.demo-badge {
  font-size: var(--text-2xs);
  line-height: 1;
  color: var(--color-ink-2);
  background: var(--color-paper-2);
  border-radius: var(--radius-2xs);
  padding: var(--space-3xs) var(--space-2xs);
}
</style>
