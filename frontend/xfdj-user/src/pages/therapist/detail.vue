<script lang="ts" setup>
// 技师详情：1:1 复刻 docs/prototypes/c-therapist-detail.html
// 结构 / 样式 / 文案 / 素材全部来自原型；交互按真实链路接通（预约 → order/create）。
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'

defineOptions({ name: 'TherapistDetail' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '技师详情',
  },
})

interface IBadge { label: string; type: 'brand' | 'ok' }
interface IService { id: string; name: string; hot: string; meta: string; price: string; unit: string; cover: string }
interface IReview { id: string; name: string; time: string; stars: number; text: string; tags: string[] }
interface IRatingBar { star: string; w: number; pct: string }
interface IDateChip { day: string; date: string }
interface ITimeSlot { time: string; state: 'disabled' | 'few' | 'active' | 'normal' }

// ============ 静态数据（原型 c-therapist-detail.html 逐项） ============
const therapistId = ref('')
const therapistName = ref('王师傅')
const followed = ref(false)

const stats = [
  { label: '从业', value: '8 年' },
  { label: '已接', value: '2,341 单' },
  { label: '好评', value: '98%' },
]
const badges = ref<IBadge[]>([
  { label: '实名认证', type: 'brand' },
  { label: '健康证', type: 'ok' },
  { label: '人脸识别', type: 'ok' },
])

const ratingBars = ref<IRatingBar[]>([
  { star: '5★', w: 89, pct: '89%' },
  { star: '4★', w: 8, pct: '8%' },
  { star: '3★', w: 2, pct: '2%' },
  { star: '2★', w: 1, pct: '1%' },
])
const summaryTags = ['专业 23', '准时 18', '力度适中 15', '手法好 13', '会回购 9']

const certs = ref([
  { name: '实名认证', icon: '/static/proto/icons/i-cert-realname.svg' },
  { name: '健康证', icon: '/static/proto/icons/i-cert-health.svg' },
  { name: '人脸识别', icon: '/static/proto/icons/i-cert-face.svg' },
  { name: '培训合格', icon: '/static/proto/icons/i-cert-train.svg' },
  { name: '从业资格', icon: '/static/proto/icons/i-cert-qual.svg' },
])

type TabKey = 'services' | 'reviews' | 'schedule'
const tabs: { key: TabKey; label: string }[] = [
  { key: 'services', label: '服务项目' },
  { key: 'reviews', label: '用户评价' },
  { key: 'schedule', label: 'TA 的排班' },
]
const activeTab = ref<TabKey>('services')

const services = ref<IService[]>([
  { id: 's1', name: '中式全身推拿', hot: '热销中', meta: '60 分钟 · 肩颈重点', price: '¥218', unit: '/ 60min', cover: '/static/proto/deals/deal-tuina.jpg' },
  { id: 's2', name: '肩颈专项调理', hot: '热销中', meta: '60 分钟 · 久坐人群', price: '¥198', unit: '/ 60min', cover: '/static/proto/deals/deal-shoulder.jpg' },
  { id: 's3', name: '泰式拉伸 SPA', hot: '热销中', meta: '90 分钟 · 全身拉伸', price: '¥398', unit: '/ 90min', cover: '/static/proto/deals/deal-thai.jpg' },
])

const reviews = ref<IReview[]>([
  {
    id: 'r1',
    name: '匿名用户',
    time: '2026-10-20',
    stars: 5,
    text: '手法很好，力道适中，全程很放松。师傅准时到达，服务前会主动确认状态，体验很棒，已回购第三次。',
    tags: ['全身推拿', '已回购第 3 次'],
  },
  {
    id: 'r2',
    name: '匿名用户',
    time: '2026-10-18',
    stars: 5,
    text: '肩颈这一块师傅拿捏得很到位，按完之后脖子轻松多了，会持续预约。',
    tags: ['肩颈专项调理'],
  },
  {
    id: 'r3',
    name: '匿名用户',
    time: '2026-10-15',
    stars: 5,
    text: '泰式拉伸很专业，师傅手法老练，整体体验超出预期，值得推荐。',
    tags: ['泰式拉伸 SPA'],
  },
])

