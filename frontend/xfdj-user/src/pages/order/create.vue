<script lang="ts" setup>
import type { IScheduleDay, IScheduleSlot, ITherapistDetail, ITherapistService } from '@/api/types/therapist'
import type { IOrderCalcResp, IOrderCreateResp } from '@/api/types/order'
import type { IUserAddress } from '@/api/address'
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref, watch } from 'vue'
import { getAddressList } from '@/api/address'
import { calcOrder, createOrder } from '@/api/order'
import { getTherapistDetail, getTherapistSchedule, getTherapistServices } from '@/api/therapist'
import { useTokenStore } from '@/stores/token'
import { formatPrice } from '@/utils'

defineOptions({ name: 'OrderCreate' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '预约下单',
  },
})

// ============ 状态 ============
const tokenStore = useTokenStore()

const therapistId = ref('')
const detail = ref<ITherapistDetail | null>(null)
const services = ref<ITherapistService[]>([])
const selectedServiceId = ref('')
const userRemark = ref('')

const schedule = ref<IScheduleDay | null>(null)
const scheduleLoading = ref(false)
const activeDate = ref('')
const selectedSlot = ref<IScheduleSlot | null>(null)

const addressList = ref<IUserAddress[]>([])
const selectedAddressId = ref('')

const currentStep = ref(1)
const calcResult = ref<IOrderCalcResp | null>(null)
const calcLoading = ref(false)
const agreed = ref(false)
const submitting = ref(false)

// ============ 计算属性 ============
const selectedService = computed(() => {
  return services.value.find(s => s.serviceId === selectedServiceId.value) || null
})

const selectedAddress = computed(() => {
  return addressList.value.find(a => a.id === selectedAddressId.value) || null
})

const minPrice = computed(() => {
  if (!services.value.length)
    return null
  const prices = services.value.map(s => Number(s.effectivePrice)).filter(p => p > 0)
  return prices.length ? Math.min(...prices) : null
})

// 完整预约时间 yyyy-MM-dd HH:mm:ss
const appointTimeFull = computed(() => {
  if (!activeDate.value || !selectedSlot.value)
    return ''
  return `${activeDate.value} ${selectedSlot.value.start}:00`
})

// 7 天日期切片
const dayList = computed(() => {
  const days: { date: string, label: string, sub: string }[] = []
  const now = new Date()
  for (let i = 0; i < 7; i++) {
    const d = new Date(now)
    d.setDate(d.getDate() + i)
    const date = formatDate(d)
    const label = i === 0 ? '今天' : i === 1 ? '明天' : weekdayLabel(d)
    const sub = `${d.getMonth() + 1}/${d.getDate()}`
    days.push({ date, label, sub })
  }
  return days
})

const canGoStep2 = computed(() => !!selectedService.value)
const canGoStep3 = computed(() => !!selectedService.value && !!selectedSlot.value && !!selectedAddress.value)
const canSubmit = computed(() => canGoStep3.value && agreed.value && !submitting.value)

// ============ 数据加载 ============
async function loadDetail() {
  try {
    detail.value = await getTherapistDetail(therapistId.value)
  }
  catch (e) {
    console.error('技师详情加载失败:', e)
  }
}

async function loadServices() {
  try {
    services.value = await getTherapistServices(therapistId.value)
    // 预选服务
    if (selectedServiceId.value) {
      const exists = services.value.some(s => s.serviceId === selectedServiceId.value)
      if (!exists)
        selectedServiceId.value = ''
    }
    // 默认选第一个可见服务
    if (!selectedServiceId.value && services.value.length) {
      selectedServiceId.value = services.value[0].serviceId
    }
  }
  catch (e) {
    console.error('服务项目加载失败:', e)
  }
}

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
    // 默认选默认地址或第一个
    const defaultAddr = addressList.value.find(a => a.isDefault === 1)
    selectedAddressId.value = defaultAddr?.id || addressList.value[0]?.id || ''
  }
  catch (e) {
    console.error('地址簿加载失败:', e)
  }
}

