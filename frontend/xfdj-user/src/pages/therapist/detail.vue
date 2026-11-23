<script lang="ts" setup>
// 技师详情：1:1 复刻 docs/prototypes/c-therapist-detail.html
// 结构 / 样式 / 文案 / 素材全部来自原型；交互按真实链路接通（预约 → order/create）。
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { fenToYuan } from '@/api/service'
import {
  getTherapistDetail,
  getTherapistSchedule,
  getTherapistServices,

  levelLabel,
  onlineStatusText,
  toggleFavorite,
} from '@/api/therapist'
import type { IScheduleDay, IScheduleSlot, ITherapistDetail, ITherapistService } from '@/api/therapist'
import DemoBadge from '@/components/demo-badge.vue'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'TherapistDetail' })

const tokenStore = useTokenStore()

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '技师详情',
  },
})

interface IBadge { label: string, type: 'brand' | 'ok' }
interface IDateChip { day: string, date: string }
interface ICert { name: string, icon: string, on: boolean }

/**
 * 技师详情：结构 / 样式 1:1 复刻 docs/prototypes/c-therapist-detail.html，
 * 数据接 08 §2.3 GET /user/therapist/{id} + /{id}/services + /{id}/schedule（2026-11-21 接线）。
 *
 * M1 字段口径（TherapistDetailResp）：无「距离/好评率/评分分布/评价摘要/标签云」字段，
 * 评价列表聚合属 M2（G11），故评价 Tab 显示占位提示，不渲染原型静态假数据（不发明字段，AGENTS §3.1）。
 * 未登录 / 接口失败时回落原型示例（王师傅）+ 演示角标（56 §5-Q3 甲，与 order/list 同口径）。
 */

// ============ 数据 ============
const therapistId = ref('')
const detail = ref<ITherapistDetail | null>(null)
const services = ref<ITherapistService[]>([])
const slots = ref<IScheduleDay | null>(null)
const scheduleLoading = ref(false)

/** 原型示例详情（c-therapist-detail.html：王师傅），字段限 TherapistDetailResp 契约 */
const DEMO_DETAIL: ITherapistDetail = {
  id: 'T20260001',
  name: '王师傅',
  avatar: '/static/proto/avatars/tech-senior.jpg',
  gender: 1,
  birthYear: 1990,
  intro: '从事推拿行业 8 年，擅长肩颈疏通与全身推拿，手法稳健、力道适中。',
  tags: ['肩颈专精', '女客推荐', '实名认证'],
  workYears: 8,
  level: 4,
  rating: 4.9,
  ratingCount: 2341,
  totalOrders: 2341,
  monthOrders: 186,
  onlineStatus: 1,
  authFace: true,
  authHealth: true,
  authSkill: true,
  isFavorite: false,
}

const DEMO_SERVICES: ITherapistService[] = [
  { serviceId: 'S20260001', name: '中式全身推拿', defaultPrice: '16800', customPrice: null, effectivePrice: '16800', durationMin: 90, isVisible: 1 },
  { serviceId: 'S20260004', name: '肩颈疏通', defaultPrice: '12800', customPrice: null, effectivePrice: '12800', durationMin: 60, isVisible: 1 },
]

/** 演示排班时段（原型今晚 19:00 / 20:30 可约；日期由调用处注入） */
const DEMO_SLOTS: IScheduleSlot[] = [
  { start: '10:00', end: '11:30', available: 0 },
  { start: '13:00', end: '14:30', available: 1 },
  { start: '15:00', end: '16:30', available: 1 },
  { start: '19:00', end: '20:30', available: 1 },
  { start: '21:00', end: '22:30', available: 0 },
]

/** true = 当前渲染的是原型示例数据（未登录 / 接口失败） */
const isDemo = ref(false)

function useDemo(reason: string) {
  detail.value = DEMO_DETAIL
  services.value = DEMO_SERVICES
  isDemo.value = true
  console.warn('技师详情回落原型示例数据：', reason)
}

const followed = computed(() => detail.value?.isFavorite ?? false)

