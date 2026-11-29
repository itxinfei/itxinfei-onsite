<script setup lang="ts">
/**
 * 运营后台局部加载失败反馈：错误说明 + 键盘可操作重试。
 * props: title / description；emits: retry；
 * 依赖 Element Plus el-alert / el-button 与 --space-sm 令牌。
 */
defineOptions({ name: 'LoadError' })

defineProps<{
  title: string
  description: string
}>()

const emit = defineEmits<{
  (e: 'retry'): void
}>()
</script>

<template>
  <div class="load-error" role="alert" aria-atomic="true">
    <el-alert
      :title="title"
      :description="description"
      type="error"
      show-icon
      :closable="false"
    >
      <el-button size="small" type="primary" @click="emit('retry')">
        重试
      </el-button>
    </el-alert>
  </div>
</template>

<style scoped>
.load-error {
  margin-bottom: var(--space-sm);
}
</style>
