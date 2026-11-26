<script lang="ts" setup>
import { computed, onUnmounted, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import LoginAgreement from './_components/login-agreement.vue'
import LoginHero from './_components/login-hero.vue'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'Login' })

definePage({
  style: {
    // 自绘页头（hero），隐藏原生导航栏
    navigationBarTitleText: '登录',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端登录
 * 1:1 复刻 docs/prototypes/c-login.html（结构 / 文案 / 素材）
 * 样式来源：docs/prototypes/app.css（.app--login / .form / .login-field / .login-btn / .field__*）
 * 拆分：hero 与协议行各自成组件（13 §19.2 页面 ≤400 行）。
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

    <LoginHero class="rise" @close="handleClose" />

    <view class="form rise rise--d1">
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
        <view
          v-if="mobile"
          class="field__clear"
          aria-label="清空"
          hover-class="press-hover"
          :hover-stay-time="80"
          @tap="handleClearMobile"
        >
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
        <view class="field__resend" hover-class="press-hover" :hover-stay-time="80" @tap="handleResend">
          {{ countdown > 0 ? `重新发送(${countdown}s)` : sending ? '发送中...' : '重新发送' }}
        </view>
      </view>

      <view
        class="login-btn"
        :class="{ 'login-btn--disabled': !canLogin }"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="handleLogin"
      >
        {{ logging ? '登录中...' : '登录' }}
      </view>

      <LoginAgreement v-model="agreed" @link="handleAgreement" />
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 口径：docs/prototypes/app.css（.app--login / .form / .login-field / .login-btn / .field__*）
 * 移动壳 .app 已收敛到全局 style/app-shell.scss */

.app--login {
  background: var(--color-login-bg);
}

/* 原型 c-login.html 内联：body { background: var(--color-login-bg) }
 * 宽屏下 .app 只有 390 宽，左右露出的 body 底色需与原型一致 */
:global(body) {
  background: var(--color-login-bg);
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
  gap: var(--space-sm);
  align-items: center;
  min-height: 58px;
  padding: 0 var(--space-md);
  background: var(--color-page-bg);
  border-radius: var(--radius-pill);

  & + & {
    margin-top: var(--space-md);
  }
}

.login-field__input {
  flex: 1;
  min-width: 0;
  font-family: inherit;
  font-size: var(--text-lg);
  font-weight: 600;
  color: var(--color-ink);
  background: transparent;
  border: 0;

  &::placeholder {
    font-weight: 400;
    color: var(--color-muted);
  }
}

.field__clear {
  display: grid;
  flex: none;
  place-items: center;
  width: 26px;
  height: 26px;
  color: var(--color-ink-inverse);
  background: var(--color-control-bg);
  border-radius: 50%;

  .icon {
    width: 14px;
    height: 14px;
  }
}

.field__resend {
  flex: none;
  font-family: inherit;
  font-size: var(--text-sm);
  color: var(--color-muted);
  white-space: nowrap;
  background: transparent;
  border: 0;
}

.login-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 52px;
  margin-top: var(--space-xl);
  font-family: inherit;
  font-size: var(--text-lg);
  font-weight: 700;
  text-align: center;
  /* 绿底文字用深墨字（对比度 7.64），白字压翠绿仅 2.21 不达标，口径同 .btn--primary */
  color: var(--color-on-accent);
  background: var(--color-accent);
  border: 0;
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-btn);

  &--disabled {
    color: var(--color-muted);
    background: var(--color-login-btn);
    box-shadow: none;
  }
}
</style>
