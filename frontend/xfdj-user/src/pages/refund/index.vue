<script lang="ts" setup>
/**
 * 心飞到家 · C 端退款申请与金额试算页
 * 1:1 复刻 docs/prototypes/c-refund.html
 * 结构：关联订单摘要 → 预计可退试算（四档比例）→ 审批分级四档 → 退款原因（单选）→ 举证上传（选填）→ 提交
 * 数据：原型示例数据；比例口径 07 refund_rule 表 TIER_1-4（距服务时长分档，运营后台可热更新）
 */
import { ref } from 'vue'

defineOptions({ name: 'RefundIndexPage' })

definePage({
  style: {
    // 自绘页头（page-head），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '申请退款',
  },
})

/* ============ 退款原因单选 ============ */
interface IReason {
  label: string
  tip: string
}

const REASONS: IReason[] = [
  { label: '服务时长不足', tip: '退款原因单选：服务时长不足（14 sys_dict.refund_reason id90）' },
  { label: '技师未按约定时间到达', tip: '退款原因单选：技师未按约定时间到达（id91）' },
  { label: '技师服务态度差', tip: '退款原因单选：技师服务态度差（id92）' },
  { label: '服务效果不满意', tip: '退款原因单选：服务效果不满意（id93）' },
  { label: '技师推销/过度营销', tip: '退款原因单选：技师推销/过度营销（id94）' },
  { label: '技师多收费', tip: '退款原因单选：技师多收费（id95）' },
  { label: '技师人身/财产安全隐患', tip: '退款原因单选：技师人身/财产安全隐患（id96）' },
  { label: '更换技师', tip: '退款原因单选：更换技师（id97）' },
  { label: '其他（文字说明）', tip: '退款原因单选：其他（文字说明，id98）' },
]

const reasonIndex = ref(-1)

/* ============ 轻提示 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  say('返回订单详情')
}

function handleReason(item: IReason) {
  reasonIndex.value = REASONS.indexOf(item)
  say(`已选原因：${item.label}`)
}

function handleUpload() {
  say('图片上传（演示流程）')
}

function handleCancel() {
  say('返回订单详情')
}

function handleSubmit() {
  if (reasonIndex.value < 0) {
    say('请先选择退款原因')
    return
  }
  say('退款申请已提交，预计退款 ¥180.80，按自动审批即时处理')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">申请退款</text>

    <app-page-head title="申请退款" @back="handleBack" />

    <!-- 订单摘要 -->
    <section class="section section--panel" aria-label="关联订单">
      <view class="sec-label">
        关联订单
      </view>
      <view class="summary-top">
        <view class="summary-cover">
          <image class="summary-cover__img" src="/static/proto/deals/deal-tuina.jpg" mode="aspectFill" />
        </view>
        <view class="summary-body">
          <text class="summary-name">中式推拿 · 90 分钟</text>
          <text class="summary-sub">预约 10-27 14:30 · XF202610260001</text>
        </view>
        <text class="summary-price">¥218</text>
      </view>
      <view class="summary-rows">
        <view class="summary-row">
          距服务开始<text class="summary-row__val">18 小时</text>
        </view>
        <view class="summary-row">
          下单实付<text class="summary-row__val">¥226（含出行费）</text>
        </view>
      </view>
    </section>

    <!-- 预计可退试算 -->
    <section class="section section--panel" aria-label="预计可退试算">
      <view class="sec-label">
        预计可退<text class="sec-hint">实时试算</text>
      </view>
      <view class="refund-amount">
        <text class="refund-amount__num"><text class="refund-amount__unit">¥</text>180.80</text>
        <view class="refund-badges">
          <text class="tier-badge">退 80% · 距服务 12-24h 档</text>
          <text class="tier-badge tier-badge--audit">≤¥200 · 自动审批</text>
        </view>
      </view>
      <view class="refund-detail">
        <view class="fee-line">
          <text>服务费退（80%）</text><text class="b">¥174.40</text>
        </view>
        <view class="fee-line">
          <text>出行费退（同比例 80%）</text><text class="b">¥6.40</text>
        </view>
        <view class="fee-line is-total">
          <text>预计可退</text><text class="b">¥180.80</text>
        </view>
      </view>
      <view class="refund-note">
        <image class="icon" src="/static/proto/icons/i-complaint-ink2.svg" mode="aspectFit" />
        退款比例按距服务时长分档，运营后台可热更新；出行费同比例退，试算金额均为示例数据。
      </view>
    </section>

    <!-- 审批分级四档 -->
    <section class="section section--panel" aria-label="审批分级">
      <view class="sec-label">
        审批分级<text class="sec-hint">按退款金额</text>
      </view>
      <view class="tier-list">
        <view class="tier-item is-now">
          <text class="tier-item__range">≤ ¥200</text>
          <text class="tier-item__level">自动审批 · level=0</text>
          <text class="tier-item__time">即时</text>
        </view>
        <view class="tier-item">
          <text class="tier-item__range">¥200.01 - ¥1000</text>
          <text class="tier-item__level">L1 主管 · level=1</text>
          <text class="tier-item__time">2h 内</text>
        </view>
        <view class="tier-item">
          <text class="tier-item__range">¥1000.01 - ¥4999.99</text>
          <text class="tier-item__level">L2 经理 · level=2</text>
          <text class="tier-item__time">8h 内</text>
        </view>
        <view class="tier-item">
          <text class="tier-item__range">≥ ¥5000</text>
          <text class="tier-item__level">运营主管 · level=3</text>
          <text class="tier-item__time">24h 内</text>
        </view>
      </view>
    </section>

    <!-- 退款原因 -->
    <section class="section section--panel" aria-label="退款原因">
      <view class="sec-label">
        退款原因<text class="req">*</text>
      </view>
      <view class="reason-grid">
        <view
          v-for="(item, index) in REASONS"
          :key="item.label"
          class="chip"
          :aria-pressed="reasonIndex === index"
          @tap="handleReason(item)"
          hover-class="press-hover"
          hover-stay-time="80"
        >
          {{ item.label }}
        </view>
      </view>
    </section>

    <!-- 举证上传（选填） -->
    <section class="section section--panel" aria-label="举证上传">
      <view class="sec-label">
        举证上传<text class="sec-hint">选填 · 最多 9 张</text>
      </view>
      <view class="upload-grid">
        <view class="upload-tile upload-tile--add" aria-label="上传举证图片（JPG/PNG，单张 ≤10MB）" @tap="handleUpload" hover-class="press-hover" hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-plus-accent.svg" mode="aspectFit" />
        </view>
      </view>
    </section>

    <!-- 提交区 -->
    <view class="submit-bar">
      <view class="btn btn--quiet" @tap="handleCancel" hover-class="press-hover" hover-stay-time="80">
        再想想
      </view>
      <view class="btn btn--primary" @tap="handleSubmit" hover-class="press-hover" hover-stay-time="80">
        提交申请
      </view>
    </view>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-refund.html <style>（页面私有组件）
 * 颜色/间距/圆角走令牌；摘要图 52、范围列 116、提示图标 14 等固定尺寸按原型字面值。 */

