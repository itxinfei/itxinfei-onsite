<script lang="ts" setup>
defineProps<{
  modelValue: string
  label: string
  placeholder: string
  type?: 'text' | 'tel' | 'digit' | 'number' | 'idcard'
  inputmode?: 'numeric' | 'tel' | 'text'
  maxlength: number
  disabled?: boolean
}>()

const emit = defineEmits<{ 'update:modelValue': [value: string] }>()
</script>

<template>
  <view class="field">
    <input
      :value="modelValue"
      class="field__input"
      :type="type || 'text'"
      :inputmode="inputmode || 'text'"
      :maxlength="maxlength"
      :placeholder="placeholder"
      :aria-label="label"
      :disabled="disabled"
      @input="emit('update:modelValue', $event.detail.value)"
    >
    <slot name="trailing" />
  </view>
</template>

<style lang="scss" scoped>
.field {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  min-height: var(--control-h-lg);
  padding: 0 var(--space-md);
  background: var(--color-page-bg);
  border-radius: var(--radius-pill);

  & + .field {
    margin-top: var(--space-md);
  }
}

.field__input {
  flex: 1;
  min-width: 0;
  border: 0;
  background: transparent;
  font: inherit;
  font-size: var(--text-lg);
  color: var(--color-ink);
}
</style>
