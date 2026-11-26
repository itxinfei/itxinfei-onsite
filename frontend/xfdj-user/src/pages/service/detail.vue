<script lang="ts" setup>
/**
 * 心飞到家 · C 端服务项目详情页
 * 1:1 复刻 docs/prototypes/c-service-detail.html
 * 结构：封面图 + 浮层返回顶栏 → 项目信息卡（叠压封面）→ 服务说明 → 三入口行 → 费用试算卡 + 提交订单
 * 数据：M1 先用原型示例数据（中式全身推拿 ¥218），后续接 08 service/detail
 */
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { fenToYuan, getServiceDetail } from '@/api/service'
import type { IUserServiceDetail } from '@/api/service'

defineOptions({ name: 'ServiceDetailPage' })

definePage({
  style: {
    // 自绘浮层页头（page-head--overlay 浮于封面上），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '项目详情',
  },
})

/* ============ 轻提示 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  say('返回上一页')
}

/* ============ 真实数据（渐进接入） ============ */
// 带 id 进入（来自真实服务列表）→ 拉详情；无 id → 保留原型示例数据
const detail = ref<IUserServiceDetail | null>(null)

/**
 * 三入口点击触发（原型 c-service-detail.html:250/261/272：跳转技师列表 / 日历时段矩阵 / 地址簿）。
 * M1：技师列表与地址簿已有页面直达；「选择时间」与「提交订单」统一进确认订单页
 * （pages/order/create，平台派单模式——08 §2.5 create 的 therapistId 可选），
 * 时段矩阵在该页内呈现（30 §3.2.2：30min 颗粒度 / 09:00-22:00 / 提前 2h）。
 */
function goCreate() {
  const id = detail.value?.id
  if (!id) {
    say('请先在项目列表选择服务项目')
    return
  }
  uni.navigateTo({ url: `/pages/order/create?serviceId=${id}` })
}

function handleEntry(kind: 'therapist' | 'time' | 'address') {
  if (kind === 'therapist') {
    // pages.json：pages/therapist/list 是 tabBar 页（「预约」），只能 switchTab
    uni.switchTab({ url: '/pages/therapist/list' })
    return
  }
  if (kind === 'address') {
    uni.navigateTo({ url: '/pages/address/index' })
    return
  }
  goCreate()
}

function handleTravelFee() {
  say('出行费规则按项目配置，以项目详情为准')
}

function handleSubmit() {
  goCreate()
}

onLoad(async (options) => {
  const id = options?.id
  if (!id)
    return
  try {
    detail.value = await getServiceDetail(id)
  }
  catch (e) {
    console.error('加载服务项目详情失败:', e)
  }
})

const svcName = computed(() => detail.value?.name || '中式全身推拿')
const svcPrice = computed(() => fenToYuan(detail.value?.price) || '218')
const svcOrigin = computed(() => (detail.value?.originalPrice ? fenToYuan(detail.value.originalPrice) : '268'))
const svcDuration = computed(() => detail.value?.durationMin || 60)
const svcTags = computed(() => (detail.value?.tags?.length ? detail.value.tags : ['保健', '热销中', '爽约包退']))
const svcDesc = computed(() => detail.value?.description || '标准化 60 分钟全身推拿服务，由认证技师携带专业工具上门，针对肩颈、腰背等易疲劳部位进行系统调理。')
</script>

