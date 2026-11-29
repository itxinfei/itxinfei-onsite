<script lang="ts" setup>
import { allowGuest } from '@/utils/guest'
import type { IOrderDetail } from '@/api/types/order'
import { ORDER_STATUS } from '@/api/types/order'
import { onLoad, onUnload } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { getOrderDetail, getPayStatus, mockPayCallback, payOrder } from '@/api/order'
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
const payDeadline = ref('')
const detail = ref<IOrderDetail | null>(null)
const payNo = ref('')

const phase = ref<'loading' | 'error' | 'ready' | 'paying' | 'unavailable'>('loading')
const loadErrorText = ref('支付信息加载失败，请检查网络后重试。')
let loadSequence = 0
let paymentSequence = 0

const methods = [
  { key: 'wechat' as const, label: '微信支付', value: '已选择', available: true },
  { key: 'balance' as const, label: '余额支付', value: '未开通', available: false },
  { key: 'card' as const, label: '服务卡', value: '未开通', available: false },
] as const
type PayMethod = typeof methods[number]['key']

function yuan2(cents: string | number | null | undefined): string {
  const n = Number(cents)
  if (!cents || !Number.isFinite(n))
    return '0.00'
  return (n / 100).toFixed(2)
}

const feeRows = computed(() => {
  const discount = Number(detail.value?.discountAmount)
  return [
    { label: '项目费用', value: yuan2(detail.value?.amount) },
    { label: '出行费', value: yuan2(detail.value?.travelFee) },
    { label: '优惠', value: discount > 0 ? `-${yuan2(discount)}` : yuan2(discount) },
  ]
})
const feeTotal = computed(() => yuan2(detail.value?.payAmount))
const amountText = () => `¥${feeTotal.value}`
const submitText = () => `确认支付 ${amountText()}`
const deadlineText = computed(() => {
  if (!payDeadline.value)
    return '请在订单支付时限内完成支付，超时订单自动取消'
  return `支付截止时间：${payDeadline.value.replace('T', ' ').slice(0, 16)}，超时订单自动取消`
})

function feeText(value: string) {
  return value.startsWith('-') ? `-¥${value.slice(1)}` : `¥${value}`
}

/** 25 §1.1：0 仅在有支付时间时视为已支付；1-8/13 为已支付链路，9-12 当前不可支付。 */
function isPaidOrder(order: IOrderDetail) {
  if (order.status === ORDER_STATUS.PENDING_PAY)
    return Boolean(order.payTime)
  if (order.status === ORDER_STATUS.AFTER_SALE
    || order.status === ORDER_STATUS.REFUNDING
    || order.status === ORDER_STATUS.REFUNDED
    || order.status === ORDER_STATUS.CANCELLED) {
    return false
  }
  return order.status >= ORDER_STATUS.PENDING_ACCEPT && order.status <= ORDER_STATUS.SETTLED
}

function openOrderDetail() {
  const query = new URLSearchParams({ orderNo: orderNo.value })
  uni.redirectTo({ url: `/pages/order/detail?${query.toString()}` })
}

async function loadPayInfo() {
  if (!orderNo.value)
    return
  const requestId = ++loadSequence
  paymentSequence++
  phase.value = 'loading'
  payNo.value = ''
  try {
    const order = await getOrderDetail(orderNo.value)
    if (requestId !== loadSequence)
      return
    detail.value = order
    if (isPaidOrder(order)) {
      openOrderDetail()
      return
    }
    if (order.status !== ORDER_STATUS.PENDING_PAY) {
      phase.value = 'unavailable'
      return
    }
    const res = await payOrder(orderNo.value)
    if (requestId !== loadSequence)
      return
    if (!res.payNo)
      throw new Error('支付单号缺失')
    payNo.value = res.payNo
    phase.value = 'ready'
  }
  catch (e) {
    if (requestId !== loadSequence)
      return
    console.error('加载支付信息失败:', e)
    payNo.value = ''
    loadErrorText.value = '支付信息加载失败，请检查网络后重试。'
    phase.value = 'error'
  }
}

