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
        @tap="handleClose"
        @keydown.enter.prevent="handleClose"
        @keyup.space.prevent="handleClose"
        hover-class="press-hover"
        :hover-stay-time="80"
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
        <view
          v-if="mobile"
          class="field__clear"
          role="button"
          tabindex="0"
          aria-label="清空"
          @tap="handleClearMobile"
          @keydown.enter.prevent="handleClearMobile"
          @keyup.space.prevent="handleClearMobile"
          hover-class="press-hover"
          :hover-stay-time="80"
        >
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
        <view
          class="field__resend"
          role="button"
          tabindex="0"
          :aria-disabled="countdown > 0 || sending"
          @tap="handleResend"
          @keydown.enter.prevent="handleResend"
          @keyup.space.prevent="handleResend"
          hover-class="press-hover"
          :hover-stay-time="80"
        >
          {{ countdown > 0 ? `重新发送(${countdown}s)` : sending ? '发送中...' : '重新发送' }}
        </view>
      </view>

      <view
        class="login-btn login-btn--primary"
        role="button"
        tabindex="0"
        :aria-disabled="!canLogin"
        :class="{ 'login-btn--disabled': !canLogin }"
        @tap="handleLogin"
        @keydown.enter.prevent="handleLogin"
        @keyup.space.prevent="handleLogin"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        {{ logging ? '登录中...' : '登录' }}
      </view>

      <!-- #ifndef H5 -->
      <view
        class="login-btn login-btn--wechat"
        role="button"
        tabindex="0"
        @tap="handleWxLogin"
        @keydown.enter.prevent="handleWxLogin"
        @keyup.space.prevent="handleWxLogin"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        微信一键登录
      </view>
      <!-- #endif -->

      <!-- 新技师入驻入口（原型 t-login.html onboard-entry） -->
      <view class="onboard-entry">
        新技师？<view
          class="onboard-entry__link"
          role="button"
          tabindex="0"
          @tap="handleJoin"
          @keydown.enter.prevent="handleJoin"
          @keyup.space.prevent="handleJoin"
          hover-class="press-hover"
          :hover-stay-time="80"
        >入驻成为心飞技师</view>
      </view>

      <view
        class="agreement"
        :class="{ 'is-on': agreed }"
        role="checkbox"
        tabindex="0"
        :aria-checked="agreed"
        @tap="agreed = !agreed"
        @keydown.enter.prevent="agreed = !agreed"
        @keyup.space.prevent="agreed = !agreed"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        <view class="agreement__box">
          <wd-icon v-if="agreed" name="check" size="12" />
        </view>
        <text class="agreement__text">已阅读并同意《用户协议》与《隐私政策》</text>
      </view>
    </view>

    <!-- 技师入驻流程说明（口径 = 原型 t-login.html .join；M1 仅说明，不开放申请） -->
    <view class="join" aria-labelledby="join-title">
      <view class="join__head">
        <view class="join__icon" aria-hidden="true">
          <wd-icon name="info-circle-fill" size="20" />
        </view>
        <view class="join__text">
          <text id="join-title" class="join__title">技师入驻</text>
          <text class="join__sub">完成资质审核，开启接单赚钱</text>
        </view>
      </view>
      <view class="join__steps">
        <view class="join__step">
          <text class="join__num">1</text>
          <view class="join__step-text">
            <text class="join__step-title">提交资质材料</text>
            <text class="join__step-desc">身份证、健康证、技能证书等，线上拍照上传即可</text>
          </view>
        </view>
        <view class="join__step">
          <text class="join__num">2</text>
          <view class="join__step-text">
            <text class="join__step-title">等待平台审核</text>
            <text class="join__step-desc">平台 1-3 个工作日完成审核，结果通过短信与站内消息通知</text>
          </view>
        </view>
        <view class="join__step">
          <text class="join__num">3</text>
          <view class="join__step-text">
            <text class="join__step-title">审核通过，上线接单</text>
            <text class="join__step-desc">设置服务区域与排班后，即可在抢单池中接单履约</text>
          </view>
        </view>
      </view>
      <view
        class="join__cta"
        role="button"
        tabindex="0"
        @tap="handleJoin"
        @keydown.enter.prevent="handleJoin"
        @keyup.space.prevent="handleJoin"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        立即申请入驻
      </view>
      <text class="join__note">入驻审核全程免费，平台不收取任何入驻费用</text>
    </view>
  </view>
</template>

<style lang="scss" scoped>
[role="button"]:focus-visible,
[role="checkbox"]:focus-visible {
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

.field {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  min-height: 52px;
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

/* 登录页专用按钮：通栏 + 主行动高度，与共享 .btn（卡内 CTA）形态不同，故用独立类名，
   避免污染 app-shell；按压反馈与全站一致（index.scss 基础层的 scale(.97) 只作用于 .btn，
   这里显式补 transition，动效时长/曲线仍走令牌）。 */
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
  width: 18px;
  height: 18px;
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

/* 技师入驻流程说明（口径 = 原型 t-login.html .join，令牌见 tokens.scss） */
.join {
  margin: var(--space-lg) 0 0;
  padding: var(--space-lg) var(--space-md);
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--card-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}
.join__head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}
.join__icon {
  display: grid;
  flex: none;
  place-items: center;
  width: var(--control-h);
  height: var(--control-h);
  border-radius: var(--radius-sm);
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
}
.join__text {
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
}
.join__title {
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--color-ink);
}
.join__sub {
  font-size: var(--text-xs);
  color: var(--color-muted);
}
.join__steps {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  margin-top: var(--space-md);
}
.join__step {
  display: flex;
  align-items: flex-start;
  gap: var(--space-sm);
}
.join__num {
  display: grid;
  flex: none;
  place-items: center;
  width: var(--icon-lg);
  height: var(--icon-lg);
  border-radius: 50%;
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
  font-size: var(--text-xs);
  font-weight: 700;
}
.join__step-text {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: var(--space-3xs);
  min-width: 0;
}
.join__step-title {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}
.join__step-desc {
  font-size: var(--text-xs);
  line-height: var(--leading-body);
  color: var(--color-muted);
}
.join__cta {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: var(--control-h-lg);
  margin-top: var(--space-md);
  border: var(--rule-hair) solid var(--color-accent-deep);
  border-radius: var(--radius-pill);
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
  font-size: var(--text-base);
  font-weight: 700;
}
.join__note {
  display: block;
  margin-top: var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-muted);
  text-align: center;
}
</style>
