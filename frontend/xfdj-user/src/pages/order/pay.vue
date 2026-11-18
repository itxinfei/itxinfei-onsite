<script lang="ts" setup>
import type { IMockPayResp } from '@/api/types/order'
import { onLoad } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { getPayStatus, mockPayCallback, payOrder } from '@/api/order'
import { useTokenStore } from '@/stores/token'
import { formatPrice } from '@/utils'

defineOptions({ name: 'OrderPay' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '收银台',
  },
})

// ============ 状态 ============
const tokenStore = useTokenStore()

const orderNo = ref('')
const payAmount = ref('') // 分，string

// 支付流程状态：init → ready → paying → success / error
const phase = ref<'init' | 'ready' | 'paying' | 'success' | 'error'>('init')
const payNo = ref('')
const errorMsg = ref('')

// 轮询控制
const MAX_POLL = 10 // 最多轮询 10 次
const POLL_INTERVAL = 1000 // 1s 间隔

// ============ 计算属性 ============
const payAmountYuan = () => formatPrice(payAmount.value)

// ============ 数据加载 ============
async function loadPayInfo() {
  phase.value = 'init'
  try {
    const res: IMockPayResp = await payOrder(orderNo.value)
    payNo.value = res.payNo
    phase.value = 'ready'
  }
  catch (e) {
    console.error('发起支付失败:', e)
    errorMsg.value = '发起支付失败，请重试'
    phase.value = 'error'
  }
}

// ============ 支付交互 ============
async function handlePay() {
  if (phase.value !== 'ready')
    return
  phase.value = 'paying'
  try {
    // 调 Mock 回调模拟支付成功（08 §6.1 M1 Mock 通道，无需登录态）
    await mockPayCallback({
      orderNo: orderNo.value,
      payNo: payNo.value,
      amount: Number(payAmount.value),
    })
    // 轮询确认支付状态
    await pollPayStatus()
  }
  catch (e) {
    console.error('支付失败:', e)
    errorMsg.value = '支付失败，请重试'
    phase.value = 'error'
  }
}

async function pollPayStatus() {
  for (let i = 0; i < MAX_POLL; i++) {
    try {
      const res = await getPayStatus(orderNo.value)
      if (res.payStatus === 'PAID') {
        phase.value = 'success'
        return
      }
    }
    catch (e) {
      console.warn('支付状态查询失败:', e)
    }
    await new Promise(resolve => setTimeout(resolve, POLL_INTERVAL))
  }
  // 轮询超时
  errorMsg.value = '支付确认超时，请稍后在订单列表查看'
  phase.value = 'error'
}

function handleRetry() {
  loadPayInfo()
}

function goOrderList() {
  uni.switchTab({ url: '/pages/order/list' })
}

function goHome() {
  uni.switchTab({ url: '/pages/index/index' })
}