const dates = ref<IDateChip[]>([
  { day: '今天', date: '11/16' },
  { day: '明天', date: '11/17' },
  { day: '周二', date: '11/18' },
  { day: '周三', date: '11/19' },
  { day: '周四', date: '11/20' },
  { day: '周五', date: '11/21' },
  { day: '周六', date: '11/22' },
])
const activeDate = ref('11/16')

const slots = ref<ITimeSlot[]>([
  { time: '10:00', state: 'disabled' },
  { time: '10:30', state: 'disabled' },
  { time: '11:00', state: 'few' },
  { time: '13:00', state: 'disabled' },
  { time: '14:00', state: 'active' },
  { time: '14:30', state: 'normal' },
  { time: '15:00', state: 'normal' },
  { time: '15:30', state: 'few' },
  { time: '16:00', state: 'normal' },
  { time: '16:30', state: 'normal' },
  { time: '17:00', state: 'normal' },
  { time: '19:00', state: 'disabled' },
])

const minPrice = computed(() => '¥218')

// ============ 轻提示 ============
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

// ============ 交互 ============
function handleBack() {
  uni.navigateBack()
}

function handleShare() {
  say('分享给好友或朋友圈')
}

function handleFollow() {
  followed.value = !followed.value
  say(followed.value ? '已关注' : '已取消关注')
}

function handleTab(key: TabKey) {
  activeTab.value = key
}

function handleCert(name: string) {
  say(`查看${name}详情`)
}

function handleDateTap(d: IDateChip) {
  activeDate.value = d.date
}