function selectPay(key: PayMethod) {
  if (key !== 'wechat')
    return
}

function handlePayMethodKeydown(event: KeyboardEvent, key: PayMethod) {
  if (key !== 'wechat')
    return
  if (event.key === 'Enter' && !event.repeat) {
    event.preventDefault()
    selectPay(key)
  }
  else if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
  }
  else if (['ArrowLeft', 'ArrowRight', 'ArrowUp', 'ArrowDown', 'Home', 'End'].includes(event.key)) {
    event.preventDefault()
  }
}

function handlePayMethodKeyup(event: KeyboardEvent, key: PayMethod) {
  if ((event.key === ' ' || event.code === 'Space') && key === 'wechat') {
    event.preventDefault()
    if (!event.repeat)
      selectPay(key)
  }
}

async function handlePay() {
  if (phase.value !== 'ready')
    return
  const amount = Number(detail.value?.payAmount)
  if (!payNo.value || !detail.value || !Number.isSafeInteger(amount) || amount < 0) {
    payNo.value = ''
    loadErrorText.value = '支付信息不完整，请重新加载。'
    phase.value = 'error'
    uni.showToast({ title: '支付信息不完整，请重新加载', icon: 'none' })
    return
  }
  const requestId = ++paymentSequence
  phase.value = 'paying'
  try {
    await mockPayCallback({
      orderNo: orderNo.value,
      payNo: payNo.value,
      amount,
    })
    if (requestId !== paymentSequence)
      return
    await pollPayStatus(requestId)
  }
  catch (e) {
    if (requestId !== paymentSequence)
      return
    console.error('支付失败:', e)
    uni.showToast({ title: '支付失败，请重试', icon: 'none' })
    phase.value = 'ready'
  }
}

async function pollPayStatus(requestId: number) {
  for (let i = 0; i < 10; i++) {
    try {
      const res = await getPayStatus(orderNo.value)
      if (requestId !== paymentSequence)
        return
      if (res.payStatus === 'PAID') {
        openOrderDetail()
        return
      }
    }
    catch (e) {
      if (requestId !== paymentSequence)
        return
      console.warn('支付状态查询失败:', e)
    }
    await new Promise(resolve => setTimeout(resolve, 1000))
    if (requestId !== paymentSequence)
      return
  }
  payNo.value = ''
  loadErrorText.value = '支付结果确认超时，请重新加载支付状态。'
  phase.value = 'error'
  uni.showToast({ title: '支付确认超时，请重新加载', icon: 'none' })
}

function goBack() {
  uni.navigateBack()
}

function handleSubmit() {
  if (phase.value === 'error')
    void loadPayInfo()
  else
    void handlePay()
}

function handleSubmitKeydown(event: KeyboardEvent) {
  if (event.key === 'Enter' && !event.repeat) {
    event.preventDefault()
    handleSubmit()
  }
  else if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
  }
}

function handleSubmitKeyup(event: KeyboardEvent) {
  if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
    if (!event.repeat)
      handleSubmit()
  }
}