const stats = computed(() => {
  const d = detail.value
  if (!d)
    return []
  return [
    { label: '从业', value: `${d.workYears} 年` },
    { label: '已接', value: `${d.totalOrders} 单` },
    { label: '评价', value: `${d.ratingCount} 条` },
  ]
})

/** 认证徽章：仅 M1 有的 3 项（人脸/健康证/技能证），未认证不展示 */
const badges = computed<IBadge[]>(() => {
  const d = detail.value
  if (!d)
    return []
  const list: IBadge[] = []
  if (d.authFace)
    list.push({ label: '人脸识别', type: 'ok' })
  if (d.authHealth)
    list.push({ label: '健康证', type: 'ok' })
  if (d.authSkill)
    list.push({ label: '技能证', type: 'ok' })
  return list
})

const certs = computed<ICert[]>(() => {
  const d = detail.value
  if (!d)
    return []
  return [
    { name: '人脸识别', icon: '/static/proto/icons/i-cert-face.svg', on: d.authFace },
    { name: '健康证', icon: '/static/proto/icons/i-cert-health.svg', on: d.authHealth },
    { name: '技能证', icon: '/static/proto/icons/i-cert-qual.svg', on: d.authSkill },
  ]
})

const statusText = computed(() => onlineStatusText(detail.value?.onlineStatus))
const minPrice = computed(() => (services.value.length ? `¥${fenToYuan(services.value[0].effectivePrice)}` : ''))

type TabKey = 'services' | 'reviews' | 'schedule'
const tabs: { key: TabKey, label: string }[] = [
  { key: 'services', label: '服务项目' },
  { key: 'reviews', label: '用户评价' },
  { key: 'schedule', label: 'TA 的排班' },
]
const activeTab = ref<TabKey>('services')

/** 近 7 天日期（本地生成，date=yyyy-MM-dd 供排班接口使用） */
function buildDates(): IDateChip[] {
  const weekNames = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const today = new Date()
  return Array.from({ length: 7 }, (_, i) => {
    const d = new Date(today)
    d.setDate(today.getDate() + i)
    const day = i === 0 ? '今天' : i === 1 ? '明天' : weekNames[d.getDay()]
    const mm = String(d.getMonth() + 1).padStart(2, '0')
    const dd = String(d.getDate()).padStart(2, '0')
    return { day, date: `${d.getFullYear()}-${mm}-${dd}` }
  })
}

const dates = ref<IDateChip[]>([])
const activeDate = ref('')

/** 时段状态：available=1 可约（normal）/ 0 占用（disabled）；「余位≤2」M1 无字段 */
function slotState(slot: IScheduleSlot): 'disabled' | 'normal' {
  return slot.available === 1 ? 'normal' : 'disabled'
}

async function loadDetail() {
  if (!therapistId.value)
    return
  // 未登录直接展示原型示例（与 order/list 同口径），避免空等接口超时
  if (!tokenStore.hasLogin) {
    useDemo('未登录')
    return
  }
  try {
    const [d, svcs] = await Promise.all([
      getTherapistDetail(therapistId.value),
      getTherapistServices(therapistId.value),
    ])
    detail.value = d
    services.value = svcs ?? []
    isDemo.value = false
  }
  catch (e) {
    console.error('加载技师详情失败:', e)
    useDemo('接口不可用')
    say('技师详情加载失败，已显示示例数据')
  }
}

async function loadSchedule() {
  if (!therapistId.value || !activeDate.value || scheduleLoading.value)
    return
  // 演示态直接返回示例排班（不请求接口）
  if (isDemo.value) {
    slots.value = { date: activeDate.value, slots: DEMO_SLOTS }
    return
  }
  scheduleLoading.value = true
  try {
    slots.value = await getTherapistSchedule(therapistId.value, activeDate.value)
  }
  catch (e) {
    console.error('加载技师排班失败:', e)
    slots.value = null
  }
  finally {
    scheduleLoading.value = false
  }
}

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