function handleSlotTap(slot: ITimeSlot) {
  if (slot.state === 'disabled')
    return
  const svc = services.value[0]
  const params = new URLSearchParams({
    therapistId: therapistId.value,
    appointDate: activeDate.value,
    appointTime: slot.time,
  })
  if (svc) {
    params.set('serviceId', svc.id)
    params.set('serviceName', svc.name)
    params.set('price', svc.price.replace('¥', ''))
  }
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

function handleServiceTap(svc: IService) {
  const params = new URLSearchParams({
    therapistId: therapistId.value,
    serviceId: svc.id,
    serviceName: svc.name,
    price: svc.price.replace('¥', ''),
  })
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

function handleBook() {
  const svc = services.value[0]
  const params = new URLSearchParams({ therapistId: therapistId.value })
  if (svc) {
    params.set('serviceId', svc.id)
    params.set('serviceName', svc.name)
    params.set('price', svc.price.replace('¥', ''))
  }
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

function handlePhone() {
  say('预约后可拨打虚拟号联系技师')
}

function handleIm() {
  say('IM 联系 M1 置灰，后续版本接入')
}

onLoad((options) => {
  therapistId.value = options?.id || 't1'
  if (options?.name)
    therapistName.value = options.name
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">技师详情</text>

    <!-- A 顶栏：返回 + 分享 -->
    <header class="page-head page-head--bar page-head--split">
      <view class="head-back" @tap="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <view class="head-share head-icon" @tap="handleShare">
        <image class="icon" src="/static/proto/icons/i-share.svg" mode="aspectFit" />
      </view>
    </header>

    <!-- ① 基本信息卡 -->
    <section class="detail-head">
      <view class="detail-head__avatar">
        <image class="detail-head__img" src="/static/proto/avatars/tech-senior.jpg" mode="aspectFill" />
      </view>
      <view class="detail-head__body">
        <view class="detail-head__top">
          <text class="detail-head__name">{{ therapistName }}</text>
          <text class="detail-head__level">金牌</text>
          <view class="detail-head__rating">
            <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
            4.9
          </view>
        </view>
        <view class="detail-head__stats">
          <template v-for="(s, i) in stats" :key="s.label">
            <text v-if="i > 0" class="dot-sep">·</text>
            <text class="detail-head__stat">{{ s.label }} <text class="b">{{ s.value }}</text></text>
          </template>
        </view>
        <!-- 原型是 <span inline-flex> 包 svg + 文本节点；用 view+text 避免 uni-text 的
             pre-line 渲染使行盒高多 1px（实测 39.4 vs 原型 38.4） -->
        <view class="detail-head__distance">
          <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
          <text>距您 0.8km · 武汉·洪山区</text>
        </view>
        <view class="detail-head__badges">
          <text v-for="b in badges" :key="b.label" class="tag" :class="`tag--${b.type}`">{{ b.label }}</text>
        </view>
      </view>
      <view class="detail-head__follow card-cta card-cta--soft" :class="{ 'is-on': followed }" @tap="handleFollow">
        <image class="icon" :src="followed ? '/static/proto/icons/i-plus-ink2.svg' : '/static/proto/icons/i-plus-accent.svg'" mode="aspectFit" />
        {{ followed ? '已关注' : '关注' }}
      </view>
    </section>

    <!-- ② 评价概览 -->
    <section class="summary-card">
      <view class="summary-card__head">
        <text class="summary-card__score">4.9</text>
        <text class="summary-card__count">57 条评价 · 98% 好评</text>
      </view>
      <view class="rating-bars">
        <view v-for="bar in ratingBars" :key="bar.star" class="rating-bar">
          <text class="rating-bar__star">{{ bar.star }}</text>
          <view class="rating-bar__track">
            <view class="rating-bar__fill" :style="{ '--w': `${bar.w}%` }" />
          </view>
          <text class="rating-bar__pct">{{ bar.pct }}</text>
        </view>
      </view>
      <view class="summary-tags">
        <text
          v-for="t in summaryTags"
          :key="t"
          class="tag"
          :class="{ 'tag--brand': t === '专业 23' || t === '准时 18' || t === '力度适中 15' }"
        >{{ t }}</text>
      </view>
    </section>

    <!-- ③ 资质认证 -->
    <section class="cert-card">
      <text class="cert-card__title">资质认证</text>
      <view class="cert-grid cert-grid--5">
        <view v-for="c in certs" :key="c.name" class="cert-item" @tap="handleCert(c.name)">
          <view class="cert-item__icon">
            <image class="icon" :src="c.icon" mode="aspectFit" />
          </view>
          <text class="cert-item__name">{{ c.name }}</text>
          <text class="cert-item__state">已认证</text>
        </view>
      </view>
    </section>

    <!-- Tab 栏 -->
    <nav class="detail-tabs">
      <view
        v-for="t in tabs"
        :key="t.key"
        class="detail-tab"
        :class="{ 'is-on': activeTab === t.key }"
        @tap="handleTab(t.key)"
      >{{ t.label }}</view>
    </nav>

    <!-- Tab: 服务项目 -->
    <view class="detail-panel" :class="{ 'is-active': activeTab === 'services' }">
      <view class="service-list">
        <view v-for="svc in services" :key="svc.id" class="service-card" @tap="handleServiceTap(svc)">
          <view class="service-card__cover">
            <image class="service-card__img" :src="svc.cover" lazy-load mode="aspectFill" />
          </view>
          <view class="service-card__body">
            <view class="service-card__top">
              <text class="service-card__name">{{ svc.name }}</text>
              <text class="service-card__hot">{{ svc.hot }}</text>
            </view>
            <text class="service-card__meta">{{ svc.meta }}</text>
            <view class="service-card__foot">
              <text class="service-card__price"><text class="b">{{ svc.price }}</text><text class="s">{{ svc.unit }}</text></text>
              <view class="service-card__book card-cta card-cta--inline" @tap.stop="handleServiceTap(svc)">去预约</view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- Tab: 用户评价 -->
    <view class="detail-panel" :class="{ 'is-active': activeTab === 'reviews' }">
      <view class="review-list">
        <view v-for="r in reviews" :key="r.id" class="review-card">
          <view class="review-card__head">
            <view class="review-card__avatar">匿</view>
            <text class="review-card__name">{{ r.name }}</text>
            <text class="review-card__time">{{ r.time }}</text>
          </view>
          <view class="review-card__stars" :aria-label="`${r.stars} 星`">
            <image v-for="n in r.stars" :key="n" class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
          </view>
          <text class="review-card__text">{{ r.text }}</text>
          <view class="review-card__tags">
            <text v-for="t in r.tags" :key="t" class="review-card__tag">{{ t }}</text>
          </view>
        </view>
        <text class="load-more">上拉加载更多 · 已加载 3 / 57 条评价</text>
      </view>
    </view>

    <!-- Tab: TA 的排班 -->
    <view class="detail-panel" :class="{ 'is-active': activeTab === 'schedule' }">
      <view class="schedule-card">
        <view class="schedule-dates">
          <view
            v-for="d in dates"
            :key="d.date"
            class="date-chip"
            :class="{ 'is-on': activeDate === d.date }"
            @tap="handleDateTap(d)"
          >
            <text class="date-chip__day">{{ d.day }}</text>
            <text class="date-chip__date">{{ d.date }}</text>
          </view>
        </view>
        <view class="schedule-times">
          <view
            v-for="s in slots"
            :key="s.time"
            class="time-slot"
            :class="[{ 'is-on': s.state === 'active' }, `time-slot--${s.state}`]"
            @tap="handleSlotTap(s)"
          >{{ s.time }}</view>
        </view>
        <text class="schedule-note">亮色为可约时段，浅黄表示余位 ≤ 2，灰色为已占用 · 点击可约时段直接进入预约下单页</text>
      </view>
    </view>

    <!-- 流内预约栏 -->
    <nav class="bottom-cta">
      <view class="cta-btn" @tap="handlePhone">
        <image class="icon" src="/static/proto/icons/i-phone.svg" mode="aspectFit" />
        电话
      </view>
      <view class="cta-btn cta-btn--disabled" @tap="handleIm">
        <image class="icon" src="/static/proto/icons/i-im.svg" mode="aspectFit" />
        IM
      </view>
      <view class="cta-book" @tap="handleBook">
        立即预约 <text class="b">{{ minPrice }}</text> 起
      </view>
    </nav>

    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 口径：docs/prototypes/c-therapist-detail.html 内联 <style>（页面私有组件） */
.detail-head {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-lg) var(--space-md);
  background: var(--color-paper);
  border-bottom: 1px solid var(--color-rule);
}

.detail-head__avatar {
  position: relative;
  flex: none;
  width: var(--geo-avatar-lg);
  height: var(--geo-avatar-lg);
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.detail-head__img {
  display: block;
  width: 100%;
  height: 100%;
}

.detail-head__body {
  flex: 1;
  min-width: 0;
}

.detail-head__top {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}

.detail-head__name {
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink-deep);
}

.detail-head__level {
  padding: 1px var(--space-tight);
  font-size: var(--text-2xs);
  font-weight: 600;
  color: var(--color-gold-ink);
  background: var(--color-gold);
  border-radius: var(--radius-2xs);
}

.detail-head__rating {
  display: inline-flex;
  align-items: center;
  gap: var(--space-3xs);
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-alert-strong);
}

.detail-head__rating .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
  color: var(--color-star);
}

.detail-head__stats {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-top: var(--space-tight);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.detail-head__stats .b {
  font-weight: 600;
  color: var(--color-ink-2);
}

.detail-head__stats .dot-sep {
  opacity: 0.5;
}

.detail-head__distance {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-tight);
  font-size: var(--text-xs);
  color: var(--color-accent-deep);
}

.detail-head__distance .icon {
  flex: none;
  width: var(--icon-sm);
  height: var(--icon-sm);
}

/* 文本作 flex 子项需 flex:1 + min-width:0 才能收缩折行（对齐原型匿名 flex item 行为） */
.detail-head__distance text {
  flex: 1;
  min-width: 0;
}

.detail-head__badges {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
}

/* 关注钮内加号 16×16（原型内联 width/height=16） */
.detail-head__follow .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}

/* ── 评价概览 ── */
.summary-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.summary-card__head {
  display: flex;
  align-items: baseline;
  gap: var(--space-sm);
}

.summary-card__score {
  font-family: var(--font-num);
  font-size: var(--text-2xl);
  font-weight: 800;
  line-height: 1;
  color: var(--color-ink-deep);
}

.summary-card__count {
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.rating-bars {
  display: flex;
  flex-direction: column;
  gap: 3px;
  margin-top: var(--space-sm);
}

.rating-bar {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.rating-bar__star {
  flex: none;
  color: var(--color-star);
}

.rating-bar__track {
  flex: 1;
  height: 6px;
  overflow: hidden;
  background: var(--color-paper-3);
  border-radius: var(--radius-pill);
}

.rating-bar__fill {
  width: var(--w, 0);
  height: 100%;
  background: var(--color-alert-cta);
  border-radius: var(--radius-pill);
}

.rating-bar__pct {
  width: 28px;
  text-align: right;
  font-variant-numeric: tabular-nums;
}

.summary-tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
}

.summary-tags .tag {
  font-size: var(--text-2xs);
}

/* ── 资质认证 ── */
.cert-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.cert-card__title {
  display: block;
  margin-bottom: var(--space-sm);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink);
}

/* 原型是 <button class="cert-item">，浏览器默认 padding 1px 6px 未被覆盖（实测生效），
 * vue 用 view 无默认 padding，显式补齐保持 1:1（宽 60 = 内容 48 + 左右 6，高 +2）。 */
.cert-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
  padding: 1px 6px;
}

