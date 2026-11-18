<script lang="ts" setup>
import type { ITherapistListItem } from '@/api/types/therapist'
import { onLoad, onReachBottom } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { getTherapistList } from '@/api/therapist'
import { formatPrice } from '@/utils'

defineOptions({ name: 'TherapistList' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '技师列表',
    enablePullDownRefresh: true,
  },
})

// ============ 常量 ============
const CITY_WUHAN = 420100

const SORT_OPTIONS = [
  { key: 'rating', label: '综合' },
  { key: 'distance', label: '距离' },
  { key: 'orders', label: '接单量' },
] as const

const LEVEL_OPTIONS = [
  { key: 0, label: '不限' },
  { key: 1, label: '新人' },
  { key: 2, label: '资深' },
  { key: 3, label: '专家' },
  { key: 4, label: '金牌' },
]

const GENDER_OPTIONS = [
  { key: 0, label: '不限' },
  { key: 1, label: '男' },
  { key: 2, label: '女' },
]

const LEVEL_LABELS: Record<number, string> = { 1: '新人', 2: '资深', 3: '专家', 4: '金牌' }

// ============ 状态 ============
const pageTitle = ref('找技师')
const activeSort = ref<string>('rating')
const activeLevel = ref(0)
const activeGender = ref(0)

const list = ref<ITherapistListItem[]>([])
const pageNum = ref(1)
const pageSize = 10
const total = ref(0)
const loading = ref(false)
const finished = computed(() => list.value.length >= total.value && total.value > 0)
const empty = computed(() => !loading.value && list.value.length === 0)

// ============ 数据加载 ============
async function loadList(reset = false) {
  if (loading.value)
    return
  loading.value = true
  if (reset) {
    pageNum.value = 1
    list.value = []
  }
  try {
    const res = await getTherapistList({
      cityId: CITY_WUHAN,
      sort: activeSort.value as 'distance' | 'rating' | 'orders',
      level: activeLevel.value || undefined,
      gender: activeGender.value || undefined,
      pageNum: pageNum.value,
      pageSize,
    })
    const items = res.list || []
    if (reset) {
      list.value = items
    }
    else {
      list.value.push(...items)
    }
    total.value = res.total || 0
  }
  catch (e) {
    console.error('技师列表加载失败:', e)
    uni.showToast({ title: '加载失败，请重试', icon: 'none' })
  }
  finally {
    loading.value = false
  }
}

// ============ 交互 ============
function handleSortChange(key: string) {
  if (activeSort.value === key)
    return
  activeSort.value = key
  uni.pageScrollTo({ scrollTop: 0, duration: 200 })
  loadList(true)
}

function handleLevelChange(key: number) {
  if (activeLevel.value === key)
    return
  activeLevel.value = key
  loadList(true)
}

function handleGenderChange(key: number) {
  if (activeGender.value === key)
    return
  activeGender.value = key
  loadList(true)
}

function handleTherapistTap(item: ITherapistListItem) {
  uni.navigateTo({ url: `/pages/therapist/detail?id=${item.id}` })
}

function handleBookTap(item: ITherapistListItem) {
  // 取第一个服务项目预选
  const svc = item.services?.[0]
  const params = new URLSearchParams({ therapistId: item.id })
  if (svc) {
    params.set('serviceId', svc.serviceId)
    params.set('serviceName', svc.name)
    params.set('duration', String(svc.duration))
    params.set('price', svc.price)
  }
  uni.navigateTo({ url: `/pages/order/create?${params.toString()}` })
}

function handleBack() {
  uni.navigateBack()
}

// ============ 工具函数 ============
function avatarUrl(avatar: string | null | undefined): string {
  return avatar || '/static/images/default-avatar.png'
}

function levelLabel(level: number): string {
  return LEVEL_LABELS[level] || ''
}

function distanceText(distance: number | null): string {
  if (distance === null || distance === undefined)
    return ''
  return distance < 1 ? `${Math.round(distance * 1000)}m` : `${distance}km`
}

// ============ 生命周期 ============
onLoad((options) => {
  if (options?.categoryName)
    pageTitle.value = decodeURIComponent(options.categoryName)
  if (options?.sort)
    activeSort.value = options.sort
  loadList(true)
})

onReachBottom(() => {
  if (!finished.value && !loading.value) {
    pageNum.value++
    loadList()
  }
})
</script>

