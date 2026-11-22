<script lang="ts" setup>
/**
 * 心飞到家 · G9 用户验收双确认页
 * 1:1 复刻 docs/prototypes/c-confirm.html
 * 结构：顶栏「服务验收」→ 状态横幅 + 订单/技师信息卡 + 安全与服务 + 阶段面板 + 验收时间轴 → 底部双签栏
 * 状态机：stage 0 = 状态 6 待确认 / 1 = 状态 6a 验收中 / 2 = 状态 7 已通过（25 §2.1，24h 超时默认通过）
 * 数据：M1 先用原型示例数据，后续接 08 confirm-start / confirm-end
 */
import { computed, ref } from 'vue'

defineOptions({ name: 'ConfirmIndexPage' })

definePage({
  style: {
    // 自绘 page-head（head-back + head-title），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '服务验收',
  },
})

/** 验收阶段：0 待确认 / 1 验收中 / 2 已通过 */
const stage = ref<0 | 1 | 2>(0)

const bannerClass = computed(() => {
  if (stage.value === 1)
    return 'banner is-doing'
  if (stage.value === 2)
    return 'banner is-done'
  return 'banner'
})

const bannerTitle = computed(() => {
  if (stage.value === 1)
    return '验收进行中'
  if (stage.value === 2)
    return '验收已通过'
  return '待您确认验收'
})

const bannerDesc = computed(() => {
  if (stage.value === 1)
    return '您已发起验收，请完成服务验收（确认服务结束）'
  if (stage.value === 2)
    return '订单已完成，进入后续结算与评价流程'
  return '技师已完成服务，请点击下方按钮开始验收'
})

const flowRow2Active = computed(() => stage.value >= 1)

const tlStartClass = computed(() => (stage.value >= 1 ? 'step-track__item is-done' : 'step-track__item is-todo'))
const tlStartTime = computed(() => (stage.value >= 1 ? '16:18 · 用户发起验收（confirm-start）' : '待发起'))
const tlEndClass = computed(() => (stage.value === 2 ? 'step-track__item is-done' : 'step-track__item is-todo'))
const tlEndTime = computed(() => (stage.value === 2 ? '16:20 · 用户确认通过（confirm-end）' : '超时将默认通过'))

const barMainText = computed(() => {
  if (stage.value === 1)
    return '确认服务结束'
  if (stage.value === 2)
    return '验收完成'
  return '确认服务开始'
})

