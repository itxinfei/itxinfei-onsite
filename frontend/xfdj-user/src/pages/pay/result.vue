<script lang="ts" setup>
/**
 * 心飞到家 · C 端支付结果页
 * 1:1 复刻 docs/prototypes/c-pay-result.html
 * 结构：返回顶栏 → 结果图标盘 + 实付金额 + 支付信息明细 → 底部双按钮
 * 数据：M1 先用原型示例数据（订单 XF202611170008 / 实付 ¥226.00），后续接 08 pay/status
 */
import { ref } from 'vue'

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

/** 支付信息明细（原型 4 行） */
const PAY_INFO: IPayInfo[] = [
  { label: '订单号', value: 'XF202611170008', num: true },
  { label: '支付方式', value: '微信支付' },
  { label: '支付时间', value: '2026-11-17 14:43:21', num: true },
  { label: '预约上门', value: '11-17 16:30', num: true },
]

/* ============ 轻提示 ============ */
const toast = ref({ visible: false, text: '' })
let timer: ReturnType<typeof setTimeout> | undefined

function say(msg: string) {
  toast.value = { visible: true, text: msg }
  clearTimeout(timer)
  timer = setTimeout(() => {
    toast.value.visible = false
  }, 1900)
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
    <header class="page-head">
      <view class="head-row">
        <view class="head-back" aria-label="返回上一页" @tap="handleBack">
          <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
        </view>
        <text class="head-title">支付结果</text>
      </view>
    </header>

    <!-- 结果区 -->
    <view class="result" role="status">
      <text class="result__icon" aria-hidden="true">
        <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
      </text>
      <text class="result__title">支付成功</text>
      <text class="result__desc">订单已提交，技师将在 30 分钟内接单；接单结果以消息通知为准。</text>
    </view>

    <!-- 支付信息 -->
    <section class="page-body page-body--flush page-body--tight" aria-label="支付信息">
      <view class="card center stack stack--xs">
        <text class="xs muted">实付金额</text>
        <text class="pay-amount">¥226.00</text>
      </view>

      <text class="sec-title">支付信息</text>
      <view class="list-group" aria-label="支付信息明细">
        <view v-for="row in PAY_INFO" :key="row.label" class="list-row list-row--static">
          <text class="list-row__label">{{ row.label }}</text>
          <text class="list-row__value" :class="{ num: row.num }">{{ row.value }}</text>
        </view>
      </view>

      <text class="xs muted">若需退款，款项将原路退回，1–3 个工作日到账；可在订单详情发起退款（08 refund-apply）。</text>
    </section>

    <!-- 底部操作 -->
    <view class="submit-bar">
      <view class="btn btn--quiet" @tap="goHome">返回首页</view>
      <view class="btn btn--primary" @tap="goOrder">查看订单</view>
    </view>

    <!-- 轻提示 -->
    <view v-if="toast.visible" class="toast is-on">{{ toast.text }}</view>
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
</style>