<template>
  <view class="therapist-list-page">
    <!-- A 顶栏 -->
    <view class="nav-bar">
      <view class="nav-back" @tap="handleBack">
        <text class="back-icon">‹</text>
      </view>
      <text class="nav-title">{{ pageTitle }}</text>
      <view class="nav-right" />
    </view>

    <!-- C 排序条 -->
    <view class="sort-bar">
      <view
        v-for="opt in SORT_OPTIONS"
        :key="opt.key"
        class="sort-item"
        :class="{ 'sort-item--active': activeSort === opt.key }"
        @tap="handleSortChange(opt.key)"
      >
        <text>{{ opt.label }}</text>
      </view>
    </view>

    <!-- D 筛选标签 -->
    <view class="filter-bar">
      <scroll-view scroll-x class="filter-scroll" :show-scrollbar="false">
        <view class="filter-group">
          <text class="filter-label">等级</text>
          <view
            v-for="opt in LEVEL_OPTIONS"
            :key="opt.key"
            class="filter-chip"
            :class="{ 'filter-chip--active': activeLevel === opt.key }"
            @tap="handleLevelChange(opt.key)"
          >
            {{ opt.label }}
          </view>
        </view>
      </scroll-view>
      <scroll-view scroll-x class="filter-scroll" :show-scrollbar="false">
        <view class="filter-group">
          <text class="filter-label">性别</text>
          <view
            v-for="opt in GENDER_OPTIONS"
            :key="opt.key"
            class="filter-chip"
            :class="{ 'filter-chip--active': activeGender === opt.key }"
            @tap="handleGenderChange(opt.key)"
          >
            {{ opt.label }}
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 技师卡列表 -->
    <view class="card-list">
      <view
        v-for="item in list"
        :key="item.id"
        class="therapist-card"
        @tap="handleTherapistTap(item)"
      >
        <!-- 左侧头像 -->
        <view class="card-avatar-wrap">
          <image :src="avatarUrl(item.avatar)" mode="aspectFill" class="card-avatar" />
          <view v-if="item.gender === 2" class="gender-badge gender-badge--female">
            女
          </view>
          <view v-else class="gender-badge gender-badge--male">
            男
          </view>
        </view>

        <!-- 右侧信息 -->
        <view class="card-info">
          <view class="card-row-1">
            <text class="card-name">{{ item.name }}</text>
            <text v-if="levelLabel(item.level)" class="card-level">{{ levelLabel(item.level) }}</text>
            <view class="card-rating">
              <text class="rating-star">⭐</text>
              <text class="rating-value">{{ item.rating }}</text>
            </view>
          </view>

          <view class="card-row-2">
            <text v-if="distanceText(item.distance)" class="card-distance">📍 {{ distanceText(item.distance) }}</text>
            <text v-if="item.tags.length" class="card-tags-text">{{ item.tags.slice(0, 2).join(' · ') }}</text>
          </view>

          <view v-if="item.services?.length" class="card-services">
            <view v-for="svc in item.services.slice(0, 2)" :key="svc.serviceId" class="service-chip">
              <text class="service-name">{{ svc.name }}</text>
              <text class="service-price">¥{{ formatPrice(svc.price) }}</text>
            </view>
          </view>
        </view>

        <!-- 预约按钮 -->
        <view class="card-action" @tap.stop="handleBookTap(item)">
          <text class="action-text">预约</text>
        </view>
      </view>

      <!-- 加载状态 -->
      <view v-if="loading" class="list-status">
        加载中...
      </view>
      <view v-else-if="finished" class="list-status">
        — 已加载全部 {{ total }} 位技师 —
      </view>
      <view v-else-if="empty" class="list-empty">
        <text class="empty-icon">🔍</text>
        <text class="empty-text">暂无符合条件的技师</text>
        <text class="empty-sub">试试切换筛选条件</text>
      </view>
    </view>

    <!-- 底部安全距离 -->
    <view class="bottom-safe" />
  </view>
</template>

<style lang="scss" scoped>
.therapist-list-page {
  min-height: 100vh;
  background: var(--color-page-bg);
}

// A 顶栏
.nav-bar {
  display: flex;
  align-items: center;
  height: 88rpx;
  padding: 0 $space-sm;
  padding-top: env(safe-area-inset-top);
  background: #fff;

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

  .nav-right {
    width: 64rpx;
  }
}

// C 排序条
.sort-bar {
  display: flex;
  height: 80rpx;
  background: #fff;
  border-bottom: 1rpx solid var(--color-rule);

  .sort-item {
    display: flex;
    flex: 1;
    align-items: center;
    justify-content: center;
    font-size: $text-md;
    color: #666;
    position: relative;

    &--active {
      color: var(--color-accent-ink);
      font-weight: 600;

      &::after {
        content: '';
        position: absolute;
        bottom: 4rpx;
        left: 50%;
        transform: translateX(-50%);
        width: 48rpx;
        height: 6rpx;
        background: var(--color-accent-ink);
        border-radius: $radius-2xs;
      }
    }
  }
}