.cert-item__icon {
  display: grid;
  place-items: center;
  width: 36px;
  height: 36px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.cert-item__icon .icon {
  width: var(--icon-md);
  height: var(--icon-md);
}

.cert-item__name {
  font-size: var(--text-xs);
  line-height: 1.3;
  color: var(--color-ink-2);
  text-align: center;
}

.cert-item__state {
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-success-text);
}

/* ── Tab 栏 ── */
.detail-tabs {
  position: sticky;
  top: 58px;
  z-index: var(--z-sticky);
  display: flex;
  gap: var(--space-lg);
  padding: 0 var(--space-md);
  background: var(--color-paper);
  border-bottom: 1px solid var(--color-rule);
}

.detail-tab {
  position: relative;
  padding: var(--space-sm) 0;
  font-size: var(--text-md);
  font-weight: 500;
  color: var(--color-muted);
}

.detail-tab.is-on {
  font-weight: 700;
  color: var(--color-ink);
}

.detail-tab.is-on::after {
  position: absolute;
  bottom: -1px;
  left: 50%;
  width: var(--space-lg);
  height: 2px;
  content: '';
  background: var(--color-accent);
  border-radius: 2px;
  transform: translateX(-50%);
}

/* ── Tab 内容 ── */
.detail-panel {
  display: none;
  padding: var(--space-sm) var(--page-gutter) 0;
}