// ============ 生命周期 ============
onLoad((options) => {
  if (!options?.orderNo || !options?.payAmount) {
    uni.showToast({ title: '参数错误', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 1000)
    return
  }

  // 未登录 → 跳登录页，登录后回跳
  if (!tokenStore.hasLogin) {
    const redirect = encodeURIComponent(`/pages/order/pay?orderNo=${options.orderNo}&payAmount=${options.payAmount}`)
    uni.redirectTo({ url: `/pages/login/index?redirect=${redirect}` })
    return
  }

  orderNo.value = options.orderNo
  payAmount.value = options.payAmount
  loadPayInfo()
})
</script>

<template>
  <view class="pay-page">
    <!-- A 顶栏 -->
    <view class="nav-bar">
      <view class="nav-back" @tap="goOrderList">
        <text class="back-icon">‹</text>
      </view>
      <text class="nav-title">收银台</text>
      <view class="nav-right" />
    </view>

    <!-- 加载中 -->
    <view v-if="phase === 'init'" class="status-center">
      <text class="status-text">正在获取支付信息...</text>
    </view>

    <!-- 收银台主体 -->
    <view v-else-if="phase === 'ready' || phase === 'paying'" class="cashier">
      <!-- 金额卡 -->
      <view class="amount-card">
        <text class="amount-label">支付金额</text>
        <view class="amount-row">
          <text class="amount-symbol">¥</text>
          <text class="amount-value">{{ payAmountYuan() }}</text>
        </view>
        <text class="amount-order-no">订单号：{{ orderNo }}</text>
      </view>

      <!-- 支付方式 -->
      <view class="method-card">
        <view class="section-title">支付方式</view>
        <view class="method-item method-item--selected">
          <view class="method-icon">
            <text class="method-icon-text">微</text>
          </view>
          <view class="method-info">
            <text class="method-name">微信支付</text>
            <text class="method-desc">M1 模拟通道</text>
          </view>
          <view class="method-check">
            <text class="check-icon">✓</text>
          </view>
        </view>
      </view>

      <!-- Mock 提示 -->
      <view class="mock-notice">
        <text class="notice-text">M1 阶段为模拟支付：点击下方按钮即视为支付成功，无需真实扣款。</text>
      </view>

      <!-- 底悬浮 CTA -->
      <view class="bottom-bar">
        <view
          class="pay-btn"
          :class="{ 'pay-btn--disabled': phase === 'paying' }"
          @tap="handlePay"
        >
          <text class="btn-text">{{ phase === 'paying' ? '支付中...' : `确认支付 ¥${payAmountYuan()}` }}</text>
        </view>
      </view>
    </view>

    <!-- 支付成功 -->
    <view v-else-if="phase === 'success'" class="result">
      <view class="result-icon result-icon--success">
        <text class="result-check">✓</text>
      </view>
      <text class="result-title">支付成功</text>
      <text class="result-amount">¥{{ payAmountYuan() }}</text>
      <text class="result-order-no">订单号：{{ orderNo }}</text>
      <view class="result-actions">
        <view class="result-btn result-btn--primary" @tap="goOrderList">
          <text class="result-btn-text">查看订单</text>
        </view>
        <view class="result-btn result-btn--ghost" @tap="goHome">
          <text class="result-btn-text result-btn-text--ghost">返回首页</text>
        </view>
      </view>
    </view>

    <!-- 支付失败 -->
    <view v-else-if="phase === 'error'" class="result">
      <view class="result-icon result-icon--error">
        <text class="result-x">✕</text>
      </view>
      <text class="result-title result-title--error">支付失败</text>
      <text class="result-desc">{{ errorMsg }}</text>
      <text class="result-order-no">订单号：{{ orderNo }}</text>
      <view class="result-actions">
        <view class="result-btn result-btn--primary" @tap="handleRetry">
          <text class="result-btn-text">重新支付</text>
        </view>
        <view class="result-btn result-btn--ghost" @tap="goOrderList">
          <text class="result-btn-text result-btn-text--ghost">查看订单</text>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.pay-page {
  min-height: 100vh;
  background: var(--color-page-bg);
}

// A 顶栏
.nav-bar {
  display: flex;
  align-items: center;
  height: 88rpx;
  padding: 0 $space-sm;
  padding-top: env(safe-area-inset-top);
  background: #fff;

  .nav-back {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 64rpx;
    height: 64rpx;

    .back-icon {
      font-size: $text-2xl;
      font-weight: 300;
      color: #333;
    }
  }

  .nav-title {
    flex: 1;
    font-size: $text-base;
    font-weight: 600;
    color: var(--color-ink);
    text-align: center;
  }

  .nav-right {
    width: 64rpx;
  }
}

// 加载中
.status-center {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-top: $space-4xl;

  .status-text {
    font-size: $text-md;
    color: #999;
  }
}

// 收银台
.cashier {
  padding: $space-sm;
}

// 金额卡
.amount-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $space-xl $space-sm $space-lg;
  background: #fff;
  border-radius: $radius-card;

  .amount-label {
    font-size: $text-sm;
    color: #999;
  }

  .amount-row {
    display: flex;
    align-items: baseline;
    margin-top: $space-xs;

    .amount-symbol {
      font-size: $text-lg;
      font-weight: 700;
      color: var(--color-ink);
    }

    .amount-value {
      font-size: $text-display-xl;
      font-weight: 700;
      color: var(--color-ink);
      line-height: 1.1;
    }
  }

  .amount-order-no {
    margin-top: $space-snug;
    font-size: $text-2xs;
    color: #bbb;
  }
}

