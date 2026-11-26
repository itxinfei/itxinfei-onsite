<script lang="ts" setup>
/**
 * 验收页「验收状态时间轴」：完成服务 → 发起验收 → 确认通过 三点。
 * props：doneTime 完成服务时间文案；startClass/startTime 发起验收态与时间；endClass/endTime 确认通过态与时间。
 * 依赖令牌：全局 .timeline-card--inset / .step-track*（见 app-shell.scss）。
 */
defineOptions({ name: 'ConfirmTimeline' })

defineProps<{
  doneTime: string
  startClass: string
  startTime: string
  endClass: string
  endTime: string
}>()
</script>

<template>
  <section class="timeline-card timeline-card--inset">
    <text class="timeline-card__title">验收状态时间轴</text>
    <view class="step-track">
      <view class="step-track__item is-done">
        <view class="step-track__dot" aria-hidden="true">
          <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
        </view>
        <view class="step-track__body">
          <text class="step-track__title">完成服务</text>
          <text class="step-track__time">{{ doneTime }}</text>
        </view>
      </view>
      <view :class="startClass">
        <view class="step-track__dot" aria-hidden="true">
          <image class="icon" src="/static/proto/icons/i-dot.svg" mode="aspectFit" />
        </view>
        <view class="step-track__body">
          <text class="step-track__title">发起验收</text>
          <text class="step-track__time">{{ startTime }}</text>
        </view>
      </view>
      <view :class="endClass">
        <view class="step-track__dot" aria-hidden="true">
          <image class="icon" src="/static/proto/icons/i-dot.svg" mode="aspectFit" />
        </view>
        <view class="step-track__body">
          <text class="step-track__title">确认通过</text>
          <text class="step-track__time">{{ endTime }}</text>
        </view>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
/* 原型 .timeline-card__title / .step-track__title / __time 是 <p> 块级；
 * vue <text> 默认 inline，需显式块级化（__title/__time 已上收全局，此处只剩卡片标题）。 */
.timeline-card__title {
  display: block;
}
</style>