async function handleFollow() {
  if (!therapistId.value)
    return
  if (isDemo.value) {
    say('当前为演示数据，登录后收藏技师')
    return
  }
  try {
    const res = await toggleFavorite(therapistId.value)
    if (detail.value)
      detail.value = { ...detail.value, isFavorite: res.favorited }
    say(res.favorited ? '已收藏' : '已取消收藏')
  }
  catch (e) {
    console.error('收藏操作失败:', e)
  }
}

function handleTab(key: TabKey) {
  activeTab.value = key
}

function handleCert(cert: ICert) {
  say(cert.on ? `${cert.name}已认证` : `${cert.name}未认证`)
}

function handleDateTap(d: IDateChip) {
  if (activeDate.value === d.date)
    return
  activeDate.value = d.date
  loadSchedule()
}

function handleSlotTap(slot: IScheduleSlot) {
  if (slot.available !== 1)
    return
  const params = new URLSearchParams({
    therapistId: therapistId.value,
    appointDate: activeDate.value,
    appointTime: slot.start,
  })
  const svc = services.value[0]
  if (svc)
    params.set('serviceId', svc.serviceId)
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

function handleServiceTap(svc: ITherapistService) {
  const params = new URLSearchParams({
    therapistId: therapistId.value,
    serviceId: svc.serviceId,
  })
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

function handleBook() {
  const params = new URLSearchParams({ therapistId: therapistId.value })
  const svc = services.value[0]
  if (svc)
    params.set('serviceId', svc.serviceId)
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

function handlePhone() {
  say('预约后可拨打虚拟号联系技师')
}

function handleIm() {
  say('IM 联系暂未开放，后续版本接入')
}

onLoad((options) => {
  therapistId.value = options?.id || ''
  dates.value = buildDates()
  activeDate.value = dates.value[0]?.date || ''
  if (!therapistId.value) {
    say('缺少技师 ID')
    return
  }
  loadDetail()
  loadSchedule()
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

    <!-- 演示数据角标（56 §5-Q3 甲：未登录/接口不可用时展示原型示例数据） -->
    <view v-if="isDemo" class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">未登录或接口不可用，当前展示原型示例技师</text>
    </view>

    <!-- ① 基本信息卡 -->
    <section class="detail-head">
      <view class="detail-head__avatar">
        <image class="detail-head__img" :src="detail?.avatar || '/static/proto/avatars/tech-senior.jpg'" mode="aspectFill" />
      </view>
      <view class="detail-head__body">
        <view class="detail-head__top">
          <text class="detail-head__name">{{ detail?.name || '技师' }}</text>
          <text v-if="levelLabel(detail?.level)" class="detail-head__level">{{ levelLabel(detail?.level) }}</text>
          <view class="detail-head__rating">
            <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
            {{ detail ? Number(detail.rating).toFixed(1) : '--' }}
          </view>
        </view>
        <view class="detail-head__stats">
          <template v-for="(s, i) in stats" :key="s.label">
            <text v-if="i > 0" class="dot-sep">·</text>
            <text class="detail-head__stat">{{ s.label }} <text class="b">{{ s.value }}</text></text>
          </template>
        </view>
        <!-- 原型是 <span inline-flex> 包 svg + 文本节点；用 view+text 避免 uni-text 的
             pre-line 渲染使行盒高多 1px（实测 39.4 vs 原型 38.4）。原型此处为距离，
             M1 详情无距离字段，改显运行态（08 §2.3 onlineStatus）。 -->
        <view v-if="statusText" class="detail-head__distance">
          <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
          <text>{{ statusText }}</text>
        </view>
        <view v-if="badges.length" class="detail-head__badges">
          <text v-for="b in badges" :key="b.label" class="tag" :class="`tag--${b.type}`">{{ b.label }}</text>
        </view>
      </view>
      <view class="detail-head__follow card-cta card-cta--soft" :class="{ 'is-on': followed }" @tap="handleFollow">
        <image class="icon" :src="followed ? '/static/proto/icons/i-plus-ink2.svg' : '/static/proto/icons/i-plus-accent.svg'" mode="aspectFit" />
        {{ followed ? '已收藏' : '收藏' }}
      </view>
    </section>

    <!-- ② 评价概览 -->
    <section class="summary-card">
      <view class="summary-card__head">
        <text class="summary-card__score">{{ detail ? Number(detail.rating).toFixed(1) : '--' }}</text>
        <text class="summary-card__count">{{ detail?.ratingCount ?? 0 }} 条评价</text>
      </view>
    </section>

    <!-- ③ 资质认证 -->
    <section class="cert-card">
      <text class="cert-card__title">资质认证</text>
      <view class="cert-grid">
        <view v-for="c in certs" :key="c.name" class="cert-item" @tap="handleCert(c)">
          <view class="cert-item__icon">
            <image class="icon" :src="c.icon" mode="aspectFit" />
          </view>
          <text class="cert-item__name">{{ c.name }}</text>
          <text class="cert-item__state" :class="{ 'is-off': !c.on }">{{ c.on ? '已认证' : '未认证' }}</text>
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
      >
        {{ t.label }}
      </view>
    </nav>

    <!-- Tab: 服务项目 -->
    <view class="detail-panel" :class="{ 'is-active': activeTab === 'services' }">
      <view class="service-list">
        <view v-for="svc in services" :key="svc.serviceId" class="service-card" @tap="handleServiceTap(svc)">
          <view class="service-card__cover">
            <text class="service-card__cover-text">{{ svc.name.slice(0, 1) }}</text>
          </view>
          <view class="service-card__body">
            <view class="service-card__top">
              <text class="service-card__name">{{ svc.name }}</text>
            </view>
            <text class="service-card__meta">{{ svc.durationMin }} 分钟</text>
            <view class="service-card__foot">
              <text class="service-card__price"><text class="b">¥{{ fenToYuan(svc.effectivePrice) }}</text><text class="s">/ {{ svc.durationMin }}min</text></text>
              <view class="service-card__book card-cta card-cta--inline" @tap.stop="handleServiceTap(svc)">
                去预约
              </view>
            </view>
          </view>
        </view>
        <text v-if="!services.length" class="load-more">暂无可约服务</text>
      </view>
    </view>

    <!-- Tab: 用户评价 -->
    <view class="detail-panel" :class="{ 'is-active': activeTab === 'reviews' }">
      <view class="review-list">
        <text class="load-more">评价列表即将上线</text>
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
            <text class="date-chip__date">{{ d.date.slice(5) }}</text>
          </view>
        </view>
        <view v-if="slots?.slots?.length" class="schedule-times">
          <view
            v-for="s in slots.slots"
            :key="s.start"
            class="time-slot"
            :class="`time-slot--${slotState(s)}`"
            @tap="handleSlotTap(s)"
          >
            {{ s.start }}
          </view>
        </view>
        <text v-else-if="scheduleLoading" class="load-more">排班加载中…</text>
        <text v-else class="load-more">当日暂无排班</text>
        <text class="schedule-note">亮色为可约时段，灰色为已占用 · 点击可约时段直接进入预约下单页</text>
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

.cert-item__state.is-off {
  color: var(--color-muted);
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

/* 服务卡封面：TherapistServiceResp 无封面图字段，用项目名首字占位（不发明图片） */
.service-card__cover-text {
  display: grid;
  place-items: center;
  width: 100%;
  height: 100%;
  font-size: var(--text-2xl);
  font-weight: 700;
  color: var(--color-accent-ink);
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

.app > section:nth-of-type(1) {
  animation-delay: 0ms;
}
.app > section:nth-of-type(2) {
  animation-delay: 60ms;
}
.app > section:nth-of-type(3) {
  animation-delay: 120ms;
}
.app > nav.detail-tabs {
  animation-delay: 180ms;
}
.app > .detail-panel {
  animation-delay: 220ms;
}
.app > nav.bottom-cta {
  animation-delay: 300ms;
}

.detail-head__follow,
.cert-item,
.detail-tab,
.service-card,
.service-card__book,
.date-chip,
.time-slot,
.cta-btn,
.cta-book {
  transition:
    transform var(--dur-micro) var(--ease-out),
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
