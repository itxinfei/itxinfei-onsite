<script lang="ts" setup>
import type { IScheduleDay, IScheduleSlot, ITherapistDetail, ITherapistService } from '@/api/types/therapist'
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { getTherapistDetail, getTherapistSchedule, getTherapistServices, toggleFavorite } from '@/api/therapist'
import { formatPrice } from '@/utils'

defineOptions({ name: 'TherapistDetail' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '技师详情',
  },
})

// ============ 常量 ============
const LEVEL_LABELS: Record<number, string> = { 1: '新人', 2: '资深', 3: '专家', 4: '金牌' }
const ONLINE_STATUS: Record<number, { label: string, color: string }> = {
  0: { label: '离线', color: '#c0c4cc' },
  1: { label: '空闲', color: '#52c41a' },
  2: { label: '服务中', color: '#faad14' },
  3: { label: '忙碌', color: '#ff4d4f' },
}

// ============ 状态 ============
const therapistId = ref('')
const detail = ref<ITherapistDetail | null>(null)
const services = ref<ITherapistService[]>([])
const schedule = ref<IScheduleDay | null>(null)
const loading = ref(false)
const scheduleLoading = ref(false)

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
const activeDate = ref('')

// 最低价（CTA 显示）
const minPrice = computed(() => {
  if (!services.value.length)
    return null
  const prices = services.value.map(s => Number(s.effectivePrice)).filter(p => p > 0)
  return prices.length ? Math.min(...prices) : null
})