.detail-panel.is-active {
  display: block;
}

/* 服务项目 */
.service-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.service-card {
  display: flex;
  gap: var(--space-sm);
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.service-card__cover {
  position: relative;
  flex: none;
  width: 72px;
  height: 72px;
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.service-card__img {
  display: block;
  width: 100%;
  height: 100%;
}

.service-card__body {
  flex: 1;
  min-width: 0;
}

.service-card__top {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}

.service-card__name {
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.service-card__hot {
  padding: 1px 5px;
  font-size: var(--text-2xs);
  font-weight: 600;
  color: var(--color-ink-inverse);
  background: var(--color-alert);
  border-radius: var(--radius-2xs);
}

.service-card__meta {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.service-card__foot {
  display: flex;
  align-items: center;
  margin-top: var(--space-xs);
}

.service-card__price .b {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-alert-cta);
}

.service-card__price .s {
  margin-left: var(--space-3xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

/* 用户评价 */
.review-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

/* TA 的排班 */
.schedule-card {
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.schedule-dates {
  display: flex;
  gap: var(--space-xs);
  padding-bottom: var(--space-sm);
  overflow-x: auto;
  scrollbar-width: none;
}

.date-chip {
  display: flex;
  flex: none;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  min-width: 52px;
  padding: var(--space-xs) 0;
  background: transparent;
  border: 1px solid transparent;
  border-radius: var(--radius-sm);
}

.date-chip.is-on {
  background: var(--color-accent-soft);
  border-color: var(--color-accent-deep);
}

.date-chip__day {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

.date-chip__date {
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink);
}

.date-chip.is-on .date-chip__day,
.date-chip.is-on .date-chip__date {
  color: var(--color-accent-ink);
}

.schedule-times {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-xs);
  margin-top: var(--space-xs);
}

.time-slot {
  display: grid;
  place-items: center;
  height: 44px;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-xs);
}

.time-slot.is-on {
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-color: var(--color-accent);
}

.time-slot--disabled {
  color: var(--color-muted);
  text-decoration: line-through;
  background: var(--color-paper-2);
}

.time-slot--few {
  color: var(--color-warn-text);
  border-color: var(--color-warn);
}

.schedule-note {
  display: block;
  margin-top: var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

/* 加载更多 */
.load-more {
  display: block;
  padding: var(--space-sm) 0;
  font-size: var(--text-xs);
  color: var(--color-muted);
  text-align: center;
}

/* ── 流内预约栏 ── */
.bottom-cta {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-sm);
  background: var(--color-paper);
  border: 1px solid var(--color-rule);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-pin);
}

.cta-btn {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  height: 40px;
  padding: 0 var(--space-sm);
  font-size: var(--text-sm);
  font-weight: 500;
  color: var(--color-ink-2);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-sm);
}

/* 原型内联 .cta-btn svg 18×18（18 不在图标刻度，按原型 1:1 保留） */
.cta-btn .icon {
  width: 18px;
  height: 18px;
}

.cta-btn--disabled {
  cursor: not-allowed;
  opacity: 0.45;
}

.cta-book {
  display: inline-flex;
  align-items: center;
  gap: var(--space-xs);
  height: 44px;
  margin-left: auto;
  padding: 0 var(--space-lg);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-on-accent);
  background: var(--color-cta-grad);
  border: 0;
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-btn);
}

