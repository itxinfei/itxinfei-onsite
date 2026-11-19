<script lang="ts" setup>
import { ref } from 'vue'

defineOptions({ name: 'WechatLoginPage' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '微信登录',
  },
})

/* ============================================================
 * 心飞到家 · 微信一键登录页
 * 1:1 复刻 docs/prototypes/c-wechat-login.html（结构 / 文案 / 素材）
 * 交互：协议勾选切换；未勾选时微信一键登录不可用（原型 disabled）
 * ============================================================ */

const toast = ref({ visible: false, text: '' })
let toastTimer: ReturnType<typeof setTimeout> | undefined

function say(text: string) {
  toast.value = { visible: true, text }
  if (toastTimer)
    clearTimeout(toastTimer)
  toastTimer = setTimeout(() => {
    toast.value.visible = false
  }, 1900)
}

const agreed = ref(false)

function toggleAgree() {
  agreed.value = !agreed.value
}

function handleWechat() {
  // 原型 disabled 时不响应点击
  if (!agreed.value)
    return
  say('微信一键登录：调起 wx.login 换取 token，授权失败自动降级到手机号登录')
}

function handlePhoneLogin() {
  say('跳转手机号登录页（验证码登录）')
}
</script>

<template>
  <view class="app app--wechat">
    <text class="visually-hidden">微信登录</text>

    <view class="welcome">
      <view class="welcome__logo" aria-hidden="true">
        <svg class="icon" viewBox="0 0 24 24" fill="none">
          <path d="M12 3.5 19 7.5v9l-7 4-7-4v-9l7-4Z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" />
          <path d="M9 12.5 11 15l4-5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
      </view>
      <text class="welcome__name">心飞到家</text>
      <text class="welcome__sub">上门推拿 · 康养调理</text>
    </view>

    <view class="wechat-actions">
      <view class="btn btn--wechat btn--block" @tap="handleWechat">
        <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M8.5 4C5.4 4 3 6.2 3 9.2c0 1.7.9 3.2 2.4 4.2L5 16l2.6-1.3c.8.2 1.6.3 2.5.3" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" />
          <path d="M21 14.8c0-2.4-2.2-4.3-5-4.3s-5 1.9-5 4.3 2.2 4.3 5 4.3c.7 0 1.4-.1 2-.3l2 1-.5-1.8c1.2-.8 2-2 2-3.2Z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" />
          <circle cx="7.2" cy="9" r="0.9" fill="currentColor" />
          <circle cx="11.5" cy="9" r="0.9" fill="currentColor" />
          <circle cx="13.8" cy="14.8" r="0.9" fill="currentColor" />
          <circle cx="17.5" cy="14.8" r="0.9" fill="currentColor" />
        </svg>
        <text>微信一键登录</text>
      </view>
      <view class="btn btn--ghost btn--block" @tap="handlePhoneLogin">
        <text>手机号登录</text>
      </view>
    </view>

    <view
      class="consent check-line"
      :class="{ 'is-on': agreed }"
      role="checkbox"
      :aria-checked="agreed"
      @tap="toggleAgree"
    >
      <view class="check-line__box" aria-hidden="true">
        <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
      </view>
      <text class="consent__text">已阅读并同意 <text class="consent__link">《用户协议》</text> 与 <text class="consent__link">《隐私政策》</text>，未勾选时登录按钮不可用</text>
    </view>

    <text class="fallback-tip">微信授权失败时自动降级到手机号登录</text>

    <view class="toast" :class="{ 'is-on': toast.visible }">
      {{ toast.text }}
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · 微信一键登录页 · 口径来源 docs/prototypes/c-wechat-login.html <style> 17-41 行

 * 共享类（.app--wechat / .btn / .check-line / .check-line__box）见全局样式。 */

.welcome {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-3xl) var(--space-md) var(--space-2xl);
}

.welcome__logo {
  display: grid;
  place-items: center;
  width: 88px;
  height: 88px;
  border-radius: var(--radius-lg);
  background: var(--color-accent-gradient);
  box-shadow: 0 12px 32px -10px oklch(55% 0.16 155 / 0.45);
}

.welcome__logo .icon {
  width: 48px;
  height: 48px;
  color: var(--color-ink-inverse);
}

.welcome__name {
  display: block;
  font-family: var(--font-display);
  font-size: var(--text-2xl);
  font-weight: 800;
  letter-spacing: 0.04em;
  color: var(--color-accent-ink);
}

.welcome__sub {
  display: block;
  font-size: var(--text-md);
  color: var(--color-accent-ink);
  opacity: 0.7;
  letter-spacing: 0.06em;
}

.wechat-actions {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: 0 var(--space-md) var(--space-sm);
}

.btn--block {
  width: 100%;
  min-height: 48px;
  padding: 0 var(--space-lg);
  font-weight: 600;
}

.btn--wechat {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: var(--color-on-accent);
  box-shadow: 0 6px 18px -6px oklch(55% 0.16 155 / 0.5);
}

.btn--wechat .icon,
.btn--wechat svg {
  width: 20px;
  height: 20px;
  color: var(--color-on-accent);
}

.btn--ghost {
  background: var(--color-paper);
  border-color: var(--color-rule-strong);
  color: var(--color-ink);
}

.consent {
  align-items: flex-start;
  padding: var(--space-sm) var(--space-md) var(--space-md);
}

.consent__text {
  flex: 1;
  min-width: 0;
  font-size: var(--text-xs);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

.consent__link {
  color: var(--color-accent-deep);
  text-decoration: none;
}

.fallback-tip {
  display: block;
  text-align: center;
  font-size: var(--text-xs);
  color: var(--color-muted);
  padding-bottom: var(--space-lg);
}
</style>
