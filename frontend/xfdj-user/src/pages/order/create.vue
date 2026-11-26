<script lang="ts" setup>
/**
 * 预约下单页（确认订单）· 编排层。
 * 数据/试算/提交见 ./_components/use-order-create.ts，各区块见同目录组件。
 * 页面只保留入参编排、跨区块事件转发与返回。样式全部下沉到组件，本页无 scoped 样式。
 */
import { onLoad } from '@dcloudio/uni-app'
import AppointCard from './_components/appoint-card.vue'
import ContactCard from './_components/contact-card.vue'
import CostCard from './_components/cost-card.vue'
import CouponCard from './_components/coupon-card.vue'
import CreateStepper from './_components/create-stepper.vue'
import FlowPayBar from './_components/flow-pay-bar.vue'
import PromiseCard from './_components/promise-card.vue'
import RemarkCard from './_components/remark-card.vue'
import ServiceCard from './_components/service-card.vue'
import { useOrderCreate } from './_components/use-order-create'

defineOptions({ name: 'OrderCreate' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '确认订单',
  },
})

const {
  activeDate,
  agreed,
  canSubmit,
  contactInfo,
  costItems,
  days,
  handlePick,
  handleSubmit,
  handleToggleAgree,
  payAmount,
  prepare,
  say,
  scheduleLoading,
  selectedSlot,
  serviceCover,
  serviceInfo,
  slots,
  timeInfo,
  toastRef,
  userRemark,
} = useOrderCreate()

function handleBack() {
  uni.navigateBack()
}

function handleModify(tip: string) {
  say(tip)
}

function onRemark(v: string) {
  userRemark.value = v
}

function onDate(d: string) {
  activeDate.value = d
}

onLoad((options) => {
  const result = prepare((options ?? {}) as Record<string, string | undefined>)
  if (result.abort) {
    uni.showToast({ title: '请先选择服务项目或技师', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 1000)
    return
  }
  if (result.redirect)
    uni.redirectTo({ url: result.redirect })
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">确认订单</text>

    <app-page-head title="确认订单" mode="bar" @back="handleBack" />

    <create-stepper />

    <service-card
      class="rise"
      :cover="serviceCover"
      :name="serviceInfo.name"
      :meta="serviceInfo.meta"
      :tech="serviceInfo.tech"
      :duration="serviceInfo.duration"
    />

    <contact-card
      class="rise rise--d1"
      :phone="contactInfo.phone"
      :address="contactInfo.address"
      :name="contactInfo.name"
      @modify="handleModify"
    />

    <appoint-card
      class="rise rise--d2"
      :date="timeInfo.date"
      :time="timeInfo.time"
      :days="days"
      :slots="slots"
      :loading="scheduleLoading"
      :active-date="activeDate"
      :selected-start="selectedSlot?.start ?? ''"
      @pick="handlePick"
      @update:active-date="onDate"
    />

    <remark-card class="rise rise--d3" :model-value="userRemark" @update:model-value="onRemark" />

    <coupon-card class="rise rise--d4" @hit="handleModify" />

    <cost-card class="rise rise--d5" :items="costItems" :pay-amount="payAmount" />

    <promise-card class="rise rise--d6" :agreed="agreed" @toggle="handleToggleAgree" />

    <flow-pay-bar class="rise" :pay-amount="payAmount" :disabled="!canSubmit" @pay="handleSubmit" />

    <app-toast ref="toastRef" />
  </view>
</template>

