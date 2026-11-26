<script lang="ts" setup>
import type { IMockPayResp } from '@/api/types/order'
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { getPayStatus, mockPayCallback, payOrder } from '@/api/order'
import { useTokenStore } from '@/stores/token'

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

// init → ready → paying（成功即跳走，失败回 ready）
const phase = ref<'init' | 'ready' | 'paying'>('init')
const payNo = ref('')

// 支付方式：原型 .list-row[data-pay] 单选（M1 仅微信支付可发起）
const payMethod = ref<'wechat' | 'balance' | 'card'>('wechat')
const methods = [
  { key: 'wechat' as const, label: '微信支付', value: '推荐' },
  { key: 'balance' as const, label: '余额支付', value: '余额 ¥0.00，不足' },
  { key: 'card' as const, label: '服务卡', value: '未开通' },
]

/**
 * 费用明细：原型 c-pay.html 为静态演示数据（项目费用 218.00 / 出行费 8.00 / 优惠 -0.00）。
 * 08 未给收银台明细字段（IMockPayResp 仅 payUrl + payNo），故保留原型演示行，
 * 合计一律取真实应付金额，避免演示值与真实金额互相矛盾。
 */
const feeRows = ref([
  { label: '项目费用', value: '218.00', strong: false },
  { label: '出行费', value: '8.00', strong: false },
  { label: '优惠', value: '-0.00', strong: false },
])
const feeTotal = ref('226.00')

// ============ 计算属性 ============
/** 分 → 元，固定两位小数（原型 ¥226.00 口径；formatPrice 会省略尾零，不适用） */
function yuan2(cents: string | number | null | undefined): string {
  const n = Number(cents)
  if (!cents || Number.isNaN(n))
    return '0.00'
  return (n / 100).toFixed(2)
}

/** 应付金额：优先取 URL 传入的分值，缺失时用费用明细合计，避免顶部 0.00 与明细矛盾 */
const amountYuan = computed(() => (payAmount.value ? yuan2(payAmount.value) : feeTotal.value))
const amountText = () => `¥${amountYuan.value}`
const submitText = () => `确认支付 ${amountText()}`

/** 费用数值 → 带符号金额文本（原型口径：负号在 ¥ 之前，如 -¥0.00） */
function feeText(value: string) {
  return value.startsWith('-') ? `-¥${value.slice(1)}` : `¥${value}`
}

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
    uni.showToast({ title: '发起支付失败，请重试', icon: 'none' })
    phase.value = 'ready'
  }
}

function selectPay(key: 'wechat' | 'balance' | 'card') {
  payMethod.value = key
}

// ============ 支付交互 ============
async function handlePay() {
  if (phase.value !== 'ready')
    return
  if (payMethod.value !== 'wechat') {
    uni.showToast({ title: 'M1 阶段仅支持微信支付（Mock）', icon: 'none' })
    return
  }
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
    uni.showToast({ title: '支付失败，请重试', icon: 'none' })
    phase.value = 'ready'
  }
}

async function pollPayStatus() {
  for (let i = 0; i < 10; i++) {
    try {
      const res = await getPayStatus(orderNo.value)
      if (res.payStatus === 'PAID') {
        uni.redirectTo({ url: `/pages/order/detail?orderNo=${orderNo.value}` })
        return
      }
    }
    catch (e) {
      console.warn('支付状态查询失败:', e)
    }
    await new Promise(resolve => setTimeout(resolve, 1000))
  }
  uni.showToast({ title: '支付确认超时，请稍后在订单列表查看', icon: 'none' })
  phase.value = 'ready'
}

function goBack() {
  uni.navigateBack()
}

// ============ 生命周期 ============
onLoad((options) => {
  if (!options?.orderNo) {
    uni.showToast({ title: '页面参数缺失，请返回重试', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 1000)
    return
  }

  orderNo.value = options.orderNo
  payAmount.value = options.payAmount || ''
  feeTotal.value = yuan2(payAmount.value)

  // 未登录 → 跳登录页，登录后回跳
  if (!tokenStore.hasLogin) {
    const redirect = encodeURIComponent(`/pages/order/pay?orderNo=${options.orderNo}&payAmount=${options.payAmount || ''}`)
    uni.redirectTo({ url: `/pages/login/index?redirect=${redirect}` })
    return
  }

  loadPayInfo()
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">收银台</text>

    <!-- 顶栏：返回 + 标题（原型 @page-head） -->
    <app-page-head title="收银台" @back="goBack" />

    <view class="page-body" aria-label="收银台">
      <!-- 应付金额卡 -->
      <view class="card stack stack--xs center">
        <text class="xs muted">应付金额</text>
        <text class="pay-amount">{{ amountText() }}</text>
        <text class="xs muted">请在 14:58 内完成支付，超时订单自动取消（35 支付超时口径）</text>
      </view>

      <!-- 支付方式（单选，互斥） -->
      <text class="sec-title">支付方式</text>
      <view class="list-group" role="radiogroup" aria-label="支付方式">
        <view
          v-for="m in methods"
          :key="m.key"
          class="list-row"
          role="radio"
          :aria-checked="payMethod === m.key"
          :data-pay="m.key"
          @tap="selectPay(m.key)"
          hover-class="press-hover"
          hover-stay-time="80"
        >
          <text class="list-row__label">{{ m.label }}</text>
          <text class="list-row__value">{{ m.value }}</text>
          <view class="radio" :class="{ 'is-on': payMethod === m.key }" aria-hidden="true" />
        </view>
      </view>

      <!-- 费用明细 -->
      <text class="sec-title">费用明细</text>
      <view class="list-group" aria-label="费用明细">
        <view v-for="row in feeRows" :key="row.label" class="list-row list-row--static">
          <text class="list-row__label" :class="{ strong: row.strong }">{{ row.label }}</text>
          <text class="list-row__value num" :class="{ strong: row.strong }">{{ feeText(row.value) }}</text>
        </view>
        <view class="list-row list-row--static">
          <text class="list-row__label strong">合计</text>
          <text class="list-row__value num strong">{{ feeText(feeTotal) }}</text>
        </view>
      </view>

      <text class="xs muted">点击「确认支付」即表示同意《心飞到家服务协议》与《退款规则》；当前为模拟支付，不产生真实扣款。</text>
    </view>

    <!-- 底部支付栏：支付类 fixed 常驻（09 §1.4.22），自带底部安全区 -->
    <view class="submit-bar submit-bar--fixed">
      <view class="btn btn--primary" :class="{ 'is-disabled': phase === 'paying' }" @tap="handlePay" hover-class="press-hover" hover-stay-time="80">
        {{ phase === 'paying' ? '支付中...' : submitText() }}
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 共享类（.card/.stack/.stack--xs/.page-body/.sec-title/.list-group/.list-row/
 * .radio/.pay-amount/.submit-bar/.xs/.muted/.strong/.num/.center）已迁至 src/style/app-shell.scss，
 * 本页只保留私有态：支付中按钮置灰（原型无此态，属真实交互反馈）。 */
.btn.is-disabled {
  opacity: 0.6;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：收银台内容加载即一次轻升（仅一次）。
 * 点按反馈：支付方式行、按钮按下微缩，过渡走令牌。 */
@keyframes op-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-body {
  animation: op-rise var(--dur-long) var(--ease-out) both;
}

.list-row,
.radio,
.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.97);
  }
}

.list-row:active {
  background-color: var(--color-paper-2);
}

.btn--primary:active {
  box-shadow: var(--shadow-btn-press);
}
</style>
