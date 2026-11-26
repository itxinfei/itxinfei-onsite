<script lang="ts" setup>
/**
 * 下单页「备注」卡：100 字上限的 textarea + 右下计数。
 * props：modelValue 备注文本；max 字数上限。
 * emits：update:modelValue(v)。
 * 依赖令牌：--radius-sm/--text-sm/--leading-body/--color-rule-strong。
 */
import { computed } from 'vue'

defineOptions({ name: 'RemarkCard' })

const props = withDefaults(defineProps<{
  modelValue: string
  max?: number
}>(), { max: 100 })

const emit = defineEmits<{
  (e: 'update:modelValue', v: string): void
}>()

const count = computed(() => props.modelValue.length)
const placeholder = computed(() => `输入特殊要求，如重点按摩部位、力度偏好等（最多 ${props.max} 字）`)

function onInput(e: { detail: { value: string } }) {
  emit('update:modelValue', e.detail.value)
}
</script>

<template>
  <section class="section section--panel">
    <text class="section__title">备注</text>
    <textarea
      :value="modelValue"
      class="remark-input"
      :placeholder="placeholder"
      :maxlength="max"
      aria-label="订单备注"
      @input="onInput"
    />
    <text class="remark-foot">{{ count }}/{{ max }}</text>
  </section>
</template>

<style lang="scss" scoped>
/* 原型 textarea 为 inline-block + baseline，行盒在下方留 6.1px 空隙
 * （实测 remark-foot 距 textarea 底 10.1 = 6.1 + foot margin-top 4，inline-block 不参与折叠）；
 * vue 用 block 时与 foot 的 margin-top 折叠，故取 10.1 使间距 1:1。 */
.remark-input {
  display: block;
  margin-bottom: 10.1px;
  width: 100%;
  height: 72px;
  min-height: 72px;
  padding: var(--space-sm);
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-sm);
}

.remark-foot {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
  text-align: right;
}
</style>