/* ============ 轻提示 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  say('返回订单详情主状态区')
}

function handleBarMain() {
  if (stage.value === 0) {
    stage.value = 1
    say('已确认服务开始（confirm-start）：状态 6 → 6a')
  }
  else if (stage.value === 1) {
    stage.value = 2
    say('已确认服务结束（confirm-end）：状态 6a → 7，验收通过')
  }
}

function handleSafeOrder() {
  say('提交安全工单并短信通知紧急联系人，不直接触发一键报警')
}

function handleShare() {
  say('向默认紧急联系人分享行程与实时位置')
}

function handleComplaint() {
  say('不满意走售后工单，订单不进入分账（不触发 7→8）')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">服务验收</text>

    <!-- 顶栏：返回 + 标题 -->
    <app-page-head title="服务验收" @back="handleBack" />

    <view class="confirm-body">
      <!-- 状态横幅 -->
      <section class="banner" :class="bannerClass" aria-live="polite">
        <text class="banner__dot" aria-hidden="true" />
        <view class="banner__body">
          <text class="banner__title">{{ bannerTitle }}</text>
          <text class="banner__desc">{{ bannerDesc }}</text>
          <view class="banner__timeout">
            <image class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
            24h 内未完成验收将自动视为通过
          </view>
        </view>
      </section>

      <!-- 订单与技师信息卡 -->
      <section class="info-card">
        <view class="info-card__top">
          <text class="info-card__cover">
            <image class="info-card__img" src="/static/proto/deals/deal-tuina.jpg" mode="aspectFill" />
          </text>
          <!-- 注：原型此容器为无类名 <div>，作 flex 项按 max-content 收缩（宽 133.4），
               不补 flex:1；.info-card__tech 用 <view> 而非 <text>，否则 uni-text 内层
               <span> 会把 flex 子项包成一块，gap 失效（实测差 4px）。 -->
          <view>
            <text class="info-card__name">中式推拿 · 90min</text>
            <view class="info-card__tech">
              <text class="avatar avatar--sm">张</text>技师 张小芳 · 4.9 分
            </view>
          </view>
          <text class="tag tag--ok">状态 6 · 待用户确认</text>
        </view>
        <view class="info-card__meta">
          <view class="meta-row">
            <text class="meta-label">订单号</text><text class="meta-val num">XF202611150086</text>
          </view>
          <view class="meta-row">
            <text class="meta-label">项目费</text><text class="meta-val is-num">¥218</text>
          </view>
          <view class="meta-row">
            <text class="meta-label">实际服务</text><text class="meta-val num">14:40 - 16:10</text>
          </view>
        </view>
      </section>

      <!-- 安全与服务 -->
      <section class="safe-card">
        <view class="safe-card__title">
          <image class="icon" src="/static/proto/icons/i-guarantee-insurance-muted.svg" mode="aspectFit" />
          安全与服务
        </view>
        <text class="safe-card__desc">状态 6 报警走客服/安全工单分流，短信同步通知紧急联系人</text>
        <view class="safe-actions">
          <view class="btn" @tap="handleSafeOrder">
            安全工单
          </view>
          <view class="btn" @tap="handleShare">
            行程分享
          </view>
        </view>
      </section>

      <!-- 阶段一：待发起验收（状态 6 · confirm_status=0） -->
      <section v-show="stage === 0" id="stageStart" class="stage">
        <text class="stage__label">服务完成确认 · 双确认</text>
        <text class="stage__desc">订单状态机：状态 6 →（确认服务开始）→ 6a →（确认服务结束）→ 7</text>
        <view class="stage__flow">
          <view class="flow-row is-active">
            <text class="flow-step">1</text>
            <text>确认服务开始（confirm-start，6 → 6a）</text>
          </view>
          <view class="flow-row" :class="{ 'is-active': flowRow2Active }">
            <text class="flow-step">2</text>
            <text>确认服务结束（confirm-end，6a → 7）</text>
            <text class="flow-arrow">›</text>
          </view>
        </view>
      </section>

      <!-- 阶段二：验收中（状态 6a · confirm_status=1） -->
      <section v-show="stage === 1" id="stageDoing" class="stage">
        <text class="stage__label">您已发起验收，请完成服务验收</text>
        <text class="stage__desc">确认服务结束时一并提交评价（confirm-end，6a→7），订单进入状态 7 完成；评价字段对齐 08 §2.8（overallRating / skillRating / serviceRating / punctualRating）</text>
        <view class="eval-rows">
          <view class="eval-row">
            <text class="eval-row__label">总体评价</text>
            <view class="stars" aria-label="总体五星">
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
            </view>
          </view>
          <view class="eval-row">
            <text class="eval-row__label">技能评价</text>
            <view class="stars" aria-label="技能五星">
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
            </view>
          </view>
          <view class="eval-row">
            <text class="eval-row__label">服务评价</text>
            <view class="stars" aria-label="服务五星">
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
            </view>
          </view>
          <view class="eval-row">
            <text class="eval-row__label">准时评价</text>
            <view class="stars" aria-label="准时五星">
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
            </view>
          </view>
        </view>
        <view class="stage__timeout">
          <image class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
          剩 22:41:07 超时自动通过
        </view>
      </section>

      <!-- 阶段三：验收完成（状态 7） -->
      <section v-show="stage === 2" id="stageDone" class="stage stage--done">
        <text class="tick" aria-hidden="true">
          <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
        </text>
        <text class="stage-done__text">验收已通过，订单已完成</text>
        <text class="muted">confirm_type：用户确认 · 状态 6a → 7</text>
      </section>

      <!-- 验收状态时间轴 -->
      <section class="timeline-card timeline-card--inset">
        <text class="timeline-card__title">验收状态时间轴</text>
        <view class="step-track">
          <view class="step-track__item is-done">
            <text class="step-track__dot" aria-hidden="true">
              <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
            </text>
            <view class="step-track__body">
              <text class="step-track__title">完成服务</text>
              <text class="step-track__time">16:10 · 技师提交服务完成</text>
            </view>
          </view>
          <view :class="tlStartClass">
            <text class="step-track__dot" aria-hidden="true">
              <image class="icon" src="/static/proto/icons/i-dot.svg" mode="aspectFit" />
            </text>
            <view class="step-track__body">
              <text class="step-track__title">发起验收</text>
              <text class="step-track__time">{{ tlStartTime }}</text>
            </view>
          </view>
          <view :class="tlEndClass">
            <text class="step-track__dot" aria-hidden="true">
              <image class="icon" src="/static/proto/icons/i-dot.svg" mode="aspectFit" />
            </text>
            <view class="step-track__body">
              <text class="step-track__title">确认通过</text>
              <text class="step-track__time">{{ tlEndTime }}</text>
            </view>
          </view>
        </view>
      </section>
    </view>

    <!-- 流内确认栏：双签按钮 -->
    <view class="action-bar">
      <view class="btn btn--primary" @tap="handleBarMain">
        {{ barMainText }}
      </view>
      <view class="btn btn--ghost" @tap="handleComplaint">
        我不满意，我要投诉
      </view>
    </view>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-confirm.html <style>（页面私有组件）+ app.css 同名规则
 * 颜色/间距/圆角走令牌；组件固定尺寸（圆点 10、封面 56、tick 56 等）按原型字面值。 */

/* ============ 页面主体 ============ */
.confirm-body {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--page-gutter) 0;
}

/* ============ 状态横幅 ============ */
.banner {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md);
  background: var(--color-accent-soft);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
}

.banner__dot {
  flex: none;
  width: 10px;
  height: 10px;
  margin-top: var(--space-2xs);
  background: var(--color-accent);
  border-radius: 50%;
  box-shadow: 0 0 0 4px color-mix(in oklab, var(--color-accent) 22%, transparent);
}