<template>
  <view class="app" aria-label="心飞到家服务项目详情页">
    <text class="visually-hidden">项目详情</text>

    <!-- 项目封面图 -->
    <view class="cover">
      <image class="cover__img" src="/static/proto/deals/deal-tuina.jpg" mode="aspectFill" />
    </view>

    <!-- 顶栏（浮于封面上） -->
    <header class="page-head page-head--overlay">
      <view class="head-back" aria-label="返回" @tap="handleBack" hover-class="press-hover" :hover-stay-time="80">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
    </header>

    <!-- 项目信息卡（叠压封面底部） -->
    <section class="info">
      <text class="info__name">{{ svcName }}</text>
      <view class="info__price-row">
        <text class="info__price"><text class="info__price-unit">¥</text>{{ svcPrice }}</text>
        <text class="info__origin">¥{{ svcOrigin }}</text>
      </view>
      <view class="info__meta">
        <view class="info__meta-item">
          <image class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
          <text>{{ svcDuration }} 分钟</text>
        </view>
        <view class="info__meta-item">
          <image class="icon" src="/static/proto/icons/kk-card.svg" mode="aspectFit" />
          <text>肩颈重点</text>
        </view>
        <view class="info__meta-item">
          <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
          <text>到家服务</text>
        </view>
      </view>
      <view class="info__tags">
        <text
          v-for="(tag, i) in svcTags"
          :key="tag"
          class="tag"
          :class="{ 'tag--brand': i === 0, 'tag--ok': i === 2 }"
        >
          {{ tag }}
        </text>
      </view>
    </section>

    <!-- 服务说明 -->
    <section class="section-block">
      <view class="section-block__title">
        服务说明
      </view>
      <view class="section-block__text">
        <text class="section-block__p">{{ svcDesc }}</text>
        <view class="section-block__list">
          <text class="section-block__item">技师上门携带一次性床单、精油等耗材，全程卫生规范</text>
          <text class="section-block__item">服务前技师主动确认身体状态与重点部位，按需调整力度</text>
          <text class="section-block__item">服务结束可在线验收确认，不满意支持申诉退款</text>
          <text class="section-block__item">适用人群：久坐办公、肩颈僵硬、需全身放松调理者</text>
        </view>
      </view>
    </section>

    <!-- 三入口行：选技师 / 选时间 / 选地址 -->
    <view class="entry-list">
      <view class="entry-row" @tap="handleEntry('therapist')" hover-class="press-hover" :hover-stay-time="80">
        <view class="entry-row__icon">
          <image class="icon" src="/static/proto/icons/i-16.svg" mode="aspectFit" />
        </view>
        <view class="entry-row__body">
          <text class="entry-row__title">选择技师（可选）</text>
          <text class="entry-row__desc">可指定技师，不选则由平台就近派单</text>
        </view>
        <text class="entry-row__value entry-row__value--empty">未选择</text>
        <view class="entry-row__arrow">
          <image class="icon" src="/static/proto/icons/i-chevron-right-rule.svg" mode="aspectFit" />
        </view>
      </view>
      <view class="entry-row" @tap="handleEntry('time')" hover-class="press-hover" :hover-stay-time="80">
        <view class="entry-row__icon">
          <image class="icon" src="/static/proto/icons/msg-cat-order-accent.svg" mode="aspectFit" />
        </view>
        <view class="entry-row__body">
          <text class="entry-row__title">选择时间</text>
          <text class="entry-row__desc">选择上门服务日期与时段</text>
        </view>
        <text class="entry-row__value entry-row__value--empty">未选择</text>
        <view class="entry-row__arrow">
          <image class="icon" src="/static/proto/icons/i-chevron-right-rule.svg" mode="aspectFit" />
        </view>
      </view>
      <view class="entry-row" @tap="handleEntry('address')" hover-class="press-hover" :hover-stay-time="80">
        <view class="entry-row__icon">
          <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
        </view>
        <view class="entry-row__body">
          <text class="entry-row__title">选择服务地址</text>
          <text class="entry-row__desc">从地址簿选择上门地址</text>
        </view>
        <text class="entry-row__value entry-row__value--empty">未选择</text>
        <view class="entry-row__arrow">
          <image class="icon" src="/static/proto/icons/i-chevron-right-rule.svg" mode="aspectFit" />
        </view>
      </view>
    </view>

    <!-- 费用试算卡 + 提交订单（流内卡片，与上方卡片同一边距口径） -->
    <view class="flow-cost-bar" aria-label="预约操作">
      <view class="cost-card">
        <view class="cost-row">
          <text class="cost-row__label">项目费</text><text>¥218</text>
        </view>
        <view class="cost-row">
          <text class="cost-row__label" @tap="handleTravelFee" hover-class="press-hover" :hover-stay-time="80">出行费</text><text>¥8</text>
        </view>
        <view class="cost-row">
          <text class="cost-row__label">优惠券</text><text class="cost-row__val--discount">-¥0</text>
        </view>
        <view class="cost-row cost-row--total">
          <text class="cost-row__label">实付</text>
          <text class="cost-row__total-val">¥226</text>
          <text class="cost-row__total-hint">试算，最终以订单为准</text>
        </view>
        <view class="cost-btn" @tap="handleSubmit" hover-class="press-hover" :hover-stay-time="80">
          提交订单
        </view>
      </view>
    </view>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-service-detail.html <style>（页面私有组件）
 * 颜色/间距/圆角走令牌；封面高 220、叠压 -40、图标 36/20 等固定尺寸按原型字面值。 */

/* ============ 项目封面图 ============ */
.cover {
  position: relative;
  width: 100%;
  height: 220px;
  overflow: hidden;
  background: var(--color-hero-bg);
}

.cover__img {
  display: block;
  width: 100%;
  height: 100%;
}

