<script lang="ts" setup>
import type { IScheduleDay, IScheduleSlot, ITherapistDetail, ITherapistService } from '@/api/types/therapist'
import type { IOrderCalcResp, IOrderCreateResp } from '@/api/types/order'
import type { IUserAddress } from '@/api/address'
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref, watch } from 'vue'
import { getAddressList } from '@/api/address'
import { calcOrder, createOrder } from '@/api/order'
import { getServiceList } from '@/api/service'
import type { IUserServiceItem } from '@/api/service'
import { getTherapistDetail, getTherapistSchedule, getTherapistServices } from '@/api/therapist'
import SchedulePicker from '@/components/schedule-picker.vue'
import { useTokenStore } from '@/stores/token'
import { formatPrice } from '@/utils'
import { buildScheduleDays } from '@/utils/schedule'
import type { ScheduleDayOption } from '@/utils/schedule'

defineOptions({ name: 'OrderCreate' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '确认订单',
  },
})

// ============ 状态 ============
const tokenStore = useTokenStore()

const therapistId = ref('')
/** 平台派单模式：由项目详情进入（无指定技师）——08 §2.5 create 的 therapistId 本就可选 */
const therapistMode = ref(true)
const detail = ref<ITherapistDetail | null>(null)
const services = ref<ITherapistService[]>([])
const selectedServiceId = ref('')
const userRemark = ref('')

const schedule = ref<IScheduleDay | null>(null)
/** 排班日期条（近 7 天，本地生成；date=yyyy-MM-dd 供 08 §2.3 排班接口使用） */
const days = ref<ScheduleDayOption[]>([])
const activeDate = ref('')
const selectedSlot = ref<IScheduleSlot | null>(null)

const addressList = ref<IUserAddress[]>([])
const selectedAddressId = ref('')

const calcResult = ref<IOrderCalcResp | null>(null)
const calcLoading = ref(false)
const agreed = ref(false)
const submitting = ref(false)

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

// ============ 计算属性 ============
const selectedService = computed(() => {
  return services.value.find(s => s.serviceId === selectedServiceId.value) || null
})

const selectedAddress = computed(() => {
  return addressList.value.find(a => a.id === selectedAddressId.value) || null
})

const remarkCount = computed(() => userRemark.value.length)

// 完整预约时间 yyyy-MM-dd HH:mm:ss
const appointTimeFull = computed(() => {
  if (!activeDate.value || !selectedSlot.value)
    return ''
  return `${activeDate.value} ${selectedSlot.value.start}:00`
})

const canQuote = computed(() => !!selectedService.value && !!selectedSlot.value && !!selectedAddress.value)
const canSubmit = computed(() => canQuote.value && agreed.value && !submitting.value)

// 服务信息（无数据时用原型静态占位，保证首屏 1:1）
const serviceCover = computed(() => {
  const n = selectedService.value?.name || ''
  if (n.includes('肩颈')) {
    return '/static/proto/deals/deal-shoulder.jpg'
  }
  if (n.includes('泰式') || n.toUpperCase().includes('SPA')) {
    return '/static/proto/deals/deal-thai.jpg'
  }
  if (n.includes('脊柱') || n.includes('经络')) {
    return '/static/proto/deals/deal-spine.jpg'
  }
  return '/static/proto/deals/deal-tuina.jpg'
})

const serviceInfo = computed(() => {
  const duration = selectedService.value?.durationMin ?? 60
  return {
    name: selectedService.value?.name || '中式全身推拿',
    meta: `${duration} 分钟 · 肩颈重点`,
    tech: therapistMode.value ? (detail.value?.name || '王师傅') : '平台派单',
    duration,
  }
})

const contactInfo = computed(() => {
  const addr = selectedAddress.value
  return {
    phone: addr?.mobile || '138****0000',
    address: addr ? addressText(addr) : '武汉市江汉区青年路 88 号 3 栋 16-2',
    name: addr?.name || '王先生',
  }
})

