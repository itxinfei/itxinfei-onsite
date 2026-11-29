<script setup lang="ts">
/**
 * 表格双行主副信息单元格。
 * props：primary 主信息；secondary 可选副信息。
 * emits：无。
 * 依赖：admin 字号、颜色、字体与间距令牌。
 */
defineProps<{
  primary: string | number
  secondary?: string | number
}>()
</script>

<template>
  <div class="table-stack">
    <span class="table-stack__primary">{{ primary }}</span>
    <span v-if="secondary" class="table-stack__secondary">{{ secondary }}</span>
  </div>
</template>

<style scoped>
.table-stack {
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
  min-width: 0;
  max-width: 100%;
}

.table-stack__primary,
.table-stack__secondary {
  display: block;
  min-width: 0;
  max-width: 100%;
  overflow-wrap: anywhere;
  line-height: var(--leading-snug);
}

.table-stack__primary {
  color: var(--el-text-color-primary);
  font-family: var(--font-num);
  font-variant-numeric: tabular-nums;
}

.table-stack__secondary {
  color: var(--el-text-color-secondary);
  font-size: var(--text-xs);
}
</style>
