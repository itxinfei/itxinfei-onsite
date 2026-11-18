<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'Login' })

definePage({
  style: {
    navigationBarTitleText: '登录',
    navigationStyle: 'custom',
  },
})

const tokenStore = useTokenStore()

// 表单数据
const mobile = ref('')
const code = ref('')
const agreed = ref(false)
const redirect = ref('')

// 倒计时
const countdown = ref(0)
let timer: ReturnType<typeof setInterval> | null = null

// 加载状态
const sending = ref(false)
const logging = ref(false)

// 手机号校验（30 §1.2.2：^1[3-9]\d{9}$）
const isMobileValid = computed(() => /^1[3-9]\d{9}$/.test(mobile.value))
const isCodeValid = computed(() => /^\d{6}$/.test(code.value))
const canLogin = computed(() => isMobileValid.value && isCodeValid.value && agreed.value && !logging.value)

onLoad((options) => {
  if (options?.redirect) {
    redirect.value = decodeURIComponent(options.redirect)
  }
})

// 获取验证码
async function handleSendCode() {
  if (!isMobileValid.value) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }
  if (countdown.value > 0 || sending.value)
    return

  sending.value = true
  try {
    const { smsSend } = await import('@/api/login')
    await smsSend(mobile.value)
    uni.showToast({ title: '验证码已发送', icon: 'success' })
    startCountdown()
  }
  catch (err: any) {
    // request.ts 已统一 toast 错误信息，这里无需重复
    console.error('发送验证码失败:', err)
  }
  finally {
    sending.value = false
  }
}

function startCountdown() {
  countdown.value = 60
  timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer!)
      timer = null
    }
  }, 1000)
}

// 登录
async function handleLogin() {
  if (!agreed.value) {
    uni.showToast({ title: '请先阅读并同意用户协议', icon: 'none' })
    return
  }
  if (!canLogin.value)
    return

  logging.value = true
  try {
    await tokenStore.login({ mobile: mobile.value, code: code.value })
    // 登录成功后跳转
    if (redirect.value) {
      uni.reLaunch({ url: redirect.value })
    }
    else {
      uni.switchTab({ url: '/pages/index/index' })
    }
  }
  catch (err: any) {
    console.error('登录失败:', err)
  }
  finally {
    logging.value = false
  }
}

// 微信登录（仅小程序）
async function handleWxLogin() {
  if (!agreed.value) {
    uni.showToast({ title: '请先阅读并同意用户协议', icon: 'none' })
    return
  }
  try {
    await tokenStore.wxLogin()
    uni.switchTab({ url: '/pages/index/index' })
  }
  catch (err: any) {
    console.error('微信登录失败:', err)
  }
}

function handleAgreement(type: 'user' | 'privacy') {
  uni.showToast({ title: type === 'user' ? '用户协议' : '隐私政策', icon: 'none' })
}
</script>

<template>
  <view class="login-page min-h-screen bg-white">
    <!-- 顶部品牌区 -->
    <view class="brand-area">
      <image src="/static/logo-mark.svg" alt="心飞到家" class="brand-logo" />
      <view class="brand-name">
        心飞到家
      </view>
      <view class="brand-slogan">
        上门推拿 · 康养调理 · 30 分钟到家
      </view>
    </view>

    <!-- 表单区 -->
    <view class="form-area">
      <!-- 手机号 -->
      <view class="input-group">
        <view class="input-label">
          手机号
        </view>
        <view class="input-row">
          <input
            v-model="mobile"
            type="number"
            :maxlength="11"
            placeholder="请输入手机号"
            class="flex-1 text-base"
            placeholder-class="text-[var(--color-rule-strong)]"
          />
        </view>
      </view>

      <!-- 验证码 -->
      <view class="input-group">
        <view class="input-label">
          验证码
        </view>
        <view class="input-row">
          <input
            v-model="code"
            type="number"
            :maxlength="6"
            placeholder="请输入验证码"
            class="flex-1 text-base"
            placeholder-class="text-[var(--color-rule-strong)]"
          />
          <view
            class="code-btn"
            :class="{ 'code-btn--disabled': !isMobileValid || countdown > 0 || sending }"
            @tap="handleSendCode"
          >
            {{ countdown > 0 ? `${countdown}s 后重发` : sending ? '发送中...' : '获取验证码' }}
          </view>
        </view>
      </view>

      <!-- 登录按钮 -->
      <view
        class="login-btn"
        :class="{ 'login-btn--disabled': !canLogin }"
        @tap="handleLogin"
      >
        {{ logging ? '登录中...' : '登录' }}
      </view>

      <!-- 微信登录（仅小程序） -->
      <!-- #ifdef MP-WEIXIN -->
      <view class="divider">
        <view class="divider-line" />
        <text class="divider-text">其他登录方式</text>
        <view class="divider-line" />
      </view>
      <view class="wx-login-btn" @tap="handleWxLogin">
        <text class="wx-icon">微</text>
        <text>微信一键登录</text>
      </view>
      <!-- #endif -->
    </view>

    <!-- 协议 -->
    <view class="agreement-area">
      <view
        class="checkbox"
        :class="{ 'checkbox--checked': agreed }"
        @tap="agreed = !agreed"
      >
        <text v-if="agreed" class="checkbox-icon">✓</text>
      </view>
      <view class="agreement-text">
        <text>我已阅读并同意</text>
        <text class="agreement-link" @tap.stop="handleAgreement('user')">《用户协议》</text>
        <text>和</text>
        <text class="agreement-link" @tap.stop="handleAgreement('privacy')">《隐私政策》</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.login-page {
  padding: 0 $space-lg;
  padding-top: calc(env(safe-area-inset-top) + $space-3xl);
}

