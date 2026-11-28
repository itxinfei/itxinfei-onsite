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
import EmptyState from '@/components/empty-state.vue'
import SkeletonList from '@/components/skeleton-list.vue'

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

const orderNo = ref('')
const loading = ref(false)
const loadError = ref(false)
const payAmount = ref('')
const payTime = ref('')
const appointTime = ref('')
const payStatus = ref<'UNPAID' | 'PAID' | ''>('')

/** 预约时间展示：2026-11-17 16:30:00 → 11-17 16:30 */
function shortAppoint(iso: string): string {
  return iso.length >= 16 ? iso.slice(5, 16) : iso
}

const PAY_INFO = computed<IPayInfo[]>(() => [
  { label: '订单号', value: orderNo.value, num: true },
  { label: '支付方式', value: 'Mock 支付' },
  { label: '支付时间', value: payTime.value || '—', num: true },
  { label: '预约上门', value: shortAppoint(appointTime.value || '—'), num: true },
])

const resultTitle = computed(() => {
  if (payStatus.value === 'UNPAID')
    return '待支付'
  return payStatus.value === 'PAID' ? '支付成功' : '支付结果待确认'
})

async function loadResult() {
  if (!orderNo.value || loading.value)
    return
  loading.value = true
  loadError.value = false
  try {
    const [detail, status] = await Promise.allSettled([getOrderDetail(orderNo.value), getPayStatus(orderNo.value)])
    if (detail.status === 'fulfilled') {
      payAmount.value = detail.value.payAmount
      appointTime.value = detail.value.appointTime
    }
    if (status.status === 'fulfilled') {
      payStatus.value = status.value.payStatus
      payTime.value = status.value.payTime || ''
    }
    if (detail.status === 'rejected' || status.status === 'rejected')
      throw new Error('支付结果不完整')
  }
  catch (e) {
    console.error('加载支付结果失败:', e)
    payAmount.value = ''
    payTime.value = ''
    appointTime.value = ''
    payStatus.value = ''
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

onLoad((options) => {
  orderNo.value = options?.orderNo || ''
  loadResult()
})

function goHome() {
  uni.switchTab({
    url: '/pages/index/index',
    fail: () => uni.reLaunch({ url: '/pages/index/index' }),
  })
}

function goOrder() {
  const query = orderNo.value ? `?orderNo=${encodeURIComponent(orderNo.value)}` : ''
  uni.navigateTo({ url: `/pages/order/detail${query}` })
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">支付结果</text>

    <!-- 顶栏：返回 + 标题 -->
    <app-page-head title="支付结果" />

    <EmptyState
      v-if="!orderNo"
      icon="no-result"
      text="缺少订单号"
      subtext="请从订单详情页查看支付结果"
    />
    <SkeletonList v-else-if="loading && !payAmount" :rows="3" :cover="false" />
    <EmptyState
      v-else-if="loadError"
      icon="no-content"
      text="支付结果加载失败"
      subtext="请检查网络后重试"
    >
      <template #action>
        <view class="btn btn--sm btn--quiet" role="button" tabindex="0" @tap="loadResult" @keydown.enter="loadResult" @keyup.space="loadResult">重新加载</view>
      </template>
    </EmptyState>

    <!-- 结果区 -->
    <view v-else class="result" role="status">
      <view class="result__icon" aria-hidden="true">
        <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
      </view>
      <text class="result__title">{{ resultTitle }}</text>
      <text class="result__desc">{{ payStatus === 'UNPAID' ? '订单尚未支付，请前往订单详情完成支付。' : '支付结果以订单记录为准，可在订单详情查看履约进度。' }}</text>
    </view>

    <!-- 支付信息 -->
    <section class="page-body page-body--flush page-body--tight" aria-label="支付信息">
      <view class="card stack stack--xs center">
        <text class="xs muted">实付金额</text>
        <text class="pay-amount">¥{{ payAmount ? Number(fenToYuan(payAmount)).toFixed(2) : '—' }}</text>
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
    <view v-if="orderNo && !loadError && !loading" class="submit-bar">
      <view class="btn btn--quiet" hover-class="press-hover" :hover-stay-time="80" @tap="goHome">
        返回首页
      </view>
      <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="goOrder">
        查看订单
      </view>
    </view>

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

/* 交互口径（hover/active/focus/过渡）已上收 controls.scss，本页只保留私有修饰 */
.btn {
  &--primary:active {
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