async function loadCalc() {
  if (!canGoStep3.value)
    return
  calcLoading.value = true
  try {
    calcResult.value = await calcOrder({
      serviceId: selectedService.value!.serviceId,
      therapistId: therapistId.value,
      appointTime: appointTimeFull.value,
      addressId: selectedAddress.value!.id,
      durationMinutes: selectedService.value!.durationMin,
    })
  }
  catch (e) {
    console.error('费用试算失败:', e)
    uni.showToast({ title: '费用试算失败，请重试', icon: 'none' })
  }
  finally {
    calcLoading.value = false
  }
}

// ============ 交互 ============
function handleBack() {
  if (currentStep.value > 1) {
    currentStep.value--
    return
  }
  uni.navigateBack()
}

function handleServiceSelect(svc: ITherapistService) {
  selectedServiceId.value = svc.serviceId
}

function handleDayTap(date: string) {
  if (activeDate.value === date)
    return
  activeDate.value = date
  selectedSlot.value = null
  loadSchedule(date)
}

function handleSlotTap(slot: IScheduleSlot) {
  if (slot.available !== 1)
    return
  selectedSlot.value = slot
}

function handleAddressTap(addr: IUserAddress) {
  selectedAddressId.value = addr.id
}

function goToStep2() {
  if (!canGoStep2.value) {
    uni.showToast({ title: '请先选择服务项目', icon: 'none' })
    return
  }
  currentStep.value = 2
}

function goToStep3() {
  if (!canGoStep3.value) {
    if (!selectedSlot.value) {
      uni.showToast({ title: '请选择预约时间', icon: 'none' })
      return
    }
    if (!selectedAddress.value) {
      uni.showToast({ title: '请选择服务地址', icon: 'none' })
      return
    }
    return
  }
  currentStep.value = 3
  loadCalc()
}