/* 共享层顺序缺陷：.section（style/app-shell.scss:1090）在 .section--panel（:210）之后，
 * 同优先级下 .section 的 padding-inline: --page-gutter(12) 覆盖 .section--panel 简写的 16；
 * 原型 app.css 中 .section--panel 定义在后（379/380 行），内容为 16。此处按原型口径补回。 */
.section--panel {
  padding-inline: var(--space-md);
}

/* ============ 订单摘要 ============ */
.summary-top {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.summary-cover {
  position: relative;
  flex: none;
  width: 52px;
  height: 52px;
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.summary-cover__img {
  display: block;
  width: 100%;
  height: 100%;
}

.summary-body {
  flex: 1;
  min-width: 0;
}

/* 原型为 <p> 块级；vue <text> 默认 inline，需显式块级化 */
.summary-name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.summary-sub {
  display: block;
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.summary-price {
  flex: none;
  font-family: var(--font-num);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-alert);
}

.summary-rows {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-rule);
}

.summary-row {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.summary-row__val {
  margin-left: auto;
  font-weight: 600;
  color: var(--color-ink);
}

/* ============ 预计可退试算 ============ */
.refund-amount {
  display: flex;
  align-items: baseline;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.refund-amount__num {
  font-family: var(--font-num);
  font-size: var(--text-display-xl);
  font-weight: 800;
  line-height: 1;
  color: var(--color-alert);
}

.refund-amount__unit {
  font-size: var(--text-xl);
}

.refund-badges {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-2xs);
}

.tier-badge {
  padding: var(--space-3xs) var(--space-sm);
  font-size: var(--text-xs);
  font-weight: 600;
  background: var(--color-warn-soft);
  border-radius: var(--radius-xs);
  color: var(--color-warn-text);
}

.tier-badge--audit {
  background: var(--color-success-soft);
  color: var(--color-success-text);
}

.refund-detail {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-md);
}

.refund-note {
  display: inline-flex;
  align-items: flex-start;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
  padding: var(--space-2xs) var(--space-sm);
  font-size: var(--text-xs);
  background: var(--color-accent-soft-2);
  border-radius: var(--radius-xs);
  color: var(--color-accent-ink);
}

.refund-note .icon {
  flex: none;
  width: 14px;
  height: 14px;
  margin-top: var(--space-3xs);
}

/* ============ 审批分级四档 ============ */
.tier-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
}

.tier-item {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-2xs) var(--space-sm);
  border: 1px solid var(--color-rule);
  border-radius: var(--radius-xs);
}

.tier-item.is-now {
  background: var(--color-accent-soft);
  border-color: var(--color-accent-deep);
}

.tier-item__range {
  flex: none;
  width: 116px;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}

.tier-item__level {
  flex: 1;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.tier-item__time {
  flex: none;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.tier-item.is-now .tier-item__level {
  font-weight: 600;
  color: var(--color-accent-ink);
}

/* ============ 退款原因 ============ */
.reason-grid {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：订单摘要 / 试算 / 审批 / 原因 / 上传加载即错峰轻升（仅一次）。
 * 点按反馈：原因 chip、上传入口、按钮按下微缩，过渡走令牌。 */
@keyframes rf-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > .section--panel {
  animation: rf-rise var(--dur-long) var(--ease-out) both;
}

.app > .section--panel:nth-of-type(1) {
  animation-delay: 0ms;
}
.app > .section--panel:nth-of-type(2) {
  animation-delay: 60ms;
}
.app > .section--panel:nth-of-type(3) {
  animation-delay: 120ms;
}
.app > .section--panel:nth-of-type(4) {
  animation-delay: 180ms;
}
.app > .section--panel:nth-of-type(5) {
  animation-delay: 240ms;
}

.chip {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    border-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}

.upload-tile--add {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.95);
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