/* ============ 项目信息卡 ============ */
.info {
  position: relative;
  z-index: 1;
  margin: -40px var(--page-gutter) 0;
  padding: var(--space-lg) var(--space-md) var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

/* 原型是 h1：块级 + app.css:7 的 --leading-tight / --tracking-display */
.info__name {
  display: block;
  font-size: var(--text-xl);
  font-weight: 800;
  line-height: var(--leading-tight);
  letter-spacing: var(--tracking-display);
  color: var(--color-ink-deep);
}

.info__price-row {
  display: flex;
  align-items: baseline;
  gap: var(--space-xs);
  margin-top: var(--space-xs);
}

.info__price {
  font-family: var(--font-num);
  font-size: var(--text-2xl);
  font-weight: 800;
  line-height: 1;
  color: var(--color-alert-cta);
}

.info__price-unit {
  font-size: var(--text-sm);
  font-weight: 600;
}

.info__origin {
  font-size: var(--text-sm);
  color: var(--color-muted);
  text-decoration: line-through;
}

.info__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.info__meta-item {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.info__meta-item .icon {
  width: 15px;
  height: 15px;
  color: var(--color-accent-deep);
}

.info__tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
}

/* ============ 服务说明 ============ */
.section-block {
  margin: var(--space-lg) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.section-block__title {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-bottom: var(--space-sm);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}

.section-block__title::before {
  content: '';
  display: block;
  width: 3px;
  height: 14px;
  background: var(--color-accent);
  border-radius: 2px;
}

.section-block__text {
  font-size: var(--text-sm);
  line-height: 1.7;
  color: var(--color-ink-2);
}

.section-block__p + .section-block__p {
  margin-top: var(--space-xs);
}

.section-block__list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin: var(--space-sm) 0 0;
  padding: 0;
  list-style: none;
}

.section-block__item {
  display: flex;
  align-items: flex-start;
  gap: var(--space-xs);
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

.section-block__item::before {
  content: '';
  flex: none;
  width: 5px;
  height: 5px;
  margin-top: 7px;
  background: var(--color-accent);
  border-radius: 50%;
}

/* ============ 三入口行 ============ */
.entry-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
  margin-top: var(--space-lg);
  padding: 0 var(--page-gutter);
}

.entry-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.entry-row__icon {
  display: grid;
  flex: none;
  place-items: center;
  width: 36px;
  height: 36px;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
  color: var(--color-accent-ink);
}

.entry-row__icon .icon {
  width: 20px;
  height: 20px;
}

.entry-row__body {
  flex: 1;
  min-width: 0;
}

/* 原型为 <p> 块级；vue <text> 默认 inline，需显式块级化 */
.entry-row__title {
  display: block;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}

.entry-row__desc {
  display: block;
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.entry-row__value {
  max-width: 40%;
  overflow: hidden;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-accent-deep);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.entry-row__arrow {
  flex: none;
  color: var(--color-rule-strong);
}

/* base.css:12 `svg { display: block }`：原型图标是块级，行盒不撑高；
 * vue 的 <image> 是 inline，需显式 block，否则 .entry-row__arrow 被行高撑成 25.6。 */
.entry-row__arrow .icon {
  display: block;
  width: 16px;
  height: 16px;
}

.entry-row__value--empty {
  font-weight: 400;
  color: var(--color-muted);
}

/* ============ 费用试算卡 ============ */
.flow-cost-bar {
  margin: var(--space-sm) var(--page-gutter) 0;
}

.cost-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.cost-row {
  display: flex;
  align-items: center;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.cost-row__label {
  flex: 1;
}

.cost-row--total {
  padding-top: var(--space-xs);
  border-top: 1px solid var(--color-rule);
}

.cost-row__total-val {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-alert-cta);
}

.cost-row__total-hint {
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.cost-row__val--discount {
  font-weight: 600;
  color: var(--color-alert-strong);
}

.cost-btn {
  width: 100%;
  min-height: var(--control-h-lg);
  margin-top: var(--space-xs);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-on-accent);
  background: var(--color-cta-grad);
  border: 0;
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-btn);
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：服务详情各区块加载即错峰轻升（仅一次）。
 * 点按反馈：入口行、提交按钮按下微缩，过渡走令牌。 */
@keyframes sd-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > section,
.app > .submit-bar {
  animation: sd-rise var(--dur-long) var(--ease-out) both;
}

.app > section:nth-of-type(1) {
  animation-delay: 0ms;
}
.app > section:nth-of-type(2) {
  animation-delay: 60ms;
}
.app > section:nth-of-type(3) {
  animation-delay: 120ms;
}
.app > .submit-bar {
  animation-delay: 180ms;
}

.entry-row,
.cost-btn,
/* .btn 基类与交互口径由 controls.scss 唯一承载，本页不再重复定义 */

.entry-row:active {
  background-color: var(--color-paper-2);
}

.cost-btn:active,
.btn--primary:active {
  box-shadow: var(--shadow-btn-press);
}
</style>