.banner.is-doing .banner__dot {
  background: var(--color-accent-mid);
  box-shadow: 0 0 0 4px color-mix(in oklab, var(--color-accent-mid) 55%, transparent);
}

.banner.is-done {
  background: var(--color-success-soft);
}

.banner.is-done .banner__dot {
  background: var(--color-accent);
}

/* 注：原型 .banner__body 无自定义规则，作为 flex 项按 max-content 收缩（宽 247），
 * 此处不补 flex:1，保持 1:1。 */

.banner__title {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.banner__desc {
  display: block;
  margin-top: var(--space-3xs);
  font-size: var(--text-sm);
  line-height: 1.5;
  color: var(--color-ink-2);
}

.banner__timeout {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-xs);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-warn-text);
}

.banner__timeout .icon {
  width: 13px;
  height: 13px;
}

/* ============ 订单与技师信息卡 ============ */
.info-card {
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.info-card__top {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.info-card__cover {
  flex: none;
  width: 56px;
  height: 56px;
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.info-card__img {
  display: block;
  width: 100%;
  height: 100%;
}

/* 原型 .info-card__name 是 <p>（块级，宽度撑满容器）；<text> 默认 inline 会收缩到
 * 文字宽（119.6 vs 133.4），需显式 block（口径同 order/detail.vue 的标题修正）。 */
.info-card__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.info-card__tech {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.info-card__tech .avatar--sm {
  width: 18px;
  height: 18px;
  font-size: var(--text-2xs);
}

.info-card__top .tag {
  margin-left: auto;
}

.info-card__meta {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-rule);
}

/* ============ 安全与服务卡 ============ */
.safe-card {
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.safe-card__title {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.safe-card__title .icon {
  width: 17px;
  height: 17px;
  color: var(--color-accent-ink);
}

.safe-card__desc {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  line-height: 1.5;
  color: var(--color-muted);
}

.safe-actions {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.safe-actions .btn {
  flex: 1;
  min-width: 0;
}

/* ============ 阶段面板 ============ */
.stage {
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.stage__label {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.stage__desc {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  line-height: 1.5;
  color: var(--color-muted);
}

.stage__flow {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
}

.flow-row {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.flow-row .flow-step {
  display: inline-grid;
  flex: none;
  place-items: center;
  width: var(--icon-md);
  height: var(--icon-md);
  background: var(--color-accent-soft);
  border-radius: var(--radius-pill);
  color: var(--color-accent-ink);
  font-size: var(--text-2xs);
  font-weight: 700;
}

.flow-row .flow-arrow {
  color: var(--color-muted);
}

.flow-row.is-active .flow-step {
  background: var(--color-accent);
  color: var(--color-on-accent);
}

.flow-row.is-active {
  font-weight: 600;
  color: var(--color-ink);
}

/* 原型 .step-track__title / __time 是 <p> 块级；vue <text> 默认 inline，需显式块级化
 * （口径同 pages/order/detail.vue） */
.step-track__title,
.step-track__time {
  display: block;
}

/* 原型 .timeline-card__title 是 <p> 块级 */
.timeline-card__title {
  display: block;
}

/* ============ 验收中：评价摘要 ============ */
.eval-rows {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.eval-row {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}

.eval-row__label {
  flex: none;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.stage__timeout {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-warn-text);
}

.stage__timeout .icon {
  width: 13px;
  height: 13px;
}

/* ============ 验收完成态 ============
 * 注：原型 .stage--done 基类即 display:none，JS 移除 hidden 后仍不显示（实测确认），
 * 此处逐字保留该口径；v-show 只切换内联 display，不改变这一结果。 */
.stage--done {
  display: none;
  flex-direction: column;
  align-items: center;
  gap: var(--space-xs);
  text-align: center;
}

.stage--done .tick {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  background: var(--color-accent-soft);
  border-radius: 50%;
  color: var(--color-accent-ink);
  animation: tickPop 420ms cubic-bezier(0.16, 1, 0.3, 1);
}

.stage--done .tick .icon {
  width: 28px;
  height: 28px;
}

.stage-done__text {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

/* 原型 .stage--done p 为块级；vue <text> 默认 inline，需显式块级化 */
.stage--done .muted {
  display: block;
  font-size: var(--text-xs);
  font-weight: 400;
}

@keyframes tickPop {
  0% {
    transform: scale(0.6);
    opacity: 0;
  }
  60% {
    transform: scale(1.06);
    opacity: 1;
  }
  100% {
    transform: scale(1);
  }
}

@media (prefers-reduced-motion: reduce) {
  .stage--done .tick {
    animation: none;
  }
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：履约确认各区块加载即错峰轻升（仅一次）。
 * 点按反馈：安全操作、底部按钮按下微缩，过渡走令牌。 */
@keyframes cf-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > section {
  animation: cf-rise var(--dur-long) var(--ease-out) both;
}

.app > section:nth-of-type(1) {
  animation-delay: 0ms;
}
.app > section:nth-of-type(2) {
  animation-delay: 60ms;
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

@media (prefers-reduced-motion: reduce) {
  .app > section {
    animation: none;
  }
}
</style>
