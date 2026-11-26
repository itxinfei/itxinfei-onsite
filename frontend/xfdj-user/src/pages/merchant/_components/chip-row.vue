<!--
  ChipRow —— 商户内容页分类筛选条（feed / projects / reviews 三页复用，13 §19.1）
  用途：横向可滚动 chip 行，点击切换选中项；样式全部来自共享层（app-shell.scss .chips / controls.scss .chip）。
  props：chips 选项列表 { label, key }；modelValue 当前选中 key；ariaLabel 容器无障碍标签。
  emits：update:modelValue(key)
-->
<script lang="ts" setup>
defineOptions({ name: 'ChipRow' })

defineProps<{
  chips: { label: string, key: string }[]
  modelValue: string
  ariaLabel?: string
}>()

const emit = defineEmits<{ (e: 'update:modelValue', key: string): void }>()

function pick(key: string) {
  emit('update:modelValue', key)
}
</script>

<template>
  <view class="chips chips--scroll" :aria-label="ariaLabel || '分类筛选'">
    <view
      v-for="c in chips"
      :key="c.key"
      class="chip"
      :class="{ 'is-on': modelValue === c.key }"
      :aria-pressed="modelValue === c.key ? 'true' : 'false'"
      @tap="pick(c.key)"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      {{ c.label }}
    </view>
  </view>
</template>