const timeInfo = computed(() => {
  const date = activeDate.value || '2026-11-16'
  const wd = weekdayLabel(new Date(`${date}T00:00:00`))
  const time = selectedSlot.value ? selectedSlot.value.start : '14:30'
  return { date, time: `${wd} ${time}` }
})

// 费用明细：试算成功用真实值，否则用原型静态占位（首屏 1:1）
const costItems = computed(() => {
  if (calcResult.value) {
    return [
      { label: '项目费', value: `¥${formatPrice(calcResult.value.amount)}`, discount: false },
      { label: '出行费', value: `¥${formatPrice(calcResult.value.travelFee)}`, discount: false },
      { label: '优惠券', value: `-¥${formatPrice(calcResult.value.discountAmount)}`, discount: true },
    ]
  }
  return [
    { label: '项目费', value: '¥218', discount: false },
    { label: '出行费（预估 0.8km × 10 元/km）', value: '¥8', discount: false },
    { label: '优惠券', value: '-¥0', discount: true },
  ]
})

const payAmount = computed(() => {
  return calcResult.value ? `¥${formatPrice(calcResult.value.payAmount)}` : '¥226'
})

// ============ 数据加载 ============
async function loadDetail() {
  try {
    detail.value = await getTherapistDetail(therapistId.value)
  }
  catch (e) {
    console.error('技师详情加载失败:', e)
  }
}

/** 回填服务列表并校正选中项：指定 id 不在结果内则回落首项（两种取数口径共用） */
function fillServices(list: ITherapistService[], wantId: string) {
  services.value = list
  if (wantId && list.some(s => s.serviceId === wantId))
    return
  selectedServiceId.value = list[0]?.serviceId ?? ''
}

async function loadServices() {
  try {
    fillServices(await getTherapistServices(therapistId.value), selectedServiceId.value)
  }
  catch (e) {
    console.error('服务项目加载失败:', e)
  }
}

/**
 * 平台派单模式取服务：08 §2.2 `GET /api/v1/user/service/list`。
 * 映射为 ITherapistService 同构形状，复用服务卡 / 试算 / 下单全部既有逻辑。
 */
async function loadPlatformServices() {
  try {
    const list: IUserServiceItem[] = await getServiceList()
    fillServices(list.map(item => ({
      serviceId: item.id,
      name: item.name,
      defaultPrice: item.price,
      customPrice: null,
      effectivePrice: item.price,
      durationMin: item.durationMin,
      isVisible: 1,
    })), selectedServiceId.value)
  }
  catch (e) {
    console.error('平台服务项目加载失败:', e)
  }
}

const scheduleLoading = ref(false)

async function loadSchedule(date: string) {
  scheduleLoading.value = true
  try {
    schedule.value = await getTherapistSchedule(therapistId.value, date)
  }
  catch (e) {
    console.error('排班加载失败:', e)
    schedule.value = null
  }
  finally {
    scheduleLoading.value = false
  }
}

async function loadAddresses() {
  try {
    addressList.value = await getAddressList()
    const defaultAddr = addressList.value.find(a => a.isDefault === 1)
    selectedAddressId.value = defaultAddr?.id || addressList.value[0]?.id || ''
  }
  catch (e) {
    console.error('地址簿加载失败:', e)
  }
}

// 试算请求序号：切换选择时只接收最后一次响应，防旧请求晚返回覆盖新金额
let calcSeq = 0

async function loadCalc() {
  if (!canQuote.value)
    return
  const seq = ++calcSeq
  calcLoading.value = true
  try {
    const result = await calcOrder({
      serviceId: selectedService.value!.serviceId,
      // 平台派单模式不传 therapistId（08 §2.5 该字段可选；空串会导致后端 Long 转换失败）
      therapistId: therapistMode.value ? therapistId.value : undefined,
      appointTime: appointTimeFull.value,
      addressId: selectedAddress.value!.id,
      durationMinutes: selectedService.value!.durationMin,
    })
    if (seq === calcSeq)
      calcResult.value = result
  }
  catch (e) {
    if (seq === calcSeq)
      console.error('费用试算失败:', e)
  }
  finally {
    if (seq === calcSeq)
      calcLoading.value = false
  }
}

