<script lang="ts" setup>
/**
 * 运营后台标准页头（40 §2 页头区）：标题 + 说明 + 右侧操作区。
 * 说明走默认插槽（支持 {{ }} 动态文案），操作走 #actions 插槽；
 * 无操作时 actions 不渲染，保持与手写结构一致。
 * 样式复用全局 .page-head（styles/index.css），组件不重复定义。
 */
defineOptions({ name: 'PageHead' })

defineProps<{
  title: string
}>()
</script>

<template>
  <div class="page-head">
    <div>
      <h1>{{ title }}</h1>
      <p v-if="$slots.default">
        <slot />
      </p>
    </div>
    <div v-if="$slots.actions" class="actions">
      <slot name="actions" />
    </div>
  </div>
</template>
