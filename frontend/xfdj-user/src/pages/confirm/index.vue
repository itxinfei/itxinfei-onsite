<script lang="ts" setup>
/**
 * 心飞到家 · G9 用户验收双确认页（08 §2.5 confirm-start / confirm-end）
 * 结构：顶栏「服务验收」→ 状态横幅 + 订单/技师信息卡 + 安全与服务 + 阶段面板 + 验收时间轴 → 底部双签栏
 * 三阶段由订单详情真实驱动（25 §2.1，6a 仅为逻辑子态）：
 *   stage 0 = status 6 · confirm_status 0（待用户确认）→ confirm-start（数据库 6→6，仅 confirm_status 0→1）
 *   stage 1 = status 6 · confirm_status 1（用户确认中）→ confirm-end（6→7）
 *   stage 2 = status 7 或 confirm_status 2/3（已通过）
 * 注：confirm-end 入参为空（不含评价 / end_image，O-119 已登记 08 描述差异）；评价走订单详情「去评价」。
 */
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import EmptyState from '@/components/empty-state.vue'
import { confirmEnd, confirmStart, getOrderDetail, getOrderTrack } from '@/api/order'
import type { IOrderDetail, IOrderTrack } from '@/api/types/order'
import { ORDER_STATUS } from '@/api/types/order'
import { formatPrice } from '@/utils'

defineOptions({ name: 'ConfirmIndexPage' })

definePage({
  style: {
    // 自绘 page-head（head-back + head-title），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '服务验收',
  },
})

const orderNo = ref('')
const loading = ref(false)
const loadError = ref(false)
const detail = ref<IOrderDetail | null>(null)
const track = ref<IOrderTrack | null>(null)
// 防重复提交：confirm-start / confirm-end 调用期间锁定（54 报告 U-P1-10）
const submitting = ref(false)

/* ============ 轻提示 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

/** 验收阶段：-1 不在验收流程 / 0 待确认 / 1 验收中 / 2 已通过 */
const stage = computed<-1 | 0 | 1 | 2>(() => {
  const s = detail.value?.status ?? -1
  const c = detail.value?.confirmStatus ?? 0
  if (s === ORDER_STATUS.COMPLETED || c >= 2)
    return 2
  if (s === ORDER_STATUS.PENDING_CONFIRM && c === 1)
    return 1
  if (s === ORDER_STATUS.PENDING_CONFIRM)
    return 0
  return -1
})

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
  if (stage.value === -1)
    return '订单暂不支持验收'
  return '待您确认验收'
})

const bannerDesc = computed(() => {
  if (stage.value === 1)
    return '您已发起验收，请完成服务验收（确认服务结束）'
  if (stage.value === 2)
    return '订单已完成，可进入评价与结算流程'
  if (stage.value === -1)
    return '当前订单状态不在验收流程内，如有疑问请联系客服'
  return '技师已完成服务，请点击下方按钮开始验收'
})

/* ============ 订单 / 技师信息卡 ============ */
const serviceName = computed(() => {
  const d = detail.value
  if (!d)
    return ''
  return d.duration ? `${d.serviceName} · ${d.duration}min` : (d.serviceName || '')
})

const techName = computed(() => track.value?.therapist?.name || '')

const techInitial = computed(() => techName.value.slice(0, 1) || '技')

const tagText = computed(() => {
  if (stage.value === 1)
    return '验收进行中'
  if (stage.value === 2)
    return '验收已通过'
  if (stage.value === -1)
    return detail.value?.statusLabel || '不可验收'
  return '待用户确认'
})

const tagClass = computed(() => {
  if (stage.value === 1 || stage.value === -1)
    return 'tag tag--warn'
  return 'tag tag--ok'
})

const amountText = computed(() => formatPrice(detail.value?.amount, true))

/** 实际服务时段：取履约轨迹「服务开始(3) / 服务结束(4)」事件时间 */
const serviceRange = computed(() => {
  const hm = (t?: string | null) => {
    const m = t?.match(/(\d{2}):(\d{2})/)
    return m ? `${m[1]}:${m[2]}` : ''
  }
  const points = track.value?.tracks ?? []
  const start = hm(points.find(t => t.eventType === 3)?.createdAt)
  const end = hm(points.find(t => t.eventType === 4)?.createdAt)
  if (start && end)
    return `${start} - ${end}`
  if (start)
    return `${start} 起`
  return '—'
})

/* ============ 阶段面板 / 时间轴 ============ */
const flowRow2Active = computed(() => stage.value >= 1)