// 支付方式
.method-card {
  margin-top: $space-snug;
  padding: $space-sm;
  background: #fff;
  border-radius: $radius-card;

  .section-title {
    font-size: $text-control;
    font-weight: 700;
    color: var(--color-ink);
    margin-bottom: $space-snug;
  }
}

.method-item {
  display: flex;
  align-items: center;
  padding: $space-snug;
  background: var(--color-paper-2);
  border: 2rpx solid transparent;
  border-radius: $radius-xs;

  &--selected {
    background: var(--color-accent-mid);
    border-color: var(--color-accent-ink);
  }

  .method-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 72rpx;
    height: 72rpx;
    margin-right: $space-snug;
    background: var(--color-success);
    border-radius: $radius-xs;

    .method-icon-text {
      font-size: $text-base;
      font-weight: 700;
      color: #fff;
    }
  }

  .method-info {
    flex: 1;

    .method-name {
      font-size: $text-md;
      font-weight: 600;
      color: #333;
    }

    .method-desc {
      display: block;
      margin-top: $space-3xs;
      font-size: $text-2xs;
      color: #999;
    }
  }

  .method-check {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 40rpx;
    height: 40rpx;
    background: var(--color-accent-ink);
    border-radius: 50%;

    .check-icon {
      font-size: $text-xs;
      font-weight: 700;
      color: #fff;
    }
  }
}

// Mock 提示
.mock-notice {
  margin-top: $space-snug;
  padding: $space-snug $space-sm;
  background: var(--color-warn-soft);
  border-radius: $radius-2xs;

  .notice-text {
    font-size: $text-xs;
    line-height: 1.6;
    color: var(--color-gold-ink);
  }
}

// 底悬浮 CTA
.bottom-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  padding: $space-xs $space-sm calc($space-xs + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1rpx solid var(--color-rule);

  .pay-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 88rpx;
    background: var(--color-accent-ink);
    border-radius: $radius-pill;

    .btn-text {
      font-size: $text-base;
      font-weight: 700;
      color: #fff;
    }

    &--disabled {
      opacity: 0.6;
    }
  }
}

// 结果页
.result {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: $space-3xl;

  .result-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 140rpx;
    height: 140rpx;
    border-radius: 50%;

    &--success {
      background: var(--color-accent-mid);

      .result-check {
        font-size: $text-display-xl;
        font-weight: 700;
        color: var(--color-accent-ink);
      }
    }

    &--error {
      background: var(--color-alert-soft);

      .result-x {
        font-size: $text-3xl;
        font-weight: 700;
        color: var(--color-alert-text);
      }
    }
  }

  .result-title {
    margin-top: $space-md;
    font-size: $text-lg;
    font-weight: 700;
    color: var(--color-ink);

    &--error {
      color: var(--color-alert-text);
    }
  }

  .result-amount {
    margin-top: $space-xs;
    font-size: $text-2xl;
    font-weight: 700;
    color: var(--color-ink);
  }

  .result-desc {
    margin-top: $space-xs;
    font-size: $text-sm;
    color: #999;
    text-align: center;
    padding: 0 $space-lg;
  }

  .result-order-no {
    margin-top: $space-tight;
    font-size: $text-2xs;
    color: #bbb;
  }

  .result-actions {
    display: flex;
    gap: $space-sm;
    margin-top: $space-xl;
    padding: 0 $space-lg;
  }

  .result-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 260rpx;
    height: 80rpx;
    border-radius: $radius-pill;

    &--primary {
      background: var(--color-accent-ink);
    }

    &--ghost {
      background: #fff;
      border: 2rpx solid var(--color-accent-ink);
    }

    .result-btn-text {
      font-size: $text-md;
      font-weight: 600;
      color: #fff;

      &--ghost {
        color: var(--color-accent-ink);
      }
    }
  }
}
</style>