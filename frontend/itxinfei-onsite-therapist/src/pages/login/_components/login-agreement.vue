<script lang="ts" setup>
defineProps<{ checked: boolean }>()

const emit = defineEmits<{ 'update:checked': [value: boolean] }>()
</script>

<template>
  <view
    class="agreement"
    :class="{ 'is-on': checked }"
    role="checkbox"
    tabindex="0"
    :aria-checked="checked"
    hover-class="press-hover"
    :hover-stay-time="80"
    @tap="emit('update:checked', !checked)"
    @keydown.enter.prevent="emit('update:checked', !checked)"
    @keyup.space.prevent="emit('update:checked', !checked)"
  >
    <view class="agreement__box">
      <wd-icon v-if="checked" name="check" size="12" />
    </view>
    <text class="agreement__text">已阅读并同意《用户协议》与《隐私政策》</text>
  </view>
</template>

<style lang="scss" scoped>
.agreement {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  width: 100%;
  min-height: var(--control-h);
  margin-top: var(--space-md);
  font-size: var(--text-sm);
  color: var(--color-muted);
  text-align: left;
}

.agreement__box {
  width: var(--icon-md);
  height: var(--icon-md);
  display: grid;
  place-items: center;
  border-radius: 50%;
  border: var(--rule-hair) solid var(--color-rule-strong);
  color: var(--color-ink-inverse);
  font-size: var(--text-xs);
}

.agreement.is-on .agreement__box {
  background: var(--color-accent);
  border-color: var(--color-accent);
}

[role='checkbox']:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}
</style>
