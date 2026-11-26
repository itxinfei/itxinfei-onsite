<script lang="ts" setup>
import { computed, onUnmounted, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'Login' })

definePage({
  style: {
    navigationBarTitleText: '登录',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端登录
 * 1:1 复刻 docs/prototypes/c-login.html（结构 / 文案 / 素材）
 * 样式来源：docs/prototypes/app.css（.login-* / .agreement / .field__*）
 * ============================================================ */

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
const canLogin = computed(() => {
  // #ifdef H5
  // H5 无短信通道：只需勾选协议，走 Mock 一键登录
  return agreed.value && !logging.value
  // #endif
  // #ifndef H5
  return isMobileValid.value && isCodeValid.value && agreed.value && !logging.value
  // #endif
})

onLoad((options) => {
  if (options?.redirect) {
    redirect.value = decodeURIComponent(options.redirect)
  }
})

// 计时器泄漏防护：页面卸载时清理倒计时（54 报告 U-P1-3）
onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})

function startCountdown() {
  countdown.value = 60
  timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      if (timer) {
        clearInterval(timer)
        timer = null
      }
    }
  }, 1000)
}

// ============ 交互 ============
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
  import('@/api/login')
    .then(({ smsSend }) => smsSend(mobile.value))
    .then(() => {
      uni.showToast({ title: '验证码已发送', icon: 'success' })
      startCountdown()
    })
    .catch((err: any) => {
      console.error('发送验证码失败:', err)
      uni.showToast({ title: '验证码发送失败，请稍后重试', icon: 'none' })
    })
    .finally(() => {
      sending.value = false
    })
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
    // #ifdef H5
    // H5 无微信/短信通道，走 M1 Mock 登录（mini-login，08 §2.1）
    await tokenStore.wxLogin('h5-mock')
    // #endif
    // #ifndef H5
    await tokenStore.login({ mobile: mobile.value, code: code.value })
    // #endif
    if (redirect.value) {
      uni.reLaunch({ url: redirect.value })
    }
    else {
      uni.switchTab({ url: '/pages/index/index' })
    }
  }
  catch (err: any) {
    console.error('登录失败:', err)
    uni.showToast({ title: '登录失败，请稍后重试', icon: 'none' })
  }
  finally {
    logging.value = false
  }
}

function handleAgreement(type: 'user' | 'privacy' | 'convention') {
  const map = {
    user: '用户协议',
    privacy: '隐私政策',
    convention: '平台公约',
  }
  uni.showToast({ title: map[type], icon: 'none' })
}
</script>

<template>
  <view class="app app--login">
    <text class="visually-hidden">登录</text>
    <header class="login-hero">
      <view class="login-hero__close" aria-label="关闭" @tap="handleClose" hover-class="press-hover" hover-stay-time="80">
        <image class="icon" src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" />
      </view>
      <view class="login-hero__wrap">
        <view class="login-hero__text">
          <view class="login-hero__hello">
            Hello!
          </view>
          <view class="login-hero__sub">
            欢迎来到心飞到家
          </view>
        </view>
        <image class="login-hero__art" src="/static/proto/icons/i-50.svg" mode="aspectFit" />
      </view>
    </header>

    <view class="form">
      <view class="login-field">
        <input
          v-model="mobile"
          class="login-field__input"
          type="tel"
          inputmode="numeric"
          :maxlength="11"
          placeholder="请输入手机号"
          aria-label="手机号"
        >
        <view v-if="mobile" class="field__clear" aria-label="清空" @tap="handleClearMobile" hover-class="press-hover" hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-close-w.svg" mode="aspectFit" />
        </view>
      </view>

      <view class="login-field">
        <input
          v-model="code"
          class="login-field__input"
          type="text"
          inputmode="numeric"
          :maxlength="6"
          placeholder="请输入验证码"
          aria-label="验证码"
        >
        <view class="field__resend" @tap="handleResend" hover-class="press-hover" hover-stay-time="80">
          {{ countdown > 0 ? `重新发送(${countdown}s)` : sending ? '发送中...' : '重新发送' }}
        </view>
      </view>

      <view
        class="login-btn"
        :class="{ 'login-btn--disabled': !canLogin }"
        @tap="handleLogin"
        hover-class="press-hover"
        hover-stay-time="80"
      >
        {{ logging ? '登录中...' : '登录' }}
      </view>

      <view class="agreement">
        <view class="agreement__check" :class="{ 'is-on': agreed }" @tap="agreed = !agreed" hover-class="press-hover" hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-60-w.svg" mode="aspectFit" />
        </view>
        <text class="agreement__text">
          我已阅读并同意
          <text class="link" @tap.stop="handleAgreement('user')">《用户协议》</text>
          <text class="link" @tap.stop="handleAgreement('privacy')">《隐私政策》</text>
          <text class="link" @tap.stop="handleAgreement('convention')">《上门按摩服务行业平台公约》</text>
          ，未注册的手机号将自动创建心飞到家账号
        </text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 口径：docs/prototypes/app.css（.app--login / .login-hero* / .form / .login-field / .login-btn / .agreement / .field__*） */