/**
 * 无指定技师时的标准可约时段（30 §3.2.2：30min 颗粒度、09:00-22:00；M1 夜间恒关、不加价）。
 * 当天仅保留「当前时间 + 2h」之后的时段（30 §3.2.1 校验 B2）。不发明接口——本地生成后走既有
 * schedule-picker 组件与 create 契约（therapistId 可选）。
 */
function buildStandardSlots(date: string): IScheduleSlot[] {
  const slots: IScheduleSlot[] = []
  const now = new Date()
  const minMinute = date === formatDate(now) ? now.getHours() * 60 + now.getMinutes() + 120 : 0
  for (let m = 9 * 60; m < 22 * 60; m += 30) {
    if (m < minMinute)
      continue
    const pad = (n: number) => String(n).padStart(2, '0')
    slots.push({ start: `${pad(Math.floor(m / 60))}:${pad(m % 60)}`, end: `${pad(Math.floor((m + 30) / 60))}:${pad((m + 30) % 60)}`, available: 1 })
  }
  return slots
}

// 切换日期：清空旧时段并按新日期取时段（直达进入本页时也可选时段，O-112）
watch(activeDate, (date) => {
  selectedSlot.value = null
  if (therapistMode.value) {
    loadSchedule(date)
    return
  }
  // 平台派单无排班接口可拉，用标准时段矩阵（30 §3.2.2）
  scheduleLoading.value = true
  schedule.value = { date, slots: buildStandardSlots(date) }
  scheduleLoading.value = false
})

// 监听具体选择而非 canQuote 布尔：齐备后再切换服务/时段/地址也必须重新试算，
// 否则显示金额停留在旧选择、提交却用新 ID（watch 布尔只会在 false→true 跳变时触发一次）
watch(
  [selectedServiceId, selectedSlot, selectedAddressId],
  () => {
    if (canQuote.value)
      loadCalc()
  },
)

function handlePick(payload: { date: string, slot: IScheduleSlot }) {
  activeDate.value = payload.date
  selectedSlot.value = payload.slot
}

// ============ 交互 ============
function handleBack() {
  uni.navigateBack()
}

function handleModify(tip: string) {
  say(tip)
}

function handleToggleAgree() {
  agreed.value = !agreed.value
}

async function handleSubmit() {
  if (!agreed.value) {
    say('请先勾选同意用户服务协议与隐私政策')
    return
  }
  if (!canSubmit.value)
    return
  submitting.value = true
  try {
    const res: IOrderCreateResp = await createOrder({
      serviceId: selectedService.value!.serviceId,
      therapistId: therapistMode.value ? therapistId.value : undefined,
      appointTime: appointTimeFull.value,
      addressId: selectedAddress.value!.id,
      userRemark: userRemark.value || undefined,
      durationMinutes: selectedService.value!.durationMin,
    })
    uni.redirectTo({ url: `/pages/order/pay?orderNo=${res.orderNo}&payAmount=${res.payAmount}` })
  }
  catch (e) {
    console.error('创建订单失败:', e)
    uni.showToast({ title: '下单失败，请重试', icon: 'none' })
  }
  finally {
    submitting.value = false
  }
}

// ============ 工具函数 ============
function addressText(addr: IUserAddress): string {
  return `${addr.city}${addr.district || ''}${addr.street || ''}${addr.address}`
}

