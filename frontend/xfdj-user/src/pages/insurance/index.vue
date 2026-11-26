<script lang="ts" setup>
import { ref } from 'vue'
import DemoBadge from '@/components/demo-badge.vue'

defineOptions({ name: 'InsurancePage' })

definePage({
  style: {
    navigationBarTitleText: '保险保单',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端保险保单
 * 1:1 复刻 docs/prototypes/c-insurance.html（结构 / 文案 / 素材）
 * 样式来源：c-insurance.html <style>（仅 body 底色）+ app.css 共享类
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">保险保单</text>
    <app-page-head title="保险保单" />

    <!-- 演示数据角标（56 计划 §5-Q3 甲：M1 无接口，展示原型示例数据） -->
    <view class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">当前展示原型示例数据，后续版本接入真实接口</text>
    </view>

    <view class="page-body" aria-label="保险保单">
      <view class="card stack stack--xs">
        <view class="row row--sm">
          <text class="strong">家政服务责任险</text>
          <text class="tag tag--ok">保障中</text>
        </view>
        <view class="small muted">
          众安在线财产保险股份有限公司
        </view>
        <view class="xs num">
          保单号 PA2026111700088
        </view>
        <view class="rule" />
        <view class="row row--sm">
          <text class="xs muted">保障期</text>
          <text class="small num">11-17 14:00 — 11-18 14:00</text>
        </view>
      </view>

      <text class="sec-title">保障详情</text>
      <view class="list-group" aria-label="保障详情">
        <view class="list-row list-row--static">
          <text class="list-row__label">被保险人</text>
          <text class="list-row__value">王**</text>
        </view>
        <view class="list-row list-row--static">
          <text class="list-row__label">保障范围</text>
          <text class="list-row__value">服务期间意外与第三者责任</text>
        </view>
        <view class="list-row list-row--static">
          <text class="list-row__label">保额</text>
          <text class="list-row__value num">¥500,000</text>
        </view>
        <view class="list-row list-row--static">
          <text class="list-row__label">保费</text>
          <text class="list-row__value num">已由商户承担</text>
        </view>
      </view>

      <text class="sec-title">理赔</text>
      <view class="list-group" aria-label="理赔入口">
        <view class="list-row" @tap="say('提交理赔材料，7 个工作日内反馈')" hover-class="press-hover" hover-stay-time="80">
          <text class="list-row__label">申请理赔</text>
          <text class="list-row__value">需在服务结束后 7 日内</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
        <view class="list-row" @tap="say('保单由商户统一投保，个人不可单独修改')" hover-class="press-hover" hover-stay-time="80">
          <text class="list-row__label">保单说明</text>
          <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
        </view>
      </view>

      <text class="xs muted">保单随订单生效，订单取消或退款后同步失效；理赔进度可在客服工单中查询。</text>
    </view>

    <view class="submit-bar">
      <view class="btn btn--quiet" @tap="say('保单 PDF 下载（即将开放）')" hover-class="press-hover" hover-stay-time="80">
        <text>下载保单</text>
      </view>
      <view class="btn btn--primary" @tap="say('提交理赔材料')" hover-class="press-hover" hover-stay-time="80">
        <text>申请理赔</text>
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：保单内容与底部操作加载即错峰轻升（仅一次）。
 * 点按反馈：理赔/说明行、按钮按下微缩，过渡走令牌。 */
@keyframes ins-rise {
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
  animation: ins-rise var(--dur-long) var(--ease-out) both;
}

.submit-bar {
  animation: ins-rise var(--dur-long) var(--ease-out) 90ms both;
}

.list-row {
  transition:
    background-color var(--dur-micro) var(--ease-out),
    transform var(--dur-micro) var(--ease-out);

  &:active {
    background-color: var(--color-paper-2);
    transform: scale(0.99);
  }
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