/* 移动壳 .app 已收敛到全局 style/app-shell.scss */

.app--login {
  background: var(--color-login-bg);
}

/* 原型 c-login.html 内联：body { background: var(--color-login-bg) }
 * 宽屏下 .app 只有 390 宽，左右露出的 body 底色需与原型一致 */
:global(body) {
  background: var(--color-login-bg);
}

.login-hero {
  position: relative;
  /* 状态栏避让：登录页 custom 导航，hero 从屏幕顶开始 */
  padding: calc(env(safe-area-inset-top) + var(--space-xl)) var(--space-md) var(--space-2xl);
  background: var(--color-login-grad);

  .login-hero__close {
    position: absolute;
    top: calc(env(safe-area-inset-top) + var(--space-lg));
    right: var(--space-md);
    display: grid;
    place-items: center;
    width: 36px;
    height: 36px;
    border-radius: 50%;
    color: var(--color-ink);

    .icon {
      width: var(--icon-md);
      height: var(--icon-md);
    }

    /* 热区：36×36 → 44×44（口径同原型 app.css `.hero__close::after` inset -4px；
     * 本元素为 absolute，伪元素锚定自身，视觉零变化） */
    &::after {
      content: '';
      position: absolute;
      inset: -4px;
      border-radius: inherit;
    }
  }

  .login-hero__wrap {
    display: flex;
    align-items: center;
    gap: var(--space-md);
  }

  .login-hero__text {
    flex: 1;
    min-width: 0;
  }

  .login-hero__hello {
    font-size: var(--text-display-xl);
    font-weight: 900;
    letter-spacing: -0.02em;
    color: var(--color-ink);
  }

  .login-hero__sub {
    margin-top: var(--space-sm);
    font-size: var(--text-lg);
    font-weight: 700;
    color: var(--color-accent-ink);
  }

  .login-hero__art {
    flex: none;
    width: 150px;
    height: 150px;
  }
}

.form {
  position: relative;
  margin: -40px var(--page-gutter) 0;
  padding: var(--space-xl) var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-lg) var(--radius-lg) var(--radius-card) var(--radius-card);
  box-shadow: var(--shadow-card);
}

.login-field {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  min-height: 58px;
  padding: 0 var(--space-md);
  background: var(--color-page-bg);
  border-radius: var(--radius-pill);

  & + .login-field {
    margin-top: var(--space-md);
  }

  .login-field__input {
    flex: 1;
    min-width: 0;
    border: 0;
    background: transparent;
    font: inherit;
    font-size: var(--text-lg);
    font-weight: 600;
    color: var(--color-ink);
  }

  .login-field__input::placeholder {
    color: var(--color-muted);
    font-weight: 400;
  }
}

.field__clear {
  flex: none;
  display: grid;
  place-items: center;
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: var(--color-control-bg);
  color: var(--color-ink-inverse);

  .icon {
    width: 14px;
    height: 14px;
  }
}

.field__resend {
  flex: none;
  border: 0;
  background: transparent;
  font: inherit;
  font-size: var(--text-sm);
  color: var(--color-muted);
  white-space: nowrap;
}

.login-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 52px;
  margin-top: var(--space-xl);
  border: 0;
  border-radius: var(--radius-pill);
  background: var(--color-accent);
  font: inherit;
  font-size: var(--text-lg);
  font-weight: 700;
  text-align: center;
  box-shadow: var(--shadow-btn);
  /* 绿底文字用深墨字（对比度 7.64），白字压翠绿仅 2.21 不达标，口径同 .btn--primary */
  color: var(--color-on-accent);

  &--disabled {
    background: var(--color-login-btn);
    color: var(--color-muted);
    box-shadow: none;
  }
}

.agreement {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-md);
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-muted);

  .agreement__check {
    flex: none;
    display: grid;
    place-items: center;
    width: 18px;
    height: 18px;
    margin-top: 3px;
    border-radius: 50%;
    background: var(--color-kk-top);
    color: var(--color-ink-inverse);

    .icon {
      width: 12px;
      height: 12px;
    }

    &.is-on {
      background: var(--color-accent);
    }
  }

  .agreement__text {
    flex: 1;
  }

  .link {
    color: var(--color-accent-deep);
    text-decoration: none;
  }
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：登录主体加载即一次轻升（仅一次，登录页 hero 入场）。
 * 点按反馈：协议勾选、链接、登录按钮按下微缩，过渡走令牌。 */
@keyframes lg-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-md));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app--login > .login-hero,
.app--login > .login-field,
.app--login > .login-btn,
.app--login > .agreement {
  animation: lg-rise var(--dur-long) var(--ease-out) both;
}

.app--login > .login-hero {
  animation-delay: 0ms;
}
.app--login > .login-field:nth-of-type(1) {
  animation-delay: 60ms;
}
.app--login > .login-field:nth-of-type(2) {
  animation-delay: 120ms;
}
.app--login > .login-btn {
  animation-delay: 180ms;
}
.app--login > .agreement {
  animation-delay: 240ms;
}

.agreement__check,
.link,
.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.97);
  }
}

.btn--primary:active {
  box-shadow: var(--shadow-btn-press);
}
</style>
