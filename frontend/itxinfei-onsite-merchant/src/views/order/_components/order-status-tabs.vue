<script setup lang="ts">
/**
 * 订单列表 · 状态 Tab 条（39 §3.3：全部 + 11 态）。
 *
 * props
 * - tabs：状态 Tab（来自 order-utils 的 ORDER_STATUS_TABS）
 * - modelValue：当前选中的状态（undefined = 全部）
 * emits
 * - update:modelValue / change：切换后父级重新拉列表
 */
import type { OrderStatusTab } from './order-utils'

defineOptions({ name: 'OrderStatusTabs' })

const props = defineProps<{
  tabs: OrderStatusTab[]
  modelValue: number | undefined
}>()

const emit = defineEmits<{
  'update:modelValue': [value: number | undefined]
  change: [value: number | undefined]
}>()

function handleChange(value: unknown) {
  const next = value === undefined || value === '' ? undefined : Number(value)
  emit('update:modelValue', next)
  emit('change', next)
}
</script>

<template>
  <el-card shadow="never" class="tab-bar">
    <el-radio-group :model-value="props.modelValue" @update:model-value="handleChange">
      <el-radio-button v-for="tab in props.tabs" :key="String(tab.value)" :value="tab.value">
        {{ tab.label }}
      </el-radio-button>
    </el-radio-group>
  </el-card>
</template>

<style scoped>
.tab-bar {
  margin-bottom: var(--space-sm);
}

.tab-bar .el-radio-group {
  flex-wrap: wrap;
}
</style>