function formatDate(d: Date): string {
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

function weekdayLabel(d: Date): string {
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[d.getDay()]
}

// ============ 生命周期 ============
onLoad((options) => {
  const hasTherapist = !!options?.therapistId
  if (!hasTherapist && !options?.serviceId) {
    uni.showToast({ title: '请先选择服务项目或技师', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 1000)
    return
  }
  therapistMode.value = hasTherapist

  // 未登录 → 跳登录页，登录后回跳（回跳必须带走全部入参：技师/服务/预约日期/时段，
  // 只留 therapistId 会让用户从技师详情点选的时段在登录后凭空丢失）
  if (!tokenStore.hasLogin) {
    const params = new URLSearchParams()
    for (const key of ['therapistId', 'serviceId', 'appointDate', 'appointTime'] as const) {
      const val = options[key]
      if (val)
        params.set(key, String(val))
    }
    const redirect = encodeURIComponent(`/pages/order/create?${params.toString()}`)
    uni.redirectTo({ url: `/pages/login/index?redirect=${redirect}` })
    return
  }

  therapistId.value = options.therapistId
  if (options.serviceId)
    selectedServiceId.value = options.serviceId
  activeDate.value = options.appointDate || formatDate(new Date())
  days.value = buildScheduleDays()

  if (hasTherapist) {
    loadDetail()
    loadServices()
  }
  else {
    loadPlatformServices()
  }
  loadAddresses()

  if (options.appointTime) {
    const preTime = options.appointTime
    const unwatch = watch(schedule, (val) => {
      if (val?.slots) {
        const match = val.slots.find(s => s.start === preTime && s.available === 1)
        if (match)
          selectedSlot.value = match
        // 数据到达即收口：无匹配也停止监听，避免 watcher 长期残留
        unwatch()
      }
    })
  }
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">确认订单</text>

    <!-- A 顶栏：返回 + 确认订单 -->
    <app-page-head title="确认订单" mode="bar" @back="handleBack" />

    <!-- Stepper：选人 → 选时 → 确认（当前 Step 3） -->
    <view class="stepper">
      <view class="step is-done">
        <view class="step__dot">
          <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
        </view>
        <text class="step__label">选人</text>
      </view>
      <view class="step__line is-done" />
      <view class="step is-done">
        <view class="step__dot">
          <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
        </view>
        <text class="step__label">选时</text>
      </view>
      <view class="step__line is-done" />
      <view class="step is-current">
        <view class="step__dot">
          3
        </view>
        <text class="step__label">确认</text>
      </view>
    </view>

    <!-- 服务信息卡 -->
    <section class="section section--panel">
      <text class="section__title">服务信息</text>
      <view class="service-info">
        <view class="service-info__cover">
          <image class="service-info__img" :src="serviceCover" mode="aspectFill" />
        </view>
        <view class="service-info__body">
          <text class="service-info__name">{{ serviceInfo.name }}</text>
          <text class="service-info__meta">{{ serviceInfo.meta }}</text>
          <view class="service-info__tech">
            <image class="icon" src="/static/proto/icons/i-16-accent.svg" mode="aspectFit" />
            <text>技师：{{ serviceInfo.tech }}</text>
          </view>
        </view>
        <view class="service-info__qty">
          <text class="b">×1</text>
          <text class="s">共 {{ serviceInfo.duration }} 分钟</text>
        </view>
      </view>
    </section>

    <!-- 联系信息 -->
    <section class="section section--panel">
      <text class="section__title">联系信息</text>
      <view class="contact-row" @tap="handleModify('点击修改联系电话')" hover-class="press-hover" :hover-stay-time="80">
        <view class="contact-row__icon">
          <image class="icon" src="/static/proto/icons/i-phone-accent.svg" mode="aspectFit" />
        </view>
        <text class="contact-row__label">电话</text>
        <text class="contact-row__value">{{ contactInfo.phone }}</text>
        <text class="contact-row__change">修改<image class="icon" src="/static/proto/icons/i-chevron-right-accent.svg" mode="aspectFit" /></text>
      </view>
      <view class="contact-row" @tap="handleModify('点击修改服务地址')" hover-class="press-hover" :hover-stay-time="80">
        <view class="contact-row__icon">
          <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
        </view>
        <text class="contact-row__label">地址</text>
        <text class="contact-row__value">{{ contactInfo.address }}</text>
        <text class="contact-row__change">修改<image class="icon" src="/static/proto/icons/i-chevron-right-accent.svg" mode="aspectFit" /></text>
      </view>
      <view class="contact-row" @tap="handleModify('点击修改联系人姓名')" hover-class="press-hover" :hover-stay-time="80">
        <view class="contact-row__icon">
          <image class="icon" src="/static/proto/icons/i-16-accent.svg" mode="aspectFit" />
        </view>
        <text class="contact-row__label">联系人</text>
        <text class="contact-row__value">{{ contactInfo.name }}</text>
        <text class="contact-row__change">修改<image class="icon" src="/static/proto/icons/i-chevron-right-accent.svg" mode="aspectFit" /></text>
      </view>
    </section>

    <!-- 预约时间 -->
    <section class="section section--panel">
      <text class="section__title">预约时间</text>
      <view class="time-display">
        <text class="time-display__date">{{ timeInfo.date }}</text>
        <text class="time-display__time">{{ timeInfo.time }}</text>
      </view>
      <schedule-picker
        v-model:active-date="activeDate"
        :days="days"
        :slots="schedule?.slots ?? []"
        :loading="scheduleLoading"
        :selected-start="selectedSlot?.start ?? ''"
        note="亮色为可约时段，灰色为已占用 · 点击选择预约时间"
        @pick="handlePick"
      />
    </section>

    <!-- 备注 -->
    <section class="section section--panel">
      <text class="section__title">备注</text>
      <textarea
        v-model="userRemark"
        class="remark-input"
        placeholder="输入特殊要求，如重点按摩部位、力度偏好等（最多 100 字）"
        :maxlength="100"
        aria-label="订单备注"
      />
      <text class="remark-foot">{{ remarkCount }}/100</text>
    </section>

    <!-- 使用优惠券 -->
    <section class="section section--panel">
      <view class="coupon-row" @tap="handleModify('M1 无券体系，优惠券入口为占位，营销功能 M3 开放')" hover-class="press-hover" :hover-stay-time="80">
        <view class="coupon-row__icon">
          <image class="icon" src="/static/proto/icons/i-coupon-alert.svg" mode="aspectFit" />
        </view>
        <view class="coupon-row__body">
          <text class="coupon-row__title">使用优惠券</text>
          <text class="coupon-row__desc">暂无可用优惠券，将自动选择最优优惠</text>
        </view>
        <text class="coupon-row__amount">-¥0</text>
        <view class="coupon-row__arrow">
          <image class="icon" src="/static/proto/icons/i-chevron-right-rule.svg" mode="aspectFit" />
        </view>
      </view>
    </section>

    <!-- 费用明细 -->
    <section class="section section--panel">
      <text class="section__title">费用明细</text>
      <view class="cost-list">
        <view v-for="item in costItems" :key="item.label" class="cost-item">
          <text class="cost-item__label">{{ item.label }}</text>
          <text class="cost-item__val" :class="{ 'cost-item__val--discount': item.discount }">{{ item.value }}</text>
        </view>
        <view class="cost-item cost-item--total">
          <text class="cost-item__label">实付</text>
          <text class="cost-item__val">{{ payAmount }}</text>
        </view>
      </view>
    </section>

    <!-- 服务承诺 -->
    <section class="section section--panel">
      <text class="section__title">服务承诺</text>
      <view class="promise-row check-line is-on">
        <view class="check-line__box">
          <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
        </view>
        <text>爽约包退 · 个人信息加密 · 出行轨迹追踪</text>
      </view>
      <view class="promise-row check-line" :class="{ 'is-on': agreed }" @tap="handleToggleAgree" hover-class="press-hover" :hover-stay-time="80">
        <view class="check-line__box">
          <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
        </view>
        <text>我已阅读并同意《用户服务协议》《隐私政策》</text>
      </view>
    </section>

    <!-- 流内支付栏：立即支付 -->
    <nav class="flow-pay-bar">
      <view class="pay-row">
        <view class="pay-sum">
          <text class="pay-sum__label">实付金额</text>
          <text class="pay-sum__val">{{ payAmount }}</text>
        </view>
        <view class="pay-btn" :class="{ 'is-disabled': !canSubmit }" @tap="handleSubmit" hover-class="press-hover" :hover-stay-time="80">
          立即支付
        </view>
      </view>
    </nav>

    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · 预约下单页（确认订单） · 口径唯一来源 docs/prototypes/c-booking.html 内联样式 21-108 行。
 * 共享类（.section--panel / .section__title / .check-line / .promise-row a）见全局样式。 */

/* ── Stepper 步骤指示器 ── */
.stepper {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  padding: var(--space-md) var(--space-md) 0;
}

.step {
  display: flex;
  flex: 1;
  align-items: center;
  gap: var(--space-2xs);
}

.step__dot {
  display: grid;
  flex: none;
  place-items: center;
  width: var(--icon-lg);
  height: var(--icon-lg);
  font-size: var(--text-2xs);
  font-weight: 700;
  color: var(--color-muted);
  background: var(--color-paper);
  border: 2px solid var(--color-rule-strong);
  border-radius: 50%;
}

.step__dot .icon {
  width: 13px;
  height: 13px;
}

.step.is-done .step__dot {
  color: var(--color-on-accent);
  background: var(--color-accent);
  border-color: var(--color-accent);
}

.step.is-current .step__dot {
  color: var(--color-accent-ink);
  border-color: var(--color-accent);
}

.step__label {
  font-size: var(--text-xs);
  font-weight: 500;
  color: var(--color-muted);
}

.step.is-current .step__label {
  font-weight: 700;
  color: var(--color-ink);
}

.step__line {
  flex: 1;
  height: 2px;
  margin: 0 var(--space-3xs);
  background: var(--color-rule-strong);
  border-radius: 2px;
}

.step__line.is-done {
  background: var(--color-accent);
}

/* ── 服务信息卡 ── */
.service-info {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.service-info__cover {
  flex: none;
  width: 56px;
  height: 56px;
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.service-info__img {
  width: 100%;
  height: 100%;
}

.service-info__body {
  flex: 1;
  min-width: 0;
}

.service-info__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.service-info__meta {
  display: block;
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.service-info__tech {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-2xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.service-info__tech .icon {
  flex: none;
  width: 14px;
  height: 14px;
  color: var(--color-accent-deep);
}

.service-info__qty {
  flex: none;
  text-align: center;
}

.service-info__qty .b {
  display: block;
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-alert-cta);
}

.service-info__qty .s {
  display: block;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

/* ── 联系信息 ── */
.contact-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-xs) 0;
}

.contact-row + .contact-row {
  border-top: 1px solid var(--color-rule);
}

.contact-row__icon {
  display: grid;
  flex: none;
  place-items: center;
  width: 28px;
  height: 28px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-2xs);
}

.contact-row__icon .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}

.contact-row__label {
  flex: none;
  width: 56px;
  font-size: var(--text-sm);
  color: var(--color-muted);
}

.contact-row__value {
  flex: 1;
  min-width: 0;
  font-size: var(--text-sm);
  font-weight: 500;
  color: var(--color-ink);
}

.contact-row__change {
  display: inline-flex;
  flex: none;
  align-items: center;
  gap: var(--space-3xs);
  min-height: var(--control-h);
  font-size: var(--text-xs);
  color: var(--color-accent-deep);
}

.contact-row__change .icon {
  width: 14px;
  height: 14px;
}

/* ── 预约时间 ── */
.time-display {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.time-display__date {
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}

.time-display__time {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-accent-deep);
}

.time-display__change {
  display: inline-flex;
  flex: none;
  align-items: center;
  gap: var(--space-3xs);
  min-height: var(--control-h);
  margin-left: auto;
  font-size: var(--text-xs);
  color: var(--color-accent-deep);
}

.time-display__change .icon {
  width: 14px;
  height: 14px;
}

/* ── 备注输入 ── */
/* 原型 textarea 为 inline-block + baseline，行盒在下方留 6.1px 空隙
 * （实测 remark-foot 距 textarea 底 10.1 = 6.1 + foot margin-top 4，inline-block 不参与折叠）；
 * vue 用 block 时与 foot 的 margin-top 折叠，故取 10.1 使间距 1:1。 */
.remark-input {
  display: block;
  margin-bottom: 10.1px;
  width: 100%;
  height: 72px;
  min-height: 72px;
  padding: var(--space-sm);
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-sm);
}

.remark-foot {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
  text-align: right;
}

/* ── 优惠券 ── */
.coupon-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.coupon-row__icon {
  display: grid;
  flex: none;
  place-items: center;
  width: 28px;
  height: 28px;
  color: var(--color-alert-text);
  background: var(--color-alert-soft);
  border-radius: var(--radius-2xs);
}

.coupon-row__icon .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}

.coupon-row__body {
  flex: 1;
  min-width: 0;
}

.coupon-row__title {
  display: block;
  font-size: var(--text-sm);
  font-weight: 500;
  color: var(--color-ink);
}

.coupon-row__desc {
  display: block;
  margin-top: 1px;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.coupon-row__amount {
  flex: none;
  font-family: var(--font-num);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-alert-strong);
}

.coupon-row__arrow {
  display: grid;
  flex: none;
  place-items: center;
  color: var(--color-rule-strong);
}

.coupon-row__arrow .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}

/* ── 费用明细 ── */
.cost-list {
  display: flex;
  flex-direction: column;
}

.cost-item {
  display: flex;
  align-items: center;
  padding: var(--space-xs) 0;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.cost-item + .cost-item {
  border-top: 1px solid var(--color-rule);
}

.cost-item__label {
  flex: 1;
  min-width: 0;
}

.cost-item__val {
  flex: none;
  font-family: var(--font-num);
  font-weight: 600;
}

.cost-item__val--discount {
  color: var(--color-alert-strong);
}

.cost-item--total {
  margin-top: var(--space-2xs);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-rule-strong);
}

.cost-item--total .cost-item__label {
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}

.cost-item--total .cost-item__val {
  font-size: var(--text-xl);
  font-weight: 800;
  color: var(--color-alert-cta);
}

/* ── 流内支付栏 ── */
.flow-pay-bar {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-sm);
  background: var(--color-paper);
  border: 1px solid var(--color-rule);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-pin);
}