// D 筛选条
.filter-bar {
  padding: $space-xs $space-sm;
  background: #fff;

  .filter-scroll {
    width: 100%;

    &:not(:last-child) {
      margin-bottom: $space-tight;
    }
  }

  .filter-group {
    display: flex;
    align-items: center;
    gap: $space-xs;

    .filter-label {
      flex-shrink: 0;
      font-size: $text-xs;
      color: #999;
    }

    .filter-chip {
      flex-shrink: 0;
      padding: $space-2xs $space-sm;
      font-size: $text-xs;
      color: var(--color-ink-2);
      background: var(--color-page-bg);
      border-radius: $radius-card;

      &--active {
        color: var(--color-accent-ink);
        font-weight: 600;
        background: var(--color-accent-mid);
      }
    }
  }
}

// 技师卡列表
.card-list {
  padding: $space-snug $space-sm;
}

.therapist-card {
  display: flex;
  align-items: center;
  margin-bottom: $space-snug;
  padding: $space-sm;
  background: #fff;
  border-radius: $radius-card;

  .card-avatar-wrap {
    position: relative;
    flex-shrink: 0;
    margin-right: $space-snug;

    .card-avatar {
      width: 120rpx;
      height: 120rpx;
      border-radius: $radius-xs;
    }

    .gender-badge {
      position: absolute;
      right: -8rpx;
      bottom: -8rpx;
      width: 36rpx;
      height: 36rpx;
      font-size: $text-2xs;
      font-weight: 600;
      line-height: 36rpx;
      text-align: center;
      color: #fff;
      border-radius: 50%;
      border: 3rpx solid #fff;

      &--male {
        background: var(--color-gender-male);
      }

      &--female {
        background: var(--color-gender-female);
      }
    }
  }

  .card-info {
    flex: 1;
    min-width: 0;

    .card-row-1 {
      display: flex;
      align-items: center;
      gap: $space-tight;

      .card-name {
        font-size: $text-control;
        font-weight: 600;
        color: var(--color-ink);
      }

      .card-level {
        padding: $space-3xs $space-tight;
        font-size: $text-2xs;
        color: var(--color-gold-ink);
        background: var(--color-gold);
        border-radius: $radius-2xs;
      }

      .card-rating {
        display: flex;
        align-items: center;
        margin-left: auto;

        .rating-star {
          font-size: $text-2xs;
        }

        .rating-value {
          margin-left: $space-3xs;
          font-size: $text-sm;
          font-weight: 700;
          color: var(--color-star);
        }
      }
    }

    .card-row-2 {
      display: flex;
      align-items: center;
      gap: $space-xs;
      margin-top: $space-tight;

      .card-distance {
        font-size: $text-xs;
        color: var(--color-accent-ink);
      }

      .card-tags-text {
        font-size: $text-2xs;
        color: #999;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }

    .card-services {
      display: flex;
      flex-wrap: wrap;
      gap: $space-tight;
      margin-top: $space-tight;

      .service-chip {
        display: flex;
        align-items: center;
        gap: $space-tight;
        padding: $space-tight $space-xs;
        background: var(--color-paper-2);
        border-radius: $radius-2xs;

        .service-name {
          font-size: $text-2xs;
          color: #666;
        }

        .service-price {
          font-size: $text-2xs;
          font-weight: 600;
          color: var(--color-alert-cta);
        }
      }
    }
  }

  .card-action {
    flex-shrink: 0;
    margin-left: $space-xs;
    width: 96rpx;
    height: 64rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, var(--color-accent-ink), var(--color-accent-ink));
    border-radius: $radius-pill;

    .action-text {
      font-size: $text-sm;
      font-weight: 600;
      color: #fff;
    }
  }
}

// 列表状态
.list-status {
  padding: $space-md 0;
  font-size: $text-xs;
  color: #999;
  text-align: center;
}

.list-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: $space-3xl 0;

  .empty-icon {
    font-size: $text-display-xl;
  }

  .empty-text {
    margin-top: $space-snug;
    font-size: $text-control;
    font-weight: 600;
    color: #666;
  }

  .empty-sub {
    margin-top: $space-2xs;
    font-size: $text-xs;
    color: var(--color-rule-strong);
  }
}

.bottom-safe {
  height: 40rpx;
}
</style>