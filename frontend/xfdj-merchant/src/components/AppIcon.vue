<script setup lang="ts">
/**
 * PC 图标（39 §1）：统一走 PcSprite 的 symbol，禁止 emoji / 自造图形。
 * 用法：<AppIcon name="i-12" :size="18" />
 */
withDefaults(
  defineProps<{
    name: string
    size?: number
  }>(),
  { size: 18 },
)
</script>

<template>
  <svg class="icon" :width="size" :height="size" aria-hidden="true">
    <use :href="`#${name}`" />
  </svg>
</template>
