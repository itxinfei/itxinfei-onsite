<script setup lang="ts">
/**
 * 局部数据加载失败反馈。
 *
 * props
 * - message：失败说明
 * - retryLabel：重试按钮文案
 * - loading：重试请求中，禁止重复触发
 * - inline：紧凑横向布局，用于概览等局部区域
 * emits
 * - retry：用户触发重新加载
 */
defineOptions({ name: 'LoadError' })

const props = withDefaults(defineProps<{
  message: string
  retryLabel?: string
  loading?: boolean
  inline?: boolean
}>(), {
  retryLabel: '重新加载',
  loading: false,
  inline: false,
})

const emit = defineEmits<{
  retry: []
}>()
</script>

<template>
  <div class="load-error" :class="{ 'load-error--inline': props.inline }" role="alert">
    <p>{{ props.message }}</p>
    <button
      class="btn btn--sm"
      type="button"
      :disabled="props.loading"
      :aria-busy="props.loading"
      @click="emit('retry')"
    >
      {{ props.loading ? '正在加载…' : props.retryLabel }}
    </button>
  </div>
</template>

<style scoped>
.load-error--inline {
  flex-direction: row;
  justify-content: space-between;
  padding: var(--space-sm) var(--space-md);
  text-align: left;
}

.load-error--inline p {
  flex: 1;
  min-width: 0;
  margin: 0;
}
</style>
