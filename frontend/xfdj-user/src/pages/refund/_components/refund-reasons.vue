<script lang="ts" setup>
/**
 * 退款页 · 退款原因单选（原型 c-refund.html `.reason-grid`，`.chip` 单选态走 aria-pressed）。
 *
 * props: modelValue（选中下标，-1 为未选）
 * emits: update:modelValue —— 选中第几项；pick(label) —— 附带文案，页面据此提示
 * 文案单一来源：./reasons.ts（REFUND_REASONS，9 条对应 14 sys_dict.refund_reason id90-98）
 * 依赖：共享 `.section--panel` / `.sec-label` / `.req` / `.chip`（chip 交互口径在 controls.scss）。
 */
import { REFUND_REASONS } from './reasons'

defineOptions({ name: 'RefundReasons' })

const props = withDefaults(defineProps<{ modelValue?: number }>(), { modelValue: -1 })
const emit = defineEmits<{
  'update:modelValue': [index: number]
  pick: [tip: string]
}>()

function pickOne(index: number) {
  if (index === props.modelValue)
    return
  emit('update:modelValue', index)
  emit('pick', REFUND_REASONS[index].tip)
}
</script>

<template>
  <section class="section section--panel" aria-label="退款原因">
    <view class="sec-label">
      退款原因<text class="req">*</text>
    </view>
    <view class="reason-grid">
      <view
        v-for="(item, index) in REFUND_REASONS"
        :key="item.label"
        class="chip"
        :aria-pressed="modelValue === index"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="pickOne(index)"
      >
        {{ item.label }}
      </view>
    </view>
  </section>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-refund.html（组件私有） */
.reason-grid {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}
</style>
