<script lang="ts" setup>
/**
 * 心飞到家 · C 端支付结果页
 * 1:1 复刻 docs/prototypes/c-pay-result.html
 * 结构：返回顶栏 → 结果图标盘 + 实付金额 + 支付信息明细 → 底部双按钮
 * 数据：优先 08 §2.5 订单详情 + §2.6 支付状态（有 orderNo 时用真实值），否则回退原型示例
 */
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getOrderDetail, getPayStatus } from '@/api/order'
import { fenToYuan } from '@/api/service'

defineOptions({ name: 'PayResultPage' })

definePage({
  style: {
    // 自绘 page-head（head-back + head-title），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '支付结果',
  },
})

interface IPayInfo {
  label: string
  value: string
  num?: boolean
}

/** 示例支付信息（无 orderNo / 接口无数据时回退，保持原型观感） */
const fallbackInfo: IPayInfo[] = [
  { label: '订单号', value: 'XF202611170008', num: true },
  { label: '支付方式', value: '微信支付' },
  { label: '支付时间', value: '2026-11-17 14:43:21', num: true },
  { label: '预约上门', value: '11-17 16:30', num: true },
]

const orderNo = ref('')
const payAmount = ref('')
const payTime = ref('')
const appointTime = ref('')
const payStatus = ref<'UNPAID' | 'PAID' | ''>('')

/** 预约时间展示：2026-11-17 16:30:00 → 11-17 16:30 */
function shortAppoint(iso: string): string {
  return iso.length >= 16 ? iso.slice(5, 16) : iso
}

const PAY_INFO = computed<IPayInfo[]>(() => {
  if (!orderNo.value)
    return fallbackInfo
  return [
    { label: '订单号', value: orderNo.value, num: true },
    // 原型为「微信支付」；08 订单详情无支付方式字段，保留占位
    { label: '支付方式', value: '微信支付' },
    { label: '支付时间', value: payTime.value || '—', num: true },
    { label: '预约上门', value: shortAppoint(appointTime.value || '—'), num: true },
  ]
})

const resultTitle = computed(() => (payStatus.value === 'UNPAID' ? '待支付' : '支付成功'))

onLoad(async (options) => {
  const no = options?.orderNo
  if (!no)
    return
  orderNo.value = no
  try {
    const [detail, status] = await Promise.allSettled([getOrderDetail(no), getPayStatus(no)])
    if (detail.status === 'fulfilled') {
      payAmount.value = detail.value.payAmount
      appointTime.value = detail.value.appointTime
    }
    if (status.status === 'fulfilled') {
      payStatus.value = status.value.payStatus
      payTime.value = status.value.payTime || ''
    }
  }
  catch (e) {
    console.error('加载支付结果失败:', e)
  }
})

/* ============ 轻提示 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  say('返回上一页')
}

function goHome() {
  uni.navigateTo({ url: '/pages/index/index' })
}

function goOrder() {
  uni.navigateTo({ url: '/pages/order/detail' })
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">支付结果</text>

    <!-- 顶栏：返回 + 标题 -->
    <app-page-head title="支付结果" @back="handleBack" />

    <!-- 结果区 -->
    <view class="result" role="status">
      <view class="result__icon" aria-hidden="true">
        <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
      </view>
      <text class="result__title">{{ resultTitle }}</text>
      <text class="result__desc">订单已提交，技师将在 30 分钟内接单；接单结果以消息通知为准。</text>
    </view>

    <!-- 支付信息 -->
    <section class="page-body page-body--flush page-body--tight" aria-label="支付信息">
      <view class="card stack stack--xs center">
        <text class="xs muted">实付金额</text>
        <text class="pay-amount">¥{{ payAmount ? Number(fenToYuan(payAmount)).toFixed(2) : '226.00' }}</text>
      </view>

      <text class="sec-title">支付信息</text>
      <view class="list-group" aria-label="支付信息明细">
        <view v-for="row in PAY_INFO" :key="row.label" class="list-row list-row--static">
          <text class="list-row__label">{{ row.label }}</text>
          <text class="list-row__value" :class="{ num: row.num }">{{ row.value }}</text>
        </view>
      </view>

      <text class="xs muted">若需退款，款项将原路退回，1–3 个工作日到账；可在订单详情发起退款。</text>
    </section>

    <!-- 底部操作 -->
    <view class="submit-bar">
      <view class="btn btn--quiet" @tap="goHome" hover-class="press-hover" hover-stay-time="80">
        返回首页
      </view>
      <view class="btn btn--primary" @tap="goOrder" hover-class="press-hover" hover-stay-time="80">
        查看订单
      </view>
    </view>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 原型 .result__title 是 h2，走 app.css:7 的 --leading-tight + --tracking-display；
 * vue 用 <text> 拿不到元素选择器，需显式对齐（口径同 me/me.vue）。 */
.result__title {
  line-height: var(--leading-tight);
  letter-spacing: var(--tracking-display);
}

/* base.css:12 `svg { display: block }`：原型图标块级，网格容器里精确居中；
 * vue 的 <image> 为 inline，行盒按 1.6 倍行高撑高，图标比原型高 3px。 */
.result__icon .icon {
  display: block;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：支付结果图标与主体加载即错峰浮现（仅一次，结果页 hero 入场）。
 * 点按反馈：底部按钮按下微缩，过渡走令牌。 */
@keyframes pr-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-md)) scale(0.96);
  }

  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.result__icon {
  animation: pr-rise var(--dur-long) var(--ease-out) both;
}

.result__title,
.result__sub,
.submit-bar {
  animation: pr-rise var(--dur-long) var(--ease-out) both;
}

.result__title {
  animation-delay: 60ms;
}
.result__sub {
  animation-delay: 120ms;
}
.submit-bar {
  animation-delay: 180ms;
}

.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
  }

  &--primary:active {
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