.pay-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.pay-sum {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.pay-sum__label {
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.pay-sum__val {
  font-family: var(--font-num);
  font-size: var(--text-xl);
  font-weight: 800;
  line-height: 1;
  color: var(--color-alert-cta);
}

.pay-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: var(--control-h-lg);
  margin-left: auto;
  padding: 0 var(--space-xl);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-on-accent);
  background: var(--color-cta-grad);
  border: 0;
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-btn);
  transition: opacity var(--dur-micro) var(--ease-out);
}

/* 原型 .pay-btn[aria-disabled="true"] opacity .45 */
.pay-btn.is-disabled {
  opacity: 0.45;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：服务/联系/时间/备注/券/费用/承诺各区块加载即错峰轻升（仅一次）。
 * 点按反馈：联系行、改时间、券入口、承诺勾选、支付按钮按下微缩，过渡走令牌。 */
@keyframes oc-rise {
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
  animation: oc-rise var(--dur-long) var(--ease-out) both;
}

.app > .section--panel:nth-of-type(1) {
  animation-delay: 0ms;
}
.app > .section--panel:nth-of-type(2) {
  animation-delay: 50ms;
}
.app > .section--panel:nth-of-type(3) {
  animation-delay: 100ms;
}
.app > .section--panel:nth-of-type(4) {
  animation-delay: 150ms;
}
.app > .section--panel:nth-of-type(5) {
  animation-delay: 200ms;
}
.app > .section--panel:nth-of-type(6) {
  animation-delay: 250ms;
}
.app > .flow-pay-bar {
  animation: oc-rise var(--dur-long) var(--ease-out) 300ms both;
}

.contact-row,
.time-display__change,
.coupon-row,
.check-line {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    background-color: var(--color-paper-2);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.97);
  }
}

.pay-btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    transform: translateY(-1px);
    box-shadow: var(--shadow-btn);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
