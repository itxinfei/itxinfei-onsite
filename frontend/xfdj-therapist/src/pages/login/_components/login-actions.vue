<script lang="ts" setup>
defineProps<{
  canLogin: boolean
  logging: boolean
}>()

const emit = defineEmits<{
  login: []
  wxLogin: []
}>()
</script>

<template>
  <view
    class="login-btn login-btn--primary"
    role="button"
    tabindex="0"
    :aria-disabled="!canLogin"
    :class="{ 'login-btn--disabled': !canLogin }"
    hover-class="press-hover"
    :hover-stay-time="80"
    @tap="emit('login')"
    @keydown.enter.prevent="emit('login')"
    @keyup.space.prevent="emit('login')"
  >
    {{ logging ? '登录中...' : '登录' }}
  </view>

  <!-- #ifndef H5 -->
  <view
    class="login-btn login-btn--wechat"
    :class="{ 'login-btn--disabled': logging }"
    role="button"
    tabindex="0"
    :aria-disabled="logging"
    hover-class="press-hover"
    :hover-stay-time="80"
    @tap="emit('wxLogin')"
    @keydown.enter.prevent="emit('wxLogin')"
    @keyup.space.prevent="emit('wxLogin')"
  >
    微信一键登录
  </view>
  <!-- #endif -->
</template>

<style lang="scss" scoped>
.login-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: var(--control-h-lg);
  margin-top: var(--space-xl);
  border-radius: var(--radius-pill);
  font: inherit;
  font-size: var(--text-lg);
  font-weight: 700;
  transition: transform var(--dur-micro) var(--ease-out);
}

.login-btn--primary {
  background: var(--color-accent);
  color: var(--color-ink-inverse);
}

.login-btn--disabled {
  background: var(--color-login-btn);
  color: var(--color-muted);
  opacity: 1;
}

.login-btn--wechat {
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--color-rule-strong);
  color: var(--color-ink);
}

[role='button']:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}
</style>