onLoad((options) => {
  if (!options?.orderNo) {
    phase.value = 'error'
    uni.showToast({ title: '页面参数缺失，请返回重试', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 1000)
    return
  }

  orderNo.value = options.orderNo
  payDeadline.value = options.payDeadline || ''
  const query = new URLSearchParams({ orderNo: options.orderNo })
  if (payDeadline.value)
    query.set('payDeadline', payDeadline.value)

  if (!tokenStore.hasLogin && !allowGuest()) {
    const redirect = encodeURIComponent(`/pages/order/pay?${query.toString()}`)
    uni.redirectTo({ url: `/pages/login/index?redirect=${redirect}` })
    return
  }

  void loadPayInfo()
})

onUnload(() => {
  loadSequence++
  paymentSequence++
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">收银台</text>

    <!-- 顶栏：返回 + 标题（原型 @page-head） -->
    <app-page-head title="收银台" @back="goBack" />

    <view class="page-body" aria-label="收银台">
      <view v-if="phase === 'loading'" class="card stack stack--sm center" role="status">
        <text class="sm muted">正在加载订单与支付信息…</text>
      </view>

      <view v-else-if="phase === 'error'" class="card stack stack--sm" role="alert">
        <text class="sm">{{ loadErrorText }}</text>
        <view class="btn btn--sm btn--quiet" role="button" tabindex="0" @tap="handleSubmit" @keydown="handleSubmitKeydown" @keyup="handleSubmitKeyup">
          <text>重新加载</text>
        </view>
      </view>

      <view v-else-if="phase === 'unavailable'" class="card stack stack--sm" role="alert">
        <text class="sm">当前订单状态不可支付{{ detail?.statusLabel ? `（${detail.statusLabel}）` : '' }}。</text>
      </view>

      <template v-else>
        <view class="card stack stack--xs center">
          <text class="xs muted">应付金额</text>
          <text class="pay-amount">{{ amountText() }}</text>
          <text class="xs muted">{{ deadlineText }}</text>
        </view>

        <text class="sec-title">支付方式</text>
        <view class="list-group" role="radiogroup" aria-label="支付方式">
          <view
            v-for="m in methods"
            :key="m.key"
            class="list-row"
            :class="{ 'is-disabled': !m.available }"
            role="radio"
            :aria-checked="m.key === 'wechat'"
            :aria-disabled="!m.available"
            :tabindex="m.available ? 0 : -1"
            :data-pay="m.key"
            :hover-class="m.available ? 'press-hover' : 'none'"
            :hover-stay-time="80"
            @tap="selectPay(m.key)"
            @keydown="handlePayMethodKeydown($event, m.key)"
            @keyup="handlePayMethodKeyup($event, m.key)"
          >
            <text class="list-row__label">{{ m.label }}</text>
            <text class="list-row__value">{{ m.value }}</text>
            <view class="radio" :class="{ 'is-on': m.key === 'wechat' }" aria-hidden="true" />
          </view>
        </view>

        <text class="sec-title">费用明细</text>
        <view class="list-group" aria-label="费用明细">
          <view v-for="row in feeRows" :key="row.label" class="list-row list-row--static">
            <text class="list-row__label">{{ row.label }}</text>
            <text class="list-row__value num">{{ feeText(row.value) }}</text>
          </view>
          <view class="list-row list-row--static">
            <text class="list-row__label strong">合计</text>
            <text class="list-row__value num strong">{{ feeText(feeTotal) }}</text>
          </view>
        </view>

        <text class="xs muted">点击「确认支付」即表示同意《心飞到家服务协议》与《退款规则》；当前为模拟支付，不产生真实扣款。</text>
      </template>
    </view>

    <!-- 底部支付栏：支付类 fixed 常驻（09 §1.4.22），自带底部安全区 -->
    <view class="submit-bar submit-bar--fixed">
      <view
        class="btn"
        :class="phase === 'error' ? 'btn--quiet' : 'btn--primary'"
        role="button"
        :tabindex="phase === 'ready' || phase === 'error' ? 0 : -1"
        :aria-disabled="phase !== 'ready' && phase !== 'error'"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="handleSubmit"
        @keydown="handleSubmitKeydown"
        @keyup="handleSubmitKeyup"
      >
        <text>{{ phase === 'loading' ? '加载支付信息…' : phase === 'error' ? '重新加载' : phase === 'paying' ? '支付中…' : phase === 'unavailable' ? '订单不可支付' : submitText() }}</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 共享类（.card/.stack/.stack--xs/.page-body/.sec-title/.list-group/.list-row/
 * .radio/.pay-amount/.submit-bar/.xs/.muted/.strong/.num/.center）已迁至 src/style/app-shell.scss。 */
.list-row.is-disabled {
  opacity: 0.6;
  cursor: default;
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

.list-row:not(.is-disabled):active {
  background-color: var(--color-paper-2);
}
</style>
