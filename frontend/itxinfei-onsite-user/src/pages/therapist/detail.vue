<script lang="ts" setup>
import { allowGuest } from '@/utils/guest'
// 技师详情：1:1 复刻 docs/prototypes/c-therapist-detail.html
// 页面只做数据装配 + 预约跳转；资料头/评价概览/资质/Tab/服务面板/预约栏在 ./_components/
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref, watch } from 'vue'
import { fenToYuan } from '@/api/service'
import {
  getTherapistDetail,
  getTherapistSchedule,
  getTherapistServices,
  toggleFavorite,
} from '@/api/therapist'
import type { IScheduleDay, IScheduleSlot, ITherapistDetail, ITherapistService } from '@/api/therapist'
import DemoBadge from '@/components/demo-badge.vue'
import SchedulePicker from '@/components/schedule-picker.vue'
import { useTokenStore } from '@/stores/token'
import { useFootprintReport } from '@/hooks/useFootprintReport'
import { useRealNameGuard } from '@/hooks/useRealNameGuard'
import { buildScheduleDays } from '@/utils/schedule'
import type { ScheduleDayOption } from '@/utils/schedule'
import DetailHead from './_components/detail-head.vue'
import DetailSummary from './_components/detail-summary.vue'
import CertGrid from './_components/cert-grid.vue'
import DetailTabs from './_components/detail-tabs.vue'
import ServicePanel from './_components/service-panel.vue'
import BottomCta from './_components/bottom-cta.vue'
import type { ICert, TabKey } from './_components/types'

defineOptions({ name: 'TherapistDetail' })

const tokenStore = useTokenStore()
const { ensureRealName } = useRealNameGuard()
/** 浏览足迹：进页布防（来源仅认路由透传且落在 1-4 枚举），离页由 hook 结算上报 */
const { arm } = useFootprintReport()

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '技师详情',
  },
})

/**
 * 数据接 08 §2.3 GET /user/therapist/{id} + /{id}/services + /{id}/schedule。
 * M1 字段口径（TherapistDetailResp）：无「距离/好评率/评分分布/评价摘要/标签云」字段，
 * 评价列表聚合属 M2（G11），故评价 Tab 显示占位提示，不渲染原型静态假数据（不发明字段，AGENTS §3.1）。
 * 未登录 / 接口失败时回落原型示例（王师傅）+ 演示角标（56 §5-Q3 甲）。
 */
const therapistId = ref('')
const detail = ref<ITherapistDetail | null>(null)
const services = ref<ITherapistService[]>([])
const slots = ref<IScheduleDay | null>(null)
const scheduleLoading = ref(false)

/** 排班日期条（近 7 天，本地生成；date=yyyy-MM-dd 供排班接口使用） */
const dates = ref<ScheduleDayOption[]>([])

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
  ratingCount: 57,
  totalOrders: 2341,
  monthOrders: 186,
  onlineStatus: 1,
  authFace: true,
  authHealth: true,
  authSkill: true,
  isFavorite: false,
}