async function handleSubmit() {
  if (!canSubmit.value)
    return
  submitting.value = true
  try {
    const res: IOrderCreateResp = await createOrder({
      serviceId: selectedService.value!.serviceId,
      therapistId: therapistId.value,
      appointTime: appointTimeFull.value,
      addressId: selectedAddress.value!.id,
      userRemark: userRemark.value || undefined,
      durationMinutes: selectedService.value!.durationMin,
    })
    // 跳转支付页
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
function avatarUrl(avatar: string | null | undefined): string {
  return avatar || '/static/images/default-avatar.png'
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

function addressText(addr: IUserAddress): string {
  return `${addr.city}${addr.district || ''}${addr.street || ''}${addr.address}`
}

// ============ 生命周期 ============
onLoad((options) => {
  if (!options?.therapistId) {
    uni.showToast({ title: '参数错误', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 1000)
    return
  }

  // 未登录 → 跳登录页，登录后回跳
  if (!tokenStore.hasLogin) {
    const redirect = encodeURIComponent(`/pages/order/create?therapistId=${options.therapistId}`)
    uni.redirectTo({ url: `/pages/login/index?redirect=${redirect}` })
    return
  }

  therapistId.value = options.therapistId
  if (options.serviceId)
    selectedServiceId.value = options.serviceId
  activeDate.value = formatDate(new Date())

  loadDetail()
  loadServices()
  loadSchedule(activeDate.value)
  loadAddresses()

  // 从详情页排班预选
  if (options.appointDate) {
    activeDate.value = options.appointDate
    loadSchedule(options.appointDate)
  }
  if (options.appointTime) {
    // 排班加载后匹配时段
    const preTime = options.appointTime
    const unwatch = watch(schedule, (val) => {
      if (val?.slots) {
        const match = val.slots.find(s => s.start === preTime && s.available === 1)
        if (match)
          selectedSlot.value = match
        unwatch()
      }
    })
  }
})
</script>

<template>
  <view class="create-page">
    <!-- A 顶栏 -->
    <view class="nav-bar">
      <view class="nav-back" @tap="handleBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="nav-title">预约下单</text>
      <view class="nav-right" />
    </view>

    <!-- Stepper -->
    <view class="stepper">
      <view class="step" :class="{ 'step--active': currentStep >= 1, 'step--done': currentStep > 1 }">
        <view class="step-dot">{{ currentStep > 1 ? '✓' : '1' }}</view>
        <text class="step-label">选服务</text>
      </view>
      <view class="step-line" :class="{ 'step-line--done': currentStep > 1 }" />
      <view class="step" :class="{ 'step--active': currentStep >= 2, 'step--done': currentStep > 2 }">
        <view class="step-dot">{{ currentStep > 2 ? '✓' : '2' }}</view>
        <text class="step-label">选时间地址</text>
      </view>
      <view class="step-line" :class="{ 'step-line--done': currentStep > 2 }" />
      <view class="step" :class="{ 'step--active': currentStep >= 3 }">
        <view class="step-dot">3</view>
        <text class="step-label">确认支付</text>
      </view>
    </view>

    <!-- Step 1: 选服务 -->
    <view v-if="currentStep === 1" class="step-content">
      <!-- 已选技师 -->
      <view v-if="detail" class="therapist-brief">
        <image :src="avatarUrl(detail.avatar)" mode="aspectFill" class="brief-avatar" />
        <view class="brief-info">
          <text class="brief-name">{{ detail.name }}</text>
          <text class="brief-meta">⭐ {{ detail.rating }} · 从业 {{ detail.workYears }} 年</text>
        </view>
      </view>

      <!-- 服务项目 -->
      <view class="section">
        <view class="section-title">服务项目</view>
        <view class="service-list">
          <view
            v-for="svc in services"
            :key="svc.serviceId"
            class="service-option"
            :class="{ 'service-option--selected': selectedServiceId === svc.serviceId }"
            @tap="handleServiceSelect(svc)"
          >
            <view class="service-check">
              <text v-if="selectedServiceId === svc.serviceId" class="check-icon">✓</text>
            </view>
            <view class="service-detail">
              <text class="service-name">{{ svc.name }}</text>
              <text class="service-meta">{{ svc.durationMin }} 分钟</text>
            </view>
            <text class="service-price">¥{{ formatPrice(svc.effectivePrice) }}</text>
          </view>
        </view>
      </view>

      <!-- 备注 -->
      <view class="section">
        <view class="section-title">备注（可选）</view>
        <view class="remark-input-wrap">
          <textarea
            v-model="userRemark"
            class="remark-input"
            placeholder="如：重点肩颈，力道适中"
            :maxlength="200"
            auto-height
          />
        </view>
      </view>
    </view>

    <!-- Step 2: 选时间地址 -->
    <view v-if="currentStep === 2" class="step-content">
      <!-- 服务时间 -->
      <view class="section">
        <view class="section-title">服务时间</view>
        <scroll-view scroll-x class="day-scroll" :show-scrollbar="false">
          <view class="day-list">
            <view
              v-for="day in dayList"
              :key="day.date"
              class="day-item"
              :class="{ 'day-item--active': activeDate === day.date }"
              @tap="handleDayTap(day.date)"
            >
              <text class="day-label">{{ day.label }}</text>
              <text class="day-sub">{{ day.sub }}</text>
            </view>
          </view>
        </scroll-view>
        <view v-if="scheduleLoading" class="schedule-status">
          加载中...
        </view>
        <view v-else-if="schedule?.slots?.length" class="slot-grid">
          <view
            v-for="slot in schedule.slots"
            :key="slot.start"
            class="slot-item"
            :class="{
              'slot-item--available': slot.available === 1,
              'slot-item--selected': selectedSlot?.start === slot.start,
              'slot-item--taken': slot.available !== 1,
            }"
            @tap="handleSlotTap(slot)"
          >
            <text class="slot-time">{{ slot.start }}</text>
          </view>
        </view>
        <view v-else class="schedule-status">
          当日暂无可约时段
        </view>
        <view v-if="selectedSlot" class="selected-time">
          已选：{{ activeDate }} {{ selectedSlot.start }} - {{ selectedSlot.end }}
        </view>
      </view>

      <!-- 服务地址 -->
      <view class="section">
        <view class="section-title">服务地址</view>
        <view v-if="addressList.length" class="address-list">
          <view
            v-for="addr in addressList"
            :key="addr.id"
            class="address-item"
            :class="{ 'address-item--selected': selectedAddressId === addr.id }"
            @tap="handleAddressTap(addr)"
          >
            <view class="address-check">
              <text v-if="selectedAddressId === addr.id" class="check-icon">✓</text>
            </view>
            <view class="address-info">
              <view class="address-row-1">
                <text class="address-name">{{ addr.name }}</text>
                <text class="address-mobile">{{ addr.mobile }}</text>
                <text v-if="addr.isDefault === 1" class="address-default">默认</text>
              </view>
              <text class="address-text">{{ addressText(addr) }}</text>
            </view>
          </view>
        </view>
        <view v-else class="address-empty">
          <text class="empty-text">暂无地址，请先添加</text>
        </view>
      </view>
    </view>

    <!-- Step 3: 确认支付 -->
    <view v-if="currentStep === 3" class="step-content">
      <!-- 订单确认卡 -->
      <view class="confirm-card">
        <view class="confirm-row">
          <text class="confirm-label">技师</text>
          <text class="confirm-value">{{ detail?.name }}</text>
        </view>
        <view class="confirm-row">
          <text class="confirm-label">服务</text>
          <text class="confirm-value">{{ selectedService?.name }} {{ selectedService?.durationMin }}min</text>
        </view>
        <view class="confirm-row">
          <text class="confirm-label">时间</text>
          <text class="confirm-value">{{ activeDate }} {{ selectedSlot?.start }}</text>
        </view>
        <view class="confirm-row">
          <text class="confirm-label">地址</text>
          <text class="confirm-value address-confirm">{{ addressText(selectedAddress!) }}</text>
        </view>
        <view v-if="userRemark" class="confirm-row">
          <text class="confirm-label">备注</text>
          <text class="confirm-value">{{ userRemark }}</text>
        </view>
      </view>

      <!-- 费用明细 -->
      <view class="fee-card">
        <view class="section-title">费用明细</view>
        <view v-if="calcLoading" class="fee-loading">
          试算中...
        </view>
        <template v-else-if="calcResult">
          <view class="fee-row">
            <text class="fee-label">服务费</text>
            <text class="fee-value">¥{{ formatPrice(calcResult.amount) }}</text>
          </view>
          <view class="fee-row">
            <text class="fee-label">出行费</text>
            <text class="fee-value">¥{{ formatPrice(calcResult.travelFee) }}</text>
          </view>
          <view class="fee-row">
            <text class="fee-label">优惠</text>
            <text class="fee-value fee-value--discount">-¥{{ formatPrice(calcResult.discountAmount) }}</text>
          </view>
          <view class="fee-row fee-row--total">
            <text class="fee-label">实付</text>
            <text class="fee-value fee-value--total">¥{{ formatPrice(calcResult.payAmount) }}</text>
          </view>
        </template>
      </view>

      <!-- 服务保障 -->
      <view class="guarantee-section">
        <view class="guarantee-item">
          <text class="guarantee-icon">🛡️</text>
          <text class="guarantee-text">爽约包退</text>
        </view>
        <view class="guarantee-item">
          <text class="guarantee-icon">🔒</text>
          <text class="guarantee-text">信息加密</text>
        </view>
        <view class="guarantee-item">
          <text class="guarantee-icon">📡</text>
          <text class="guarantee-text">轨迹追踪</text>
        </view>
      </view>

      <!-- 协议 -->
      <view class="agreement-row" @tap="agreed = !agreed">
        <view class="agreement-check" :class="{ 'agreement-check--checked': agreed }">
          <text v-if="agreed" class="check-icon">✓</text>
        </view>
        <text class="agreement-text">我已阅读并同意《用户服务协议》《隐私政策》</text>
      </view>
    </view>

    <!-- 底部安全距离 -->
    <view class="bottom-placeholder" />

    <!-- 底悬浮 CTA -->
    <view class="bottom-bar">
      <view v-if="currentStep === 1" class="bottom-info">
        <text class="bottom-price">
          {{ minPrice !== null ? `¥${formatPrice(minPrice)} 起` : '' }}
        </text>
      </view>
      <view v-else-if="currentStep === 2" class="bottom-info">
        <text class="bottom-hint">{{ selectedSlot ? `${activeDate} ${selectedSlot.start}` : '请选择时间' }}</text>
      </view>
      <view v-else-if="currentStep === 3 && calcResult" class="bottom-info">
        <text class="bottom-price">¥{{ formatPrice(calcResult.payAmount) }}</text>
      </view>

      <view v-if="currentStep < 3" class="bottom-btn" @tap="currentStep === 1 ? goToStep2() : goToStep3()">
        <text class="btn-text">下一步</text>
      </view>
      <view
        v-else
        class="bottom-btn"
        :class="{ 'bottom-btn--disabled': !canSubmit }"
        @tap="handleSubmit"
      >
        <text class="btn-text">{{ submitting ? '提交中...' : '确认支付' }}</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.create-page {
  min-height: 100vh;
  background: #f5f6f8;
}

// A 顶栏
.nav-bar {
  display: flex;
  align-items: center;
  height: 88rpx;
  padding: 0 24rpx;
  padding-top: env(safe-area-inset-top);
  background: #fff;

  .nav-back {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 64rpx;
    height: 64rpx;

    .back-icon {
      font-size: 48rpx;
      font-weight: 300;
      color: #333;
    }
  }

  .nav-title {
    flex: 1;
    font-size: 32rpx;
    font-weight: 600;
    color: #1a1a1a;
    text-align: center;
  }

  .nav-right {
    width: 64rpx;
  }
}

// Stepper
.stepper {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24rpx 40rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;

  .step {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 6rpx;

    .step-dot {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 48rpx;
      height: 48rpx;
      font-size: 24rpx;
      font-weight: 700;
      color: #ccc;
      background: #f5f6f8;
      border-radius: 50%;
    }

    .step-label {
      font-size: 22rpx;
      color: #999;
    }

    &--active .step-dot {
      color: #fff;
      background: #0c6b50;
    }

    &--active .step-label {
      color: #0c6b50;
      font-weight: 600;
    }

    &--done .step-dot {
      color: #fff;
      background: #52c41a;
    }
  }

  .step-line {
    width: 80rpx;
    height: 4rpx;
    margin: 0 16rpx;
    margin-bottom: 28rpx;
    background: #eee;

    &--done {
      background: #52c41a;
    }
  }
}

// Step 内容
.step-content {
  padding: 20rpx 24rpx;
}

// 技师简卡
.therapist-brief {
  display: flex;
  align-items: center;
  padding: 24rpx;
  margin-bottom: 20rpx;
  background: #fff;
  border-radius: 20rpx;

  .brief-avatar {
    width: 96rpx;
    height: 96rpx;
    margin-right: 20rpx;
    border-radius: 16rpx;
  }

  .brief-info {
    .brief-name {
      font-size: 30rpx;
      font-weight: 600;
      color: #1a1a1a;
    }

    .brief-meta {
      display: block;
      margin-top: 8rpx;
      font-size: 24rpx;
      color: #999;
    }
  }
}

// 通用 section
.section {
  margin-bottom: 20rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 20rpx;

  .section-title {
    font-size: 30rpx;
    font-weight: 700;
    color: #1a1a1a;
    margin-bottom: 20rpx;
  }
}

// 服务选项
.service-list {
  .service-option {
    display: flex;
    align-items: center;
    padding: 20rpx;
    margin-bottom: 12rpx;
    background: #f8f9fa;
    border: 2rpx solid transparent;
    border-radius: 16rpx;

    &:last-child {
      margin-bottom: 0;
    }

    &--selected {
      background: #e8f5ef;
      border-color: #0c6b50;
    }

    .service-check {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 40rpx;
      height: 40rpx;
      margin-right: 16rpx;
      border: 3rpx solid #ddd;
      border-radius: 50%;

      .check-icon {
        font-size: 24rpx;
        font-weight: 700;
        color: #fff;
      }
    }

    &--selected .service-check {
      background: #0c6b50;
      border-color: #0c6b50;
    }

    .service-detail {
      flex: 1;

      .service-name {
        font-size: 28rpx;
        font-weight: 600;
        color: #333;
      }

      .service-meta {
        display: block;
        margin-top: 4rpx;
        font-size: 22rpx;
        color: #999;
      }
    }

    .service-price {
      font-size: 30rpx;
      font-weight: 700;
      color: #e8730c;
    }
  }
}

// 备注
.remark-input-wrap {
  .remark-input {
    width: 100%;
    min-height: 100rpx;
    padding: 16rpx;
    font-size: 26rpx;
    line-height: 1.5;
    color: #333;
    background: #f8f9fa;
    border-radius: 12rpx;
  }
}

// 日期
.day-scroll {
  width: 100%;
}

.day-list {
  display: flex;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.day-item {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 110rpx;
  height: 90rpx;
  background: #f5f6f8;
  border-radius: 12rpx;

  .day-label {
    font-size: 26rpx;
    font-weight: 600;
    color: #333;
  }

  .day-sub {
    margin-top: 4rpx;
    font-size: 20rpx;
    color: #999;
  }

  &--active {
    background: #0c6b50;

    .day-label {
      color: #fff;
    }

    .day-sub {
      color: rgba(255, 255, 255, 0.8);
    }
  }
}

// 时段
.slot-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.slot-item {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 140rpx;
  height: 72rpx;
  border-radius: 12rpx;

  .slot-time {
    font-size: 26rpx;
    font-weight: 600;
  }

  &--available {
    background: #e8f5ef;
    border: 2rpx solid #0c6b50;

    .slot-time {
      color: #0c6b50;
    }
  }

  &--selected {
    background: #0c6b50;
    border: 2rpx solid #0c6b50;

    .slot-time {
      color: #fff;
    }
  }

  &--taken {
    background: #f5f5f5;
    border: 2rpx solid #eee;

    .slot-time {
      color: #ccc;
    }
  }
}

.schedule-status {
  padding: 30rpx 0;
  font-size: 26rpx;
  color: #999;
  text-align: center;
}

.selected-time {
  margin-top: 16rpx;
  padding: 12rpx 20rpx;
  font-size: 24rpx;
  color: #0c6b50;
  background: #e8f5ef;
  border-radius: 8rpx;
}

// 地址
.address-list {
  .address-item {
    display: flex;
    align-items: flex-start;
    padding: 20rpx;
    margin-bottom: 12rpx;
    background: #f8f9fa;
    border: 2rpx solid transparent;
    border-radius: 16rpx;

    &:last-child {
      margin-bottom: 0;
    }

    &--selected {
      background: #e8f5ef;
      border-color: #0c6b50;
    }

    .address-check {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 40rpx;
      height: 40rpx;
      margin-right: 16rpx;
      margin-top: 4rpx;
      border: 3rpx solid #ddd;
      border-radius: 50%;

      .check-icon {
        font-size: 24rpx;
        font-weight: 700;
        color: #fff;
      }
    }

    &--selected .address-check {
      background: #0c6b50;
      border-color: #0c6b50;
    }

    .address-info {
      flex: 1;

      .address-row-1 {
        display: flex;
        align-items: center;
        gap: 12rpx;

        .address-name {
          font-size: 28rpx;
          font-weight: 600;
          color: #333;
        }

        .address-mobile {
          font-size: 24rpx;
          color: #999;
        }

        .address-default {
          padding: 2rpx 10rpx;
          font-size: 18rpx;
          color: #0c6b50;
          background: #e8f5ef;
          border-radius: 6rpx;
        }
      }

      .address-text {
        display: block;
        margin-top: 8rpx;
        font-size: 24rpx;
        line-height: 1.5;
        color: #666;
      }
    }
  }
}

.address-empty {
  padding: 40rpx 0;
  text-align: center;

  .empty-text {
    font-size: 26rpx;
    color: #999;
  }
}

// Step 3 确认卡
.confirm-card {
  margin-bottom: 20rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 20rpx;

  .confirm-row {
    display: flex;
    padding: 12rpx 0;

    .confirm-label {
      flex-shrink: 0;
      width: 120rpx;
      font-size: 26rpx;
      color: #999;
    }

    .confirm-value {
      flex: 1;
      font-size: 26rpx;
      color: #333;
    }

    .address-confirm {
      line-height: 1.5;
    }
  }
}

// 费用卡
.fee-card {
  margin-bottom: 20rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 20rpx;

  .fee-loading {
    padding: 30rpx 0;
    font-size: 26rpx;
    color: #999;
    text-align: center;
  }

  .fee-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10rpx 0;

    .fee-label {
      font-size: 26rpx;
      color: #666;
    }

    .fee-value {
      font-size: 26rpx;
      color: #333;
    }

    .fee-value--discount {
      color: #52c41a;
    }

    &--total {
      padding-top: 20rpx;
      margin-top: 10rpx;
      border-top: 1rpx solid #f0f0f0;

      .fee-label {
        font-size: 28rpx;
        font-weight: 600;
        color: #1a1a1a;
      }

      .fee-value--total {
        font-size: 36rpx;
        font-weight: 700;
        color: #e8730c;
      }
    }
  }
}

// 保障
.guarantee-section {
  display: flex;
  justify-content: space-around;
  margin-bottom: 20rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 20rpx;

  .guarantee-item {
    display: flex;
    align-items: center;
    gap: 8rpx;

    .guarantee-icon {
      font-size: 28rpx;
    }

    .guarantee-text {
      font-size: 24rpx;
      color: #666;
    }
  }
}

// 协议
.agreement-row {
  display: flex;
  align-items: center;
  padding: 24rpx;

  .agreement-check {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 36rpx;
    height: 36rpx;
    margin-right: 12rpx;
    border: 3rpx solid #ddd;
    border-radius: 50%;

    .check-icon {
      font-size: 22rpx;
      font-weight: 700;
      color: #fff;
    }

    &--checked {
      background: #0c6b50;
      border-color: #0c6b50;
    }
  }

  .agreement-text {
    font-size: 24rpx;
    color: #666;
  }
}

.bottom-placeholder {
  height: 160rpx;
}

// 底悬浮
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 16rpx 32rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);

  .bottom-info {
    flex: 1;

    .bottom-price {
      font-size: 36rpx;
      font-weight: 700;
      color: #e8730c;
    }

    .bottom-hint {
      font-size: 26rpx;
      color: #666;
    }
  }

  .bottom-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 280rpx;
    height: 88rpx;
    background: linear-gradient(135deg, #0c6b50, #084b39);
    border-radius: 44rpx;

    .btn-text {
      font-size: 30rpx;
      font-weight: 700;
      color: #fff;
    }

    &--disabled {
      opacity: 0.5;
    }
  }
}
</style>