.brand-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: $space-2xl;

  .brand-logo {
    width: 140rpx;
    height: 140rpx;
    margin-bottom: $space-sm;
  }

  .brand-name {
    font-size: $text-title-xl;
    font-weight: 700;
    color: var(--color-accent-ink);
    letter-spacing: 4rpx;
  }

  .brand-slogan {
    margin-top: $space-tight;
    font-size: $text-sm;
    color: var(--color-muted);
  }
}

.form-area {
  .input-group {
    margin-bottom: $space-lg;

    .input-label {
      margin-bottom: $space-xs;
      font-size: $text-md;
      font-weight: 500;
      color: #333;
    }

    .input-row {
      display: flex;
      align-items: center;
      padding: $space-sm 0;
      border-bottom: 1rpx solid #eee;

      input {
        flex: 1;
        height: 48rpx;
        font-size: $text-base;
      }
    }
  }

  .code-btn {
    flex-shrink: 0;
    margin-left: $space-sm;
    padding: $space-tight $space-sm;
    font-size: $text-sm;
    color: var(--color-accent-ink);
    white-space: nowrap;
    border: 1rpx solid var(--color-accent-ink);
    border-radius: $radius-2xs;

    &--disabled {
      color: var(--color-rule-strong);
      border-color: var(--color-rule);
    }
  }

  .login-btn {
    margin-top: $space-lg;
    height: 96rpx;
    font-size: $text-base;
    font-weight: 600;
    line-height: 96rpx;
    color: #fff;
    text-align: center;
    background: linear-gradient(135deg, var(--color-accent-ink), var(--color-accent-ink));
    border-radius: $radius-pill;

    &--disabled {
      opacity: 0.4;
    }
  }

  .divider {
    display: flex;
    align-items: center;
    margin: $space-lg 0 $space-md;

    .divider-line {
      flex: 1;
      height: 1rpx;
      background: #eee;
    }

    .divider-text {
      margin: 0 $space-sm;
      font-size: $text-xs;
      color: #999;
    }
  }

  .wx-login-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 96rpx;
    font-size: $text-control;
    color: #333;
    background: var(--color-paper-2);
    border-radius: $radius-pill;

    .wx-icon {
      width: 44rpx;
      height: 44rpx;
      margin-right: $space-tight;
      font-size: $text-xs;
      line-height: 44rpx;
      color: #fff;
      text-align: center;
      background: var(--color-success);
      border-radius: 50%;
    }
  }
}

.agreement-area {
  position: fixed;
  right: 48rpx;
  bottom: calc(env(safe-area-inset-bottom) + 48rpx);
  left: 48rpx;
  display: flex;
  align-items: center;

  .checkbox {
    flex-shrink: 0;
    width: 32rpx;
    height: 32rpx;
    margin-right: $space-tight;
    border: 2rpx solid var(--color-rule-strong);
    border-radius: 50%;

    &--checked {
      background: var(--color-accent-ink);
      border-color: var(--color-accent-ink);
    }

    .checkbox-icon {
      display: block;
      font-size: $text-2xs;
      line-height: 32rpx;
      color: #fff;
      text-align: center;
    }
  }

  .agreement-text {
    font-size: $text-xs;
    color: #999;

    .agreement-link {
      color: var(--color-accent-ink);
    }
  }
}
</style>