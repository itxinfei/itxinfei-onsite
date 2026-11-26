<script lang="ts" setup>
/**
 * 退款页 · 退款原因单选（原型 c-refund.html `.reason-grid`，`.chip` 单选态走 aria-pressed）。
 *
 * props: modelValue（选中下标，-1 为未选）
 * emits: update:modelValue —— 选中第几项；pick(label) —— 附带文案，页面据此提示
 * 依赖：共享 `.section--panel` / `.sec-label` / `.req` / `.chip`（chip 交互口径在 controls.scss）。
 */
defineOptions({ name: 'RefundReasons' })

/** 9 条原因对应 14 sys_dict.refund_reason id90-98（口径见 07/14） */
const REASONS = [
  { label: '服务时长不足', tip: '退款原因单选：服务时长不足（14 sys_dict.refund_reason id90）' },
  { label: '技师未按约定时间到达', tip: '退款原因单选：技师未按约定时间到达（id91）' },
  { label: '技师服务态度差', tip: '退款原因单选：技师服务态度差（id92）' },
  { label: '服务效果不满意', tip: '退款原因单选：服务效果不满意（id93）' },
  { label: '技师推销/过度营销', tip: '退款原因单选：技师推销/过度营销（id94）' },
  { label: '技师多收费', tip: '退款原因单选：技师多收费（id95）' },
  { label: '技师人身/财产安全隐患', tip: '退款原因单选：技师人身/财产安全隐患（id96）' },
  { label: '更换技师', tip: '退款原因单选：更换技师（id97）' },
  { label: '其他（文字说明）', tip: '退款原因单选：其他（文字说明，id98）' },
]

const props = withDefaults(defineProps<{ modelValue?: number }>(), { modelValue: -1 })
const emit = defineEmits<{
  'update:modelValue': [index: number]
  pick: [tip: string]
}>()

function pickOne(index: number) {
  if (index === props.modelValue)
    return
  emit('update:modelValue', index)
  emit('pick', REASONS[index].tip)
}
</script>

<template>
  <section class="section section--panel" aria-label="退款原因">
    <view class="sec-label">
      退款原因<text class="req">*</text>
    </view>
    <view class="reason-grid">
      <view
        v-for="(item, index) in REASONS"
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