/* 原型 <b> 走 app.css:9 `strong, b { font-weight: 600 }`；vue 用类 .b 不继承该 reset，显式补 600 */
.cta-book .b {
  font-family: var(--font-num);
  font-weight: 600;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：资料头 / 评价概览 / 资质 / Tab / 内容面板 / 底部预约栏加载即错峰轻升（仅一次）。
 * 点按反馈：关注、资质、Tab、服务卡、日期、时段、底部操作按下微缩，过渡走令牌。 */
@keyframes td-rise {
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
.app > nav.bottom-cta {
  animation: td-rise var(--dur-long) var(--ease-out) both;
}

.app > section:nth-of-type(1) { animation-delay: 0ms; }
.app > section:nth-of-type(2) { animation-delay: 60ms; }
.app > section:nth-of-type(3) { animation-delay: 120ms; }
.app > nav.detail-tabs { animation-delay: 180ms; }
.app > .detail-panel { animation-delay: 220ms; }
.app > nav.bottom-cta { animation-delay: 300ms; }

.detail-head__follow,
.cert-item,
.detail-tab,
.service-card,
.service-card__book,
.date-chip,
.time-slot,
.cta-btn,
.cta-book {
  transition: transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    background-color: var(--color-paper-2);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.96);
  }
}

.detail-tab:hover {
  color: var(--color-accent-deep);
}

.service-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lift);
}

.service-card:active {
  transform: scale(0.985);
  box-shadow: var(--shadow-lift);
}

.cta-book:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-btn);
}

.cta-book:active {
  box-shadow: var(--shadow-btn-press);
}
</style>