/** 原型三项服务（价格/时长与 c-therapist-detail.html 一致，字段限 ITherapistService 契约） */
const DEMO_SERVICES: ITherapistService[] = [
  { serviceId: 'S20260001', name: '中式全身推拿', defaultPrice: '21800', customPrice: null, effectivePrice: '21800', durationMin: 60, isVisible: 1 },
  { serviceId: 'S20260002', name: '肩颈专项调理', defaultPrice: '19800', customPrice: null, effectivePrice: '19800', durationMin: 60, isVisible: 1 },
  { serviceId: 'S20260003', name: '泰式拉伸 SPA', defaultPrice: '39800', customPrice: null, effectivePrice: '39800', durationMin: 90, isVisible: 1 },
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

const minPrice = computed(() => (services.value.length ? `¥${fenToYuan(services.value[0].effectivePrice)}` : ''))

const activeTab = ref<TabKey>('services')
const activeDate = ref('')

watch(activeDate, () => loadSchedule())

async function loadDetail() {
  if (!therapistId.value)
    return
  // 未登录直接展示原型示例（与 order/list 同口径），避免空等接口超时
  if (!tokenStore.hasLogin && !allowGuest()) {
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

function handleCert(cert: ICert) {
  say(cert.on ? `${cert.name}已认证` : `${cert.name}未认证`)
}

/** 下单入口收口：未实名先拦截（30 §1.3.1），认证后再进确认订单页 */
async function goCreate(params: URLSearchParams) {
  if (!(await ensureRealName()))
    return
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

function handleSlotTap(payload: { date: string, slot: IScheduleSlot }) {
  const { date, slot } = payload
  if (slot.available !== 1)
    return
  const params = new URLSearchParams({
    therapistId: therapistId.value,
    appointDate: date,
    appointTime: slot.start,
  })
  const svc = services.value[0]
  if (svc)
    params.set('serviceId', svc.serviceId)
  void goCreate(params)
}

function handleServiceTap(svc: ITherapistService) {
  const params = new URLSearchParams({
    therapistId: therapistId.value,
    serviceId: svc.serviceId,
  })
  void goCreate(params)
}

function handleBook() {
  const params = new URLSearchParams({ therapistId: therapistId.value })
  const svc = services.value[0]
  if (svc)
    params.set('serviceId', svc.serviceId)
  void goCreate(params)
}

function handlePhone() {
  say('预约后可拨打虚拟号联系技师')
}

function handleIm() {
  say('IM 联系暂未开放，后续版本接入')
}

onLoad((options) => {
  therapistId.value = options?.id || ''
  dates.value = buildScheduleDays()
  activeDate.value = dates.value[0]?.date || ''
  if (!therapistId.value) {
    say('缺少技师 ID')
    return
  }
  // G4 足迹：技师详情（type=2）；无来源参数时不上报（不发明来源）
  arm(2, therapistId.value, options?.source)
  loadDetail()
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">技师详情</text>

    <!-- 顶栏：返回 + 分享 -->
    <header class="page-head page-head--bar page-head--split">
      <view class="head-back" hover-class="press-hover" :hover-stay-time="80" @tap="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <view class="head-share head-icon" hover-class="press-hover" :hover-stay-time="80" @tap="handleShare">
        <image class="icon" src="/static/proto/icons/i-share.svg" mode="aspectFit" />
      </view>
    </header>

    <!-- 演示数据角标（56 §5-Q3 甲：未登录/接口不可用时展示原型示例数据） -->
    <view v-if="isDemo" class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">未登录或接口不可用，当前展示原型示例技师</text>
    </view>

    <DetailHead :detail="detail" :followed="followed" @follow="handleFollow" />

    <DetailSummary :rating="detail?.rating ?? 0" :count="detail?.ratingCount ?? 0" />

    <CertGrid :certs="certs" @cert="handleCert" />

    <DetailTabs v-model="activeTab" />

    <!-- Tab: 服务项目 -->
    <view class="detail-panel" :class="{ 'is-active': activeTab === 'services' }">
      <ServicePanel :services="services" @book="handleServiceTap" />
    </view>

    <!-- Tab: 用户评价（M2 G11 接评价聚合，M1 只给占位） -->
    <view class="detail-panel" :class="{ 'is-active': activeTab === 'reviews' }">
      <view class="review-list">
        <text class="load-more">评价列表即将上线</text>
      </view>
    </view>

    <!-- Tab: TA 的排班 -->
    <view class="detail-panel" :class="{ 'is-active': activeTab === 'schedule' }">
      <schedule-picker
        v-model:active-date="activeDate"
        :days="dates"
        :slots="slots?.slots ?? []"
        :loading="scheduleLoading"
        note="亮色为可约时段，灰色为已占用 · 点击可约时段直接进入预约下单页"
        @pick="handleSlotTap"
      />
    </view>

    <BottomCta :min-price="minPrice" @phone="handlePhone" @im="handleIm" @book="handleBook" />

    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 口径：docs/prototypes/c-therapist-detail.html
 * 资料头 / 评价概览 / 资质 / Tab / 服务面板 / 预约栏已拆到 ./_components/，
 * 页面只留 Tab 面板外壳与评价占位。区块入场统一用全局 .rise / .rise--dN。 */

/* ── Tab 内容 ── */
.detail-panel {
  display: none;
  padding: var(--space-sm) var(--page-gutter) 0;
  animation: idx-rise var(--dur-long) var(--ease-out) both;
  animation-delay: 240ms;
}

.detail-panel.is-active {
  display: block;
}

/* 用户评价 */
.review-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

/* 加载更多 / 占位提示 */
.load-more {
  display: block;
  padding: var(--space-sm) 0;
  font-size: var(--text-xs);
  color: var(--color-muted);
  text-align: center;
}

@media (prefers-reduced-motion: reduce) {
  .detail-panel {
    animation: none;
  }
}
</style>