const tlDoneTime = computed(() => {
  const t = (track.value?.tracks ?? []).find(x => x.eventType === 4)?.createdAt
  const m = t?.match(/(\d{2}):(\d{2})/)
  return m ? `${m[1]}:${m[2]} · 技师提交服务完成` : '技师提交服务完成'
})

const tlStartClass = computed(() => (stage.value >= 1 ? 'step-track__item is-done' : 'step-track__item is-todo'))
const tlStartTime = computed(() => {
  const m = detail.value?.confirmStartTime?.match(/(\d{2}):(\d{2})/)
  return m ? `${m[1]}:${m[2]} · 用户发起验收` : '待发起'
})
const tlEndClass = computed(() => (stage.value === 2 ? 'step-track__item is-done' : 'step-track__item is-todo'))
const tlEndTime = computed(() => {
  const m = detail.value?.confirmEndTime?.match(/(\d{2}):(\d{2})/)
  return m ? `${m[1]}:${m[2]} · 用户确认通过` : '超时将默认通过'
})

const barMainText = computed(() => {
  if (stage.value === 1)
    return '确认服务结束'
  if (stage.value === 2)
    return '验收完成'
  return '确认服务开始'
})

/* ============ 数据加载 ============ */
async function loadData() {
  if (!orderNo.value || loading.value)
    return
  loading.value = true
  loadError.value = false
  try {
    const [d, t] = await Promise.all([
      getOrderDetail(orderNo.value),
      getOrderTrack(orderNo.value).catch(() => null),
    ])
    detail.value = d
    track.value = t
  }
  catch (err) {
    console.error('加载验收订单失败', err)
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

onLoad((options) => {
  orderNo.value = options?.orderNo || ''
  if (!orderNo.value) {
    say('缺少订单号')
    return
  }
  loadData()
})

/* ============ 交互 ============ */
function handleBack() {
  uni.navigateBack()
}

async function handleBarMain() {
  if (submitting.value || !detail.value)
    return
  if (stage.value !== 0 && stage.value !== 1)
    return
  submitting.value = true
  try {
    if (stage.value === 0) {
      await confirmStart(orderNo.value)
      say('已发起验收')
    }
    else {
      await confirmEnd(orderNo.value)
      say('服务已完成')
    }
    await loadData()
  }
  catch (err) {
    console.error('验收操作失败', err)
  }
  finally {
    submitting.value = false
  }
}

/** 安全工单：状态 6 不在 sos-alert 状态域（08 §5.28 / 05 ⑰ 唯一口径 status∈[2,5]），引导客服工单页 */
function handleSafeOrder() {
  uni.navigateTo({ url: '/pages/complaint/index' })
}

/** 行程分享：需进行中订单，完成后引导客服工单 */
function handleShare() {
  say('行程分享仅在服务进行中可用，如需帮助请联系客服')
}

function handleComplaint() {
  uni.navigateTo({ url: '/pages/complaint/index' })
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">服务验收</text>

    <!-- 顶栏：返回 + 标题 -->
    <app-page-head title="服务验收" @back="handleBack" />

    <view v-if="loading && !detail" class="loading-wrap">
      <text class="loading-text">加载中...</text>
    </view>

    <EmptyState
      v-else-if="loadError"
      icon="no-content"
      text="订单加载失败"
      subtext="请检查网络后重试"
    >
      <template #action>
        <view class="empty-state__btn" hover-class="press-hover" :hover-stay-time="80" @tap="loadData">
          重新加载
        </view>
      </template>
    </EmptyState>

    <view v-else-if="detail" class="confirm-body">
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
          <view class="info-card__cover">
            <image class="info-card__img" src="/static/proto/deals/deal-tuina.jpg" mode="aspectFill" />
          </view>
          <!-- 注：原型此容器为无类名 <div>，作 flex 项按 max-content 收缩（宽 133.4），
               不补 flex:1；.info-card__tech 用 <view> 而非 <text>，否则 uni-text 内层
               <span> 会把 flex 子项包成一块，gap 失效（实测差 4px）。 -->
          <view>
            <text class="info-card__name">{{ serviceName }}</text>
            <view class="info-card__tech">
              <text class="avatar avatar--sm">{{ techInitial }}</text>技师 {{ techName || '—' }}
            </view>
          </view>
          <text :class="tagClass">{{ tagText }}</text>
        </view>
        <view class="info-card__meta">
          <view class="meta-row">
            <text class="meta-label">订单号</text><text class="meta-val num">{{ detail?.orderNo || '—' }}</text>
          </view>
          <view class="meta-row">
            <text class="meta-label">项目费</text><text class="meta-val is-num">{{ amountText }}</text>
          </view>
          <view class="meta-row">
            <text class="meta-label">实际服务</text><text class="meta-val num">{{ serviceRange }}</text>
          </view>
        </view>
      </section>

      <!-- 安全与服务 -->
      <section class="safe-card">
        <view class="safe-card__title">
          <image class="icon" src="/static/proto/icons/i-guarantee-insurance-muted.svg" mode="aspectFit" />
          安全与服务
        </view>
        <text class="safe-card__desc">如遇紧急情况将转客服/安全工单处理，并短信通知紧急联系人</text>
        <view class="safe-actions">
          <view class="btn" hover-class="press-hover" :hover-stay-time="80" @tap="handleSafeOrder">
            安全工单
          </view>
          <view class="btn" hover-class="press-hover" :hover-stay-time="80" @tap="handleShare">
            行程分享
          </view>
        </view>
      </section>

      <!-- 阶段一：待发起验收（状态 6 · confirm_status=0） -->
      <section v-show="stage === 0" id="stageStart" class="stage">
        <text class="stage__label">服务完成确认 · 双确认</text>
        <text class="stage__desc">服务流程：待确认 → 服务进行中 → 已完成</text>
        <view class="stage__flow">
          <view class="flow-row is-active">
            <text class="flow-step">1</text>
            <text>确认服务开始</text>
          </view>
          <view class="flow-row" :class="{ 'is-active': flowRow2Active }">
            <text class="flow-step">2</text>
            <text>确认服务结束</text>
            <text class="flow-arrow">›</text>
          </view>
        </view>
      </section>

      <!-- 阶段二：验收中（状态 6a · confirm_status=1） -->
      <section v-show="stage === 1" id="stageDoing" class="stage">
        <text class="stage__label">您已发起验收，请完成服务验收</text>
        <text class="stage__desc">确认服务结束后订单进入完成状态，可再去评价</text>
      </section>

      <!-- 阶段三：验收完成（状态 7） -->
      <section v-show="stage === 2" id="stageDone" class="stage stage--done">
        <view class="tick" aria-hidden="true">
          <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
        </view>
        <text class="stage-done__text">验收已通过，订单已完成</text>
        <text class="muted">用户确认 · 已完成</text>
      </section>

      <!-- 验收状态时间轴 -->
      <section class="timeline-card timeline-card--inset">
        <text class="timeline-card__title">验收状态时间轴</text>
        <view class="step-track">
          <view class="step-track__item is-done">
            <view class="step-track__dot" aria-hidden="true">
              <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
            </view>
            <view class="step-track__body">
              <text class="step-track__title">完成服务</text>
              <text class="step-track__time">{{ tlDoneTime }}</text>
            </view>
          </view>
          <view :class="tlStartClass">
            <view class="step-track__dot" aria-hidden="true">
              <image class="icon" src="/static/proto/icons/i-dot.svg" mode="aspectFit" />
            </view>
            <view class="step-track__body">
              <text class="step-track__title">发起验收</text>
              <text class="step-track__time">{{ tlStartTime }}</text>
            </view>
          </view>
          <view :class="tlEndClass">
            <view class="step-track__dot" aria-hidden="true">
              <image class="icon" src="/static/proto/icons/i-dot.svg" mode="aspectFit" />
            </view>
            <view class="step-track__body">
              <text class="step-track__title">确认通过</text>
              <text class="step-track__time">{{ tlEndTime }}</text>
            </view>
          </view>
        </view>
      </section>
    </view>

    <!-- 流内确认栏：双签按钮（不在验收流程时整栏隐藏） -->
    <view v-if="stage !== -1" class="action-bar">
      <view class="btn btn--primary" :aria-disabled="stage === 2 || submitting" hover-class="press-hover" :hover-stay-time="80" @tap="handleBarMain">
        {{ barMainText }}
      </view>
      <view class="btn btn--ghost" hover-class="press-hover" :hover-stay-time="80" @tap="handleComplaint">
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

/* ============ 加载态 ============ */
.loading-wrap {
  display: flex;
  justify-content: center;
  padding-top: var(--space-4xl);
}

.loading-text {
  font-size: var(--text-md);
  color: var(--color-muted);
}

.empty-state__btn {
  margin-top: var(--space-sm);
  padding: var(--space-xs) var(--space-lg);
  border-radius: var(--radius-pill);
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
  font-size: var(--text-sm);
  font-weight: 600;
}

/* ============ 验收中：无额外区块（评价走订单详情） ============ */

/* ============ 验收完成态 ============ */
.stage--done {
  display: flex;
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

/* 交互口径（hover/active/focus/过渡）已上收 controls.scss，本页只保留私有修饰 */
.btn {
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
