<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useTokenStore } from '@/stores/token'
import { sendSms } from '@/api/therapist/auth'

defineOptions({ name: 'TherapistLogin' })

definePage({
  style: {
    navigationBarTitleText: '技师登录',
    navigationStyle: 'custom',
  },
})

/* 心飞到家 · 技师端登录页
 * 对接 08 §3.1：sms-send + therapist/auth/login（手机号验证码）、mini-login（微信一键）
 * M1 Mock：后端模拟登录与验证码
 */

const tokenStore = useTokenStore()

const mobile = ref('')
const code = ref('')
const agreed = ref(false)
const redirect = ref('')

const countdown = ref(0)
let timer: ReturnType<typeof setInterval> | null = null
const sending = ref(false)
const logging = ref(false)

const isMobileValid = computed(() => /^1[3-9]\d{9}$/.test(mobile.value))
const isCodeValid = computed(() => /^\d{6}$/.test(code.value))
const canLogin = computed(() => isMobileValid.value && isCodeValid.value && agreed.value && !logging.value)

onLoad((options) => {
  if (options?.redirect) {
    redirect.value = decodeURIComponent(options.redirect)
  }
})

function startCountdown() {
  countdown.value = 60
  timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0 && timer) {
      clearInterval(timer)
      timer = null
    }
  }, 1000)
}

function handleClose() {
  uni.navigateBack({ delta: 1 })
}

function handleClearMobile() {
  mobile.value = ''
}

function handleResend() {
  if (!isMobileValid.value) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }
  if (countdown.value > 0 || sending.value) {
    return
  }
  sending.value = true
  sendSms(mobile.value)
    .then(() => {
      uni.showToast({ title: '验证码已发送', icon: 'success' })
      startCountdown()
    })
    .catch((err: unknown) => {
      console.error('发送验证码失败:', err)
    })
    .finally(() => {
      sending.value = false
    })
}

function afterLogin() {
  if (redirect.value) {
    uni.reLaunch({ url: redirect.value })
  }
  else {
    uni.switchTab({ url: '/pages/index/index' })
  }
}

async function handleLogin() {
  if (!agreed.value) {
    uni.showToast({ title: '请先阅读并同意用户协议', icon: 'none' })
    return
  }
  if (!canLogin.value) {
    return
  }
  logging.value = true
  try {
    await tokenStore.login({ mobile: mobile.value, code: code.value })
    afterLogin()
  }
  catch (err: unknown) {
    console.error('登录失败:', err)
  }
  finally {
    logging.value = false
  }
}

async function handleWxLogin() {
  if (!agreed.value) {
    uni.showToast({ title: '请先阅读并同意用户协议', icon: 'none' })
    return
  }
  logging.value = true
  try {
    await tokenStore.wxLogin()
    afterLogin()
  }
  catch (err: unknown) {
    console.error('微信登录失败:', err)
  }
  finally {
    logging.value = false
  }
}
</script>

<template>
  <view class="login">
    <view class="login__hero">
      <view class="login__close" aria-label="关闭" @tap="handleClose">
        ×
      </view>
      <view class="login__title">
        技师登录
      </view>
      <view class="login__sub">
        登录后即可接单、排班、查看收入
      </view>
    </view>

    <view class="login__form">
      <view class="field">
        <input
          v-model="mobile"
          class="field__input"
          type="tel"
          inputmode="numeric"
          :maxlength="11"
          placeholder="请输入手机号"
          aria-label="手机号"
        >
        <view v-if="mobile" class="field__clear" aria-label="清空" @tap="handleClearMobile">
          ×
        </view>
      </view>

      <view class="field">
        <input
          v-model="code"
          class="field__input"
          type="text"
          inputmode="numeric"
          :maxlength="6"
          placeholder="请输入验证码"
          aria-label="验证码"
        >
        <view class="field__resend" @tap="handleResend">
          {{ countdown > 0 ? `重新发送(${countdown}s)` : sending ? '发送中...' : '重新发送' }}
        </view>
      </view>

      <view
        class="btn btn--primary"
        :class="{ 'is-disabled': !canLogin }"
        @tap="handleLogin"
      >
        {{ logging ? '登录中...' : '登录' }}
      </view>

      <view class="btn btn--wechat" @tap="handleWxLogin">
        微信一键登录
      </view>

      <view
        class="agreement"
        :class="{ 'is-on': agreed }"
        role="checkbox"
        :aria-checked="agreed"
        @tap="agreed = !agreed"
      >
        <view class="agreement__box">
          <wd-icon v-if="agreed" name="check" size="12" />
        </view>
        <text class="agreement__text">已阅读并同意《用户协议》与《隐私政策》</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.login {
  min-height: 100vh;
  background: var(--color-login-bg);
  padding: 0 var(--page-gutter, 12px);
  box-sizing: border-box;
}

.login__hero {
  position: relative;
  padding: var(--space-3xl, 48px) 0 var(--space-2xl, 32px);
  text-align: center;
}

.login__close {
  position: absolute;
  top: var(--space-lg, 24px);
  right: 0;
  width: 32px;
  height: 32px;
  display: grid;
  place-items: center;
  font-size: 20px;
  color: var(--color-muted);
}

.login__title {
  font-size: var(--text-2xl, 24px);
  font-weight: 800;
  color: var(--color-ink);
}

.login__sub {
  margin-top: var(--space-sm, 8px);
  font-size: var(--text-md, 14px);
  color: var(--color-muted);
}

.login__form {
  padding: var(--space-xl, 24px) var(--space-md, 16px);
  background: var(--color-paper, #fff);
  border-radius: var(--radius-lg, 16px);
}

.field {
  display: flex;
  align-items: center;
  gap: var(--space-sm, 8px);
  min-height: 52px;
  padding: 0 var(--space-md, 16px);
  background: var(--color-page-bg);
  border-radius: var(--radius-pill, 999px);

  & + .field {
    margin-top: var(--space-md, 16px);
  }
}

.field__input {
  flex: 1;
  min-width: 0;
  border: 0;
  background: transparent;
  font: inherit;
  font-size: var(--text-lg, 16px);
  color: var(--color-ink);
}

.field__clear {
  padding: 0 6px;
  color: var(--color-muted);
  font-size: 18px;
}

.field__resend {
  flex: none;
  font-size: var(--text-sm, 13px);
  color: var(--color-accent-deep);
  white-space: nowrap;
}

.btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 48px;
  margin-top: var(--space-xl, 24px);
  border-radius: var(--radius-pill, 999px);
  font: inherit;
  font-size: var(--text-lg, 16px);
  font-weight: 700;
}

.btn--primary {
  background: var(--color-accent);
  color: var(--color-ink-inverse, #fff);
}

.btn--primary.is-disabled {
  background: var(--color-login-btn);
  color: var(--color-muted);
}

.btn--wechat {
  background: var(--color-paper, #fff);
  border: 1px solid var(--color-rule-strong);
  color: var(--color-ink);
}

.agreement {
  display: flex;
  align-items: center;
  gap: var(--space-2xs, 4px);
  margin-top: var(--space-md, 16px);
  font-size: var(--text-sm, 13px);
  color: var(--color-muted);
}

.agreement__box {
  width: 18px;
  height: 18px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  border: 1px solid var(--color-rule-strong);
  color: var(--color-ink-inverse, #fff);
  font-size: 12px;
}

.agreement.is-on .agreement__box {
  background: var(--color-accent);
  border-color: var(--color-accent);
}
</style>
