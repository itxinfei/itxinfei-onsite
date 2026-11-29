<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onLoad, onUnload } from '@dcloudio/uni-app'
import { useTokenStore } from '@/stores/token'
import { sendSms } from '@/api/therapist/auth'
import JoinGuide from './_components/join-guide.vue'
import LoginField from './_components/login-field.vue'
import LoginActions from './_components/login-actions.vue'
import LoginAgreement from './_components/login-agreement.vue'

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
let disposed = false
const sending = ref(false)
const logging = ref(false)

const isMobileValid = computed(() => /^1[3-9]\d{9}$/.test(mobile.value))
const isCodeValid = computed(() => /^\d{6}$/.test(code.value))
const canLogin = computed(() => isMobileValid.value && isCodeValid.value && agreed.value && !logging.value)

onLoad((options) => {
  if (!options?.redirect)
    return
  try {
    const target = decodeURIComponent(options.redirect)
    redirect.value = target.startsWith('/pages/') ? target : ''
  }
  catch {
    redirect.value = ''
  }
})

onUnload(() => {
  disposed = true
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})

function startCountdown() {
  if (disposed)
    return
  if (timer)
    clearInterval(timer)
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
  if (countdown.value > 0 || sending.value || logging.value) {
    return
  }
  sending.value = true
  sendSms(mobile.value)
    .then(() => {
      if (disposed)
        return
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
  if (disposed)
    return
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
  if (logging.value)
    return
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

/** 技师入驻：M1 未开放（原型 t-login.html join 区仅作流程说明） */
function handleJoin() {
  uni.showToast({ title: '入驻申请暂未开放', icon: 'none' })
}
</script>

<template>
  <view class="login">
    <view class="login__hero">
      <view
        class="login__close"
        role="button"
        tabindex="0"
        aria-label="关闭"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="handleClose"
        @keydown.enter.prevent="handleClose"
        @keyup.space.prevent="handleClose"
      >
        ×
      </view>
      <view class="login__wrap">
        <view class="login__text">
          <view class="login__title">
            师傅好
          </view>
          <view class="login__sub">
            心飞到家技师端
          </view>
        </view>
        <image class="login__art" src="/static/images/login-hero.svg" mode="aspectFit" />
      </view>
    </view>

    <view class="login__form">
      <LoginField
        v-model="mobile"
        label="手机号"
        placeholder="请输入手机号"
        type="tel"
        inputmode="numeric"
        :maxlength="11"
        :disabled="logging"
      >
        <template #trailing>
          <view
            v-if="mobile"
            class="field__clear"
            role="button"
            tabindex="0"
            aria-label="清空"
            hover-class="press-hover"
            :hover-stay-time="80"
            @tap="handleClearMobile"
            @keydown.enter.prevent="handleClearMobile"
            @keyup.space.prevent="handleClearMobile"
          >
            ×
          </view>
        </template>
      </LoginField>

      <LoginField
        v-model="code"
        label="验证码"
        placeholder="请输入验证码"
        inputmode="numeric"
        :maxlength="6"
        :disabled="logging"
      >
        <template #trailing>
          <view
            class="field__resend"
            role="button"
            tabindex="0"
            :aria-disabled="countdown > 0 || sending || logging"
            hover-class="press-hover"
            :hover-stay-time="80"
            @tap="handleResend"
            @keydown.enter.prevent="handleResend"
            @keyup.space.prevent="handleResend"
          >
            {{ countdown > 0 ? `重新发送(${countdown}s)` : sending ? '发送中...' : '重新发送' }}
          </view>
        </template>
      </LoginField>

      <LoginActions :can-login="canLogin" :logging="logging" @login="handleLogin" @wx-login="handleWxLogin" />

      <!-- 新技师入驻入口（原型 t-login.html onboard-entry） -->
      <view class="onboard-entry">
        新技师？
        <view
          class="onboard-entry__link"
          role="button"
          tabindex="0"
          hover-class="press-hover"
          :hover-stay-time="80"
          @tap="handleJoin"
          @keydown.enter.prevent="handleJoin"
          @keyup.space.prevent="handleJoin"
        >
          入驻成为心飞技师
        </view>
      </view>

      <LoginAgreement v-model:checked="agreed" />
    </view>

    <JoinGuide @join="handleJoin" />
  </view>
</template>

<style lang="scss" scoped>
[role='button']:focus-visible,
[role='checkbox']:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}

.login {
  min-height: 100vh;
  background: var(--color-login-bg);
  padding: 0 var(--page-gutter);
  box-sizing: border-box;
}

.login__hero {
  position: relative;
  /* 口径 = app.css .login-hero：上 space-xl / 下 space-2xl（水平由 .login 承担） */
  padding: var(--space-xl) 0 var(--space-2xl);
}

.login__wrap {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.login__text {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.login__art {
  flex: none;
  width: 150px;
  height: 150px;
}

.login__sub {
  margin-top: var(--space-sm);
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--color-accent-ink);
}

.login__close {
  position: absolute;
  top: var(--space-lg);
  right: 0;
  width: 32px;
  height: 32px;
  display: grid;
  place-items: center;
  font-size: var(--text-xl);
  color: var(--color-muted);
}

.login__title {
  font-size: var(--text-display-xl);
  font-weight: 900;
  letter-spacing: -0.02em;
  color: var(--color-ink);
}

.login__form {
  padding: var(--space-xl) var(--space-md);
  background: var(--color-paper);
  border-radius: var(--radius-lg);
}

.field__clear {
  min-width: var(--control-h);
  min-height: var(--control-h);
  padding: 0 var(--space-tight);
  color: var(--color-muted);
  font-size: var(--text-lg);
}

.field__resend {
  flex: none;
  min-height: var(--control-h);
  padding: 0 var(--space-tight);
  font-size: var(--text-sm);
  color: var(--color-accent-deep);
  white-space: nowrap;
}

/* 新技师入驻入口（原型 t-login.html onboard-entry） */
.onboard-entry {
  margin-top: var(--space-md);
  font-size: var(--text-sm);
  color: var(--color-muted);
  text-align: center;
}
.onboard-entry__link {
  color: var(--color-accent-deep);
  font-weight: 600;
}
</style>