// ============ 数据加载 ============
async function loadDetail() {
  loading.value = true
  try {
    detail.value = await getTherapistDetail(therapistId.value)
  }
  catch (e) {
    console.error('技师详情加载失败:', e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

async function loadServices() {
  try {
    services.value = await getTherapistServices(therapistId.value)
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

// ============ 交互 ============
function handleBack() {
  uni.navigateBack()
}

async function handleFavorite() {
  if (!detail.value)
    return
  try {
    const res = await toggleFavorite(therapistId.value)
    detail.value.isFavorite = res.favorited
    uni.showToast({ title: res.favorited ? '已收藏' : '已取消收藏', icon: 'none' })
  }
  catch (e) {
    console.error('收藏操作失败:', e)
  }
}

function handleDayTap(date: string) {
  if (activeDate.value === date)
    return
  activeDate.value = date
  loadSchedule(date)
}

function handleSlotTap(slot: IScheduleSlot) {
  if (slot.available !== 1)
    return
  // 跳转预约下单页，预填技师+日期+时段
  const svc = services.value[0]
  const params = new URLSearchParams({
    therapistId: therapistId.value,
    appointDate: activeDate.value,
    appointTime: slot.start,
  })
  if (svc) {
    params.set('serviceId', svc.serviceId)
    params.set('serviceName', svc.name)
    params.set('duration', String(svc.durationMin))
    params.set('price', svc.effectivePrice)
  }
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

function handleImTap() {
  uni.showToast({ title: '预约后可联系', icon: 'none' })
}

function handleBookTap() {
  // 点击底悬浮 CTA，不带预选时段
  const svc = services.value[0]
  const params = new URLSearchParams({ therapistId: therapistId.value })
  if (svc) {
    params.set('serviceId', svc.serviceId)
    params.set('serviceName', svc.name)
    params.set('duration', String(svc.durationMin))
    params.set('price', svc.effectivePrice)
  }
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

function handleServiceTap(svc: ITherapistService) {
  const params = new URLSearchParams({
    therapistId: therapistId.value,
    serviceId: svc.serviceId,
    serviceName: svc.name,
    duration: String(svc.durationMin),
    price: svc.effectivePrice,
  })
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

// ============ 工具函数 ============
function avatarUrl(avatar: string | null | undefined): string {
  return avatar || '/static/images/default-avatar.png'
}

function levelLabel(level: number): string {
  return LEVEL_LABELS[level] || ''
}

function onlineInfo(status: number) {
  return ONLINE_STATUS[status] || ONLINE_STATUS[0]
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
  if (!options?.id) {
    uni.showToast({ title: '参数错误', icon: 'none' })
    setTimeout(() => uni.navigateBack(), 1000)
    return
  }
  therapistId.value = options.id
  activeDate.value = formatDate(new Date())
  loadDetail()
  loadServices()
  loadSchedule(activeDate.value)
})
</script>

<template>
  <view class="detail-page">
    <!-- A 顶栏 -->
    <view class="nav-bar">
      <view class="nav-back" @tap="handleBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="nav-title">技师详情</text>
      <view class="nav-fav" @tap="handleFavorite">
        <text class="fav-icon" :class="{ 'fav-icon--active': detail?.isFavorite }">
          {{ detail?.isFavorite ? '★' : '☆' }}
        </text>
      </view>
    </view>

    <!-- 加载中 -->
    <view v-if="loading && !detail" class="page-loading">
      <text>加载中...</text>
    </view>

    <template v-else-if="detail">
      <!-- ① 基本信息区 -->
      <view class="hero-section">
        <view class="hero-main">
          <view class="hero-avatar-wrap">
            <image :src="avatarUrl(detail.avatar)" mode="aspectFill" class="hero-avatar" />
            <view class="online-dot" :style="{ background: onlineInfo(detail.onlineStatus).color }" />
          </view>
          <view class="hero-info">
            <view class="hero-name-row">
              <text class="hero-name">{{ detail.name }}</text>
              <text v-if="levelLabel(detail.level)" class="hero-level">{{ levelLabel(detail.level) }}</text>
              <view class="hero-online-tag" :style="{ color: onlineInfo(detail.onlineStatus).color }">
                {{ onlineInfo(detail.onlineStatus).label }}
              </view>
            </view>
            <view class="hero-rating-row">
              <text class="rating-star">⭐</text>
              <text class="rating-value">{{ detail.rating }}</text>
              <text class="rating-count">{{ detail.ratingCount }} 条评价</text>
            </view>
            <view class="hero-stats">
              <view class="stat-item">
                <text class="stat-num">{{ detail.workYears }}年</text>
                <text class="stat-label">从业</text>
              </view>
              <view class="stat-divider" />
              <view class="stat-item">
                <text class="stat-num">{{ detail.totalOrders }}</text>
                <text class="stat-label">接单</text>
              </view>
              <view class="stat-divider" />
              <view class="stat-item">
                <text class="stat-num">{{ detail.monthOrders }}</text>
                <text class="stat-label">本月</text>
              </view>
            </view>
          </view>
        </view>

        <!-- 认证徽章 -->
        <view class="auth-badges">
          <view class="auth-badge" :class="{ 'auth-badge--ok': detail.authFace }">
            <text class="auth-icon">{{ detail.authFace ? '✅' : '⬜' }}</text>
            <text class="auth-text">人脸认证</text>
          </view>
          <view class="auth-badge" :class="{ 'auth-badge--ok': detail.authHealth }">
            <text class="auth-icon">{{ detail.authHealth ? '✅' : '⬜' }}</text>
            <text class="auth-text">健康证</text>
          </view>
          <view class="auth-badge" :class="{ 'auth-badge--ok': detail.authSkill }">
            <text class="auth-icon">{{ detail.authSkill ? '✅' : '⬜' }}</text>
            <text class="auth-text">技能证</text>
          </view>
        </view>

        <!-- 个人简介 -->
        <view v-if="detail.intro" class="hero-intro">
          <text class="intro-text">{{ detail.intro }}</text>
        </view>

        <!-- 标签 -->
        <view v-if="detail.tags.length" class="hero-tags">
          <text v-for="tag in detail.tags" :key="tag" class="hero-tag">{{ tag }}</text>
        </view>
      </view>

      <!-- ④ 擅长项目 -->
      <view v-if="services.length" class="service-section">
        <view class="section-header">
          <text class="section-title">擅长项目</text>
          <text class="section-count">{{ services.length }} 项</text>
        </view>
        <view class="service-list">
          <view
            v-for="svc in services"
            :key="svc.serviceId"
            class="service-card"
            @tap="handleServiceTap(svc)"
          >
            <view class="service-info">
              <text class="service-name">{{ svc.name }}</text>
              <text class="service-duration">{{ svc.durationMin }} 分钟</text>
            </view>
            <view class="service-price-wrap">
              <text class="service-price">¥{{ formatPrice(svc.effectivePrice) }}</text>
              <text class="service-action">预约 ›</text>
            </view>
          </view>
        </view>
      </view>

      <!-- ⑥ 可约时段 -->
      <view class="schedule-section">
        <view class="section-header">
          <text class="section-title">可约时段</text>
        </view>
        <!-- 日期切片 -->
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
        <!-- 时段格 -->
        <view v-if="scheduleLoading" class="schedule-loading">
          加载中...
        </view>
        <view v-else-if="schedule?.slots?.length" class="slot-grid">
          <view
            v-for="slot in schedule.slots"
            :key="slot.start"
            class="slot-item"
            :class="{
              'slot-item--available': slot.available === 1,
              'slot-item--taken': slot.available !== 1,
            }"
            @tap="handleSlotTap(slot)"
          >
            <text class="slot-time">{{ slot.start }}</text>
            <text v-if="slot.available !== 1" class="slot-taken-text">已约</text>
          </view>
        </view>
        <view v-else class="schedule-empty">
          当日暂无可约时段
        </view>
      </view>

      <!-- 底部安全距离 -->
      <view class="bottom-placeholder" />
    </template>

    <!-- ⑦ 底悬浮 CTA -->
    <view class="bottom-cta">
      <view class="cta-im" @tap="handleImTap">
        <text class="im-icon">💬</text>
        <text class="im-text">IM</text>
      </view>
      <view class="cta-book" @tap="handleBookTap">
        <text class="cta-book-text">
          立即预约<template v-if="minPrice !== null"> ¥{{ formatPrice(minPrice) }} 起</template>
        </text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.detail-page {
  min-height: 100vh;
  background: #f5f6f8;
  padding-bottom: 0;
}

// A 顶栏
.nav-bar {
  display: flex;
  align-items: center;
  height: 88rpx;
  padding: 0 24rpx;
  padding-top: env(safe-area-inset-top);
  background: #fff;
  position: sticky;
  top: 0;
  z-index: 10;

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

  .nav-fav {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 64rpx;
    height: 64rpx;

    .fav-icon {
      font-size: 40rpx;
      color: #ccc;

      &--active {
        color: #f5a623;
      }
    }
  }
}

.page-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 400rpx;
  font-size: 28rpx;
  color: #999;
}

// ① 基本信息区
.hero-section {
  padding: 32rpx;
  background: #fff;

  .hero-main {
    display: flex;

    .hero-avatar-wrap {
      position: relative;
      flex-shrink: 0;
      margin-right: 24rpx;

      .hero-avatar {
        width: 160rpx;
        height: 160rpx;
        border-radius: 24rpx;
      }

      .online-dot {
        position: absolute;
        right: 6rpx;
        bottom: 6rpx;
        width: 24rpx;
        height: 24rpx;
        border: 4rpx solid #fff;
        border-radius: 50%;
      }
    }

    .hero-info {
      flex: 1;
      min-width: 0;

      .hero-name-row {
        display: flex;
        align-items: center;
        gap: 12rpx;

        .hero-name {
          font-size: 36rpx;
          font-weight: 700;
          color: #1a1a1a;
        }

        .hero-level {
          padding: 4rpx 14rpx;
          font-size: 22rpx;
          color: #b8860b;
          background: #fef6e0;
          border-radius: 8rpx;
        }

        .hero-online-tag {
          margin-left: auto;
          font-size: 24rpx;
          font-weight: 600;
        }
      }

      .hero-rating-row {
        display: flex;
        align-items: center;
        gap: 8rpx;
        margin-top: 12rpx;

        .rating-star {
          font-size: 26rpx;
        }

        .rating-value {
          font-size: 32rpx;
          font-weight: 700;
          color: #f5a623;
        }

        .rating-count {
          font-size: 24rpx;
          color: #999;
        }
      }

      .hero-stats {
        display: flex;
        align-items: center;
        margin-top: 16rpx;

        .stat-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 0 20rpx;

          .stat-num {
            font-size: 28rpx;
            font-weight: 700;
            color: #333;
          }

          .stat-label {
            margin-top: 4rpx;
            font-size: 20rpx;
            color: #999;
          }
        }

        .stat-divider {
          width: 1rpx;
          height: 40rpx;
          background: #eee;
        }
      }
    }
  }

  .auth-badges {
    display: flex;
    gap: 24rpx;
    margin-top: 24rpx;
    padding-top: 24rpx;
    border-top: 1rpx solid #f5f5f5;

    .auth-badge {
      display: flex;
      align-items: center;
      gap: 6rpx;

      .auth-icon {
        font-size: 24rpx;
      }

      .auth-text {
        font-size: 22rpx;
        color: #999;
      }

      &--ok .auth-text {
        color: #0c6b50;
        font-weight: 500;
      }
    }
  }

  .hero-intro {
    margin-top: 20rpx;

    .intro-text {
      font-size: 26rpx;
      line-height: 1.6;
      color: #666;
    }
  }

  .hero-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 12rpx;
    margin-top: 16rpx;

    .hero-tag {
      padding: 6rpx 16rpx;
      font-size: 22rpx;
      color: #0c6b50;
      background: #e8f5ef;
      border-radius: 8rpx;
    }
  }
}

// 通用 section header
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx 32rpx 20rpx;

  .section-title {
    font-size: 32rpx;
    font-weight: 700;
    color: #1a1a1a;
  }

  .section-count {
    font-size: 24rpx;
    color: #999;
  }
}

// ④ 擅长项目
.service-section {
  margin-top: 20rpx;
  background: #fff;

  .service-list {
    padding: 0 32rpx 32rpx;
  }

  .service-card {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 24rpx;
    margin-bottom: 16rpx;
    background: #f8f9fa;
    border-radius: 16rpx;

    &:last-child {
      margin-bottom: 0;
    }

    .service-info {
      .service-name {
        font-size: 30rpx;
        font-weight: 600;
        color: #333;
      }

      .service-duration {
        display: block;
        margin-top: 6rpx;
        font-size: 24rpx;
        color: #999;
      }
    }

    .service-price-wrap {
      text-align: right;

      .service-price {
        font-size: 32rpx;
        font-weight: 700;
        color: #e8730c;
      }

      .service-action {
        display: block;
        margin-top: 4rpx;
        font-size: 22rpx;
        color: #0c6b50;
      }
    }
  }
}

// ⑥ 可约时段
.schedule-section {
  margin-top: 20rpx;
  background: #fff;

  .day-scroll {
    width: 100%;
  }

  .day-list {
    display: flex;
    gap: 16rpx;
    padding: 0 32rpx 20rpx;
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

  .slot-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 16rpx;
    padding: 0 32rpx 32rpx;
  }

  .slot-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 140rpx;
    height: 72rpx;
    border-radius: 12rpx;

    .slot-time {
      font-size: 26rpx;
      font-weight: 600;
    }

    .slot-taken-text {
      font-size: 18rpx;
    }

    &--available {
      background: #e8f5ef;
      border: 2rpx solid #0c6b50;

      .slot-time {
        color: #0c6b50;
      }
    }

    &--taken {
      background: #f5f5f5;
      border: 2rpx solid #eee;

      .slot-time {
        color: #ccc;
      }

      .slot-taken-text {
        color: #ccc;
      }
    }
  }

  .schedule-loading,
  .schedule-empty {
    padding: 40rpx 0;
    font-size: 26rpx;
    color: #999;
    text-align: center;
  }
}

.bottom-placeholder {
  height: 160rpx;
}

// ⑦ 底悬浮 CTA
.bottom-cta {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 16rpx 32rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);

  .cta-im {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 100rpx;
    height: 88rpx;
    background: #f5f6f8;
    border-radius: 16rpx;

    .im-icon {
      font-size: 32rpx;
    }

    .im-text {
      margin-top: 2rpx;
      font-size: 20rpx;
      color: #999;
    }
  }

  .cta-book {
    flex: 1;
    height: 88rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #0c6b50, #084b39);
    border-radius: 44rpx;

    .cta-book-text {
      font-size: 32rpx;
      font-weight: 700;
      color: #fff;
    }
  }
}
</style>