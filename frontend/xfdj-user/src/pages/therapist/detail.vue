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
  0: { label: '离线', color: 'var(--color-rule-strong)' },
  1: { label: '空闲', color: 'var(--color-success)' },
  2: { label: '服务中', color: 'var(--color-star)' },
  3: { label: '忙碌', color: 'var(--color-alert)' },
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
  background: var(--color-page-bg);
  padding-bottom: 0;
}

// A 顶栏
.nav-bar {
  display: flex;
  align-items: center;
  height: 88rpx;
  padding: 0 $space-sm;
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
      font-size: $text-2xl;
      font-weight: 300;
      color: #333;
    }
  }

  .nav-title {
    flex: 1;
    font-size: $text-base;
    font-weight: 600;
    color: var(--color-ink);
    text-align: center;
  }

  .nav-fav {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 64rpx;
    height: 64rpx;

    .fav-icon {
      font-size: $text-xl;
      color: #ccc;

      &--active {
        color: var(--color-star);
      }
    }
  }
}

.page-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 400rpx;
  font-size: $text-md;
  color: #999;
}

// ① 基本信息区
.hero-section {
  padding: $space-md;
  background: #fff;

  .hero-main {
    display: flex;

    .hero-avatar-wrap {
      position: relative;
      flex-shrink: 0;
      margin-right: $space-sm;

      .hero-avatar {
        width: 160rpx;
        height: 160rpx;
        border-radius: $radius-card;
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
        gap: $space-tight;

        .hero-name {
          font-size: $text-lg;
          font-weight: 700;
          color: var(--color-ink);
        }

        .hero-level {
          padding: $space-3xs $space-xs;
          font-size: $text-2xs;
          color: var(--color-gold-ink);
          background: var(--color-gold);
          border-radius: $radius-2xs;
        }

        .hero-online-tag {
          margin-left: auto;
          font-size: $text-xs;
          font-weight: 600;
        }
      }

      .hero-rating-row {
        display: flex;
        align-items: center;
        gap: $space-2xs;
        margin-top: $space-tight;

        .rating-star {
          font-size: $text-sm;
        }

        .rating-value {
          font-size: $text-base;
          font-weight: 700;
          color: var(--color-star);
        }

        .rating-count {
          font-size: $text-xs;
          color: #999;
        }
      }

      .hero-stats {
        display: flex;
        align-items: center;
        margin-top: $space-xs;

        .stat-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 0 $space-snug;

          .stat-num {
            font-size: $text-md;
            font-weight: 700;
            color: #333;
          }

          .stat-label {
            margin-top: $space-3xs;
            font-size: $text-2xs;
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
    gap: $space-sm;
    margin-top: $space-sm;
    padding-top: $space-sm;
    border-top: 1rpx solid var(--color-paper-2);

    .auth-badge {
      display: flex;
      align-items: center;
      gap: $space-tight;

      .auth-icon {
        font-size: $text-xs;
      }

      .auth-text {
        font-size: $text-2xs;
        color: #999;
      }

      &--ok .auth-text {
        color: var(--color-accent-ink);
        font-weight: 500;
      }
    }
  }

  .hero-intro {
    margin-top: $space-snug;

    .intro-text {
      font-size: $text-sm;
      line-height: 1.6;
      color: #666;
    }
  }

  .hero-tags {
    display: flex;
    flex-wrap: wrap;
    gap: $space-tight;
    margin-top: $space-xs;

    .hero-tag {
      padding: $space-tight $space-xs;
      font-size: $text-2xs;
      color: var(--color-accent-ink);
      background: var(--color-accent-mid);
      border-radius: $radius-2xs;
    }
  }
}

// 通用 section header
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: $space-md $space-md $space-snug;

  .section-title {
    font-size: $text-base;
    font-weight: 700;
    color: var(--color-ink);
  }

  .section-count {
    font-size: $text-xs;
    color: #999;
  }
}

// ④ 擅长项目
.service-section {
  margin-top: $space-snug;
  background: #fff;

  .service-list {
    padding: 0 $space-md $space-md;
  }

  .service-card {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: $space-sm;
    margin-bottom: $space-xs;
    background: var(--color-paper-2);
    border-radius: $radius-xs;

    &:last-child {
      margin-bottom: 0;
    }

    .service-info {
      .service-name {
        font-size: $text-control;
        font-weight: 600;
        color: #333;
      }

      .service-duration {
        display: block;
        margin-top: $space-tight;
        font-size: $text-xs;
        color: #999;
      }
    }

    .service-price-wrap {
      text-align: right;

      .service-price {
        font-size: $text-base;
        font-weight: 700;
        color: var(--color-alert-cta);
      }

      .service-action {
        display: block;
        margin-top: $space-3xs;
        font-size: $text-2xs;
        color: var(--color-accent-ink);
      }
    }
  }
}

// ⑥ 可约时段
.schedule-section {
  margin-top: $space-snug;
  background: #fff;

  .day-scroll {
    width: 100%;
  }

  .day-list {
    display: flex;
    gap: $space-xs;
    padding: 0 $space-md $space-snug;
  }

  .day-item {
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 110rpx;
    height: 90rpx;
    background: var(--color-page-bg);
    border-radius: $radius-2xs;

    .day-label {
      font-size: $text-sm;
      font-weight: 600;
      color: #333;
    }

    .day-sub {
      margin-top: $space-3xs;
      font-size: $text-2xs;
      color: #999;
    }

    &--active {
      background: var(--color-accent-ink);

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
    gap: $space-xs;
    padding: 0 $space-md $space-md;
  }

  .slot-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 140rpx;
    height: 72rpx;
    border-radius: $radius-2xs;

    .slot-time {
      font-size: $text-sm;
      font-weight: 600;
    }

    .slot-taken-text {
      font-size: $text-2xs;
    }

    &--available {
      background: var(--color-accent-mid);
      border: 2rpx solid var(--color-accent-ink);

      .slot-time {
        color: var(--color-accent-ink);
      }
    }

    &--taken {
      background: var(--color-paper-2);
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
    padding: $space-lg 0;
    font-size: $text-sm;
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
  gap: $space-snug;
  padding: $space-xs $space-md calc($space-xs + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);

  .cta-im {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 100rpx;
    height: 88rpx;
    background: var(--color-page-bg);
    border-radius: $radius-xs;

    .im-icon {
      font-size: $text-base;
    }

    .im-text {
      margin-top: -3xs;
      font-size: $text-2xs;
      color: #999;
    }
  }

  .cta-book {
    flex: 1;
    height: 88rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, var(--color-accent-ink), var(--color-accent-ink));
    border-radius: $radius-pill;

    .cta-book-text {
      font-size: $text-base;
      font-weight: 700;
      color: #fff;
    }
  }
}
</style>