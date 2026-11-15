<script lang="ts" setup>
import type { IAnnouncement, IBanner, ICategoryNode, ICity, IRecommendTherapist, IReviewFeedItem } from '@/api/types/home'
import type { IPageResult } from '@/api/types/common'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { getBanners, getCategories, getCities, getRecommend, getReviewFeed } from '@/api/home'
import { formatPrice } from '@/utils'

defineOptions({ name: 'Home' })

definePage({
  type: 'home',
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '首页',
    enablePullDownRefresh: true,
  },
})

// ============ 状态 ============
const banners = ref<IBanner[]>([])
const categories = ref<ICategoryNode[]>([])
const city = ref<ICity | null>(null)
const recommendTherapists = ref<IRecommendTherapist[]>([])
const reviewList = ref<IReviewFeedItem[]>([])
const reviewPage = ref(1)
const reviewTotal = ref(0)
const reviewLoading = ref(false)
const hasMoreReviews = computed(() => reviewList.value.length < reviewTotal.value)

// 时段选择（36 §1b：现在 / 30 分钟 / 今晚）
const timeSlots = [
  { key: 'now', label: '现在' },
  { key: '30min', label: '30 分钟' },
  { key: 'tonight', label: '今晚' },
]
const activeSlot = ref('now')

// 搜索框 placeholder 轮播
const searchPlaceholders = ['搜索技师、项目、位置', '搜索肩颈推拿', '搜索附近技师']
const searchPlaceholderIndex = ref(0)
let placeholderTimer: ReturnType<typeof setInterval> | null = null

// ============ 数据加载 ============
async function loadHomeData() {
  const tasks = [
    loadBanners(),
    loadCategories(),
    loadCity(),
    loadRecommend(),
  ]
  await Promise.allSettled(tasks)
  // 评价流依赖 cityId
  if (city.value) {
    reviewPage.value = 1
    reviewList.value = []
    await loadReviews()
  }
}

async function loadBanners() {
  try {
    banners.value = await getBanners()
  }
  catch (e) {
    console.error('Banner 加载失败:', e)
  }
}

async function loadCategories() {
  try {
    categories.value = await getCategories()
  }
  catch (e) {
    console.error('类目加载失败:', e)
  }
}

async function loadCity() {
  try {
    const cities = await getCities()
    // M1 武汉单城，取第一个
    city.value = cities[0] || null
  }
  catch (e) {
    console.error('城市加载失败:', e)
  }
}

async function loadRecommend() {
  try {
    const res = await getRecommend(city.value?.cityId)
    recommendTherapists.value = res.therapists || []
  }
  catch (e) {
    console.error('推荐技师加载失败:', e)
  }
}

async function loadReviews() {
  if (!city.value || reviewLoading.value)
    return
  reviewLoading.value = true
  try {
    const res: IPageResult<IReviewFeedItem> = await getReviewFeed(city.value.cityId, reviewPage.value)
    if (reviewPage.value === 1) {
      reviewList.value = res.list || []
    }
    else {
      reviewList.value.push(...(res.list || []))
    }
    reviewTotal.value = res.total || 0
  }
  catch (e) {
    console.error('评价流加载失败:', e)
  }
  finally {
    reviewLoading.value = false
  }
}

// ============ 生命周期 ============
onLoad(() => {
  loadHomeData()
  // 搜索框 placeholder 轮播（36 §2.1）
  placeholderTimer = setInterval(() => {
    searchPlaceholderIndex.value = (searchPlaceholderIndex.value + 1) % searchPlaceholders.length
  }, 3000)
})

onReachBottom(() => {
  if (hasMoreReviews.value && !reviewLoading.value) {
    reviewPage.value++
    loadReviews()
  }
})

onPullDownRefresh(async () => {
  await loadHomeData()
  uni.stopPullDownRefresh()
})

// ============ 交互 ============
function handleSearchTap() {
  // M1：跳转技师列表页（搜索态）
  uni.navigateTo({ url: '/pages/therapist/list' })
}

function handleCityTap() {
  // 36 §2.1：M1 点击 toast「武汉单城运营中」
  uni.showToast({ title: '武汉单城运营中', icon: 'none' })
}

function handleNotificationTap() {
  uni.switchTab({ url: '/pages/message/list' })
}

function handleOrderTap() {
  uni.switchTab({ url: '/pages/order/list' })
}

function handleSlotTap(key: string) {
  activeSlot.value = key
}

function handleBookNow() {
  // 36 §1b：主 CTA「就近安排技师」→ 技师列表按距离排序
  uni.navigateTo({ url: '/pages/therapist/list?sort=distance' })
}

function handleBannerTap(banner: IBanner) {
  if (banner.linkUrl) {
    uni.navigateTo({ url: banner.linkUrl })
  }
}

function handleCategoryTap(cat: ICategoryNode) {
  // 36 §2.3：金刚区点击 → 技师列表页（M1 tag 仅前端消费，不进请求）
  uni.navigateTo({ url: `/pages/therapist/list?categoryId=${cat.id}` })
}

function handleCouponTap() {
  // 36 §2.3：M1 置灰 toast
  uni.showToast({ title: '卡券功能即将上线', icon: 'none' })
}

function handleTherapistTap(t: IRecommendTherapist) {
  uni.navigateTo({ url: `/pages/therapist/detail?id=${t.id}` })
}

function handleViewAllTherapists() {
  uni.navigateTo({ url: '/pages/therapist/list' })
}

const searchPlaceholder = computed(() => searchPlaceholders[searchPlaceholderIndex.value])

// 金刚区：API 类目（最多 5 个）+ 卡券占位（36 §2.3 M1 置灰）
const kingkongSlots = computed(() => {
  const cats = categories.value.slice(0, 5).map(c => ({ ...c, isCoupon: false }))
  while (cats.length < 5) {
    cats.push({ id: `placeholder-${cats.length}`, name: '敬请期待', icon: '', sortOrder: 0, children: [], isCoupon: false })
  }
  cats.push({ id: 'coupon', name: '我的卡券', icon: '', sortOrder: 99, children: [], isCoupon: true })
  return cats
})

// icon 是否为可渲染的完整 URL（后端返回文件名如 icon-zhong.png 时走 emoji 兜底）
function isIconUrl(icon: string): boolean {
  return !!icon && (icon.startsWith('http') || icon.startsWith('/'))
}

// 技师头像兜底
function avatarUrl(avatar: string | null | undefined): string {
  return avatar || '/static/images/default-avatar.png'
}
</script>

<template>
  <view class="home-page">
    <!-- §1 顶部 3 秒区 -->
    <view class="header">
      <view class="header-top">
        <view class="city-tag" @tap="handleCityTap">
          <text>{{ city?.cityName || '武汉' }}</text>
          <text class="city-arrow">▾</text>
        </view>
        <view class="header-actions">
          <view class="action-icon" @tap="handleNotificationTap">
            <text class="icon-text">🔔</text>
          </view>
          <view class="action-icon" @tap="handleOrderTap">
            <text class="icon-text">📋</text>
          </view>
        </view>
      </view>
      <view class="search-bar" @tap="handleSearchTap">
        <text class="search-icon">🔎</text>
        <text class="search-placeholder">{{ searchPlaceholder }}</text>
      </view>
    </view>

    <!-- §1b 到达时段首屏 -->
    <view class="hero-section">
      <view class="hero-title">
        现在下单，就近技师上门
      </view>
      <view class="hero-subtitle">
        认证技师 · 轨迹全程可见 · 订单含保险
      </view>
      <view class="time-slots">
        <view
          v-for="slot in timeSlots"
          :key="slot.key"
          class="slot-btn"
          :class="{ 'slot-btn--active': activeSlot === slot.key }"
          :aria-pressed="activeSlot === slot.key"
          @tap="handleSlotTap(slot.key)"
        >
          {{ slot.label }}
        </view>
      </view>
      <view class="hero-cta" @tap="handleBookNow">
        就近安排技师
      </view>
      <view class="hero-note">
        基于当前位置就近派单 · 夜间可约
      </view>
    </view>

    <!-- §2 主 Banner -->
    <view v-if="banners.length" class="banner-section">
      <swiper
        class="banner-swiper"
        :autoplay="true"
        :interval="3000"
        :circular="true"
        :indicator-dots="banners.length > 1"
        indicator-color="rgba(255,255,255,0.4)"
        indicator-active-color="#fff"
      >
        <swiper-item v-for="banner in banners" :key="banner.id" @tap="handleBannerTap(banner)">
          <image :src="banner.imageUrl" mode="aspectFill" class="banner-img" />
        </swiper-item>
      </swiper>
    </view>

    <!-- §3 服务金刚区 -->
    <view class="kingkong-section">
      <view class="kingkong-grid">
        <view
          v-for="slot in kingkongSlots"
          :key="slot.id"
          class="kingkong-item"
          :class="{ 'kingkong-item--disabled': slot.isCoupon }"
          @tap="slot.isCoupon ? handleCouponTap() : handleCategoryTap(slot)"
        >
          <view class="kingkong-icon">
            <image v-if="isIconUrl(slot.icon)" :src="slot.icon" mode="aspectFit" class="kk-icon-img" />
            <text v-else class="kk-icon-emoji">{{ slot.isCoupon ? '🎫' : '🧘' }}</text>
          </view>
          <text class="kingkong-name">{{ slot.name }}</text>
          <text v-if="slot.isCoupon" class="kingkong-sub">即将上线</text>
        </view>
      </view>
    </view>

    <!-- §4 速约技师区 -->
    <view v-if="recommendTherapists.length" class="therapist-section">
      <view class="section-header">
        <text class="section-title">离你最近的技师</text>
        <text class="section-more" @tap="handleViewAllTherapists">全部 ›</text>
      </view>
      <scroll-view scroll-x class="therapist-scroll" :show-scrollbar="false">
        <view class="therapist-cards">
          <view
            v-for="t in recommendTherapists"
            :key="t.id"
            class="therapist-card"
            @tap="handleTherapistTap(t)"
          >
            <image :src="avatarUrl(t.avatar)" mode="aspectFill" class="t-avatar" />
            <text class="t-name">{{ t.name }}</text>
            <view class="t-rating">
              <text class="t-star">⭐</text>
              <text class="t-score">{{ t.rating }}</text>
            </view>
            <view class="t-tags">
              <text v-for="tag in t.tags.slice(0, 2)" :key="tag" class="t-tag">{{ tag }}</text>
            </view>
            <view class="t-book-btn">
              立即预约
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- §7 评价瀑布流 -->
    <view class="review-section">
      <view class="section-header">
        <text class="section-title">用户评价</text>
      </view>
      <view v-if="reviewList.length" class="review-list">
        <view v-for="item in reviewList" :key="item.reviewId" class="review-card">
          <view class="review-header">
            <image :src="avatarUrl(item.avatar)" mode="aspectFill" class="r-avatar" />
            <view class="r-info">
              <text class="r-nickname">{{ item.nickname }}</text>
              <view class="r-stars">
                <text v-for="s in 5" :key="s" class="r-star" :class="{ 'r-star--filled': s <= item.star }">★</text>
              </view>
            </view>
            <text class="r-time">{{ item.time }}</text>
          </view>
          <text class="r-content">{{ item.content }}</text>
          <view v-if="item.images.length" class="r-images">
            <image
              v-for="(img, idx) in item.images.slice(0, 3)"
              :key="idx"
              :src="img"
              mode="aspectFill"
              class="r-img"
            />
          </view>
          <view class="r-service">
            <text class="r-service-name">{{ item.service.name }}</text>
            <text class="r-service-price">{{ formatPrice(item.service.price, true) }}</text>
          </view>
        </view>
      </view>
      <view v-else-if="!reviewLoading" class="review-empty">
        暂无评价
      </view>
      <view v-if="reviewLoading" class="review-loading">
        加载中...
      </view>
      <view v-else-if="!hasMoreReviews && reviewList.length" class="review-end">
        — 已加载全部 —
      </view>
    </view>

    <!-- 底部安全距离（TabBar 占位） -->
    <view class="bottom-safe" />
  </view>
</template>

<style lang="scss" scoped>
.home-page {
  min-height: 100vh;
  background: #f5f6f8;
}

// §1 顶部
.header {
  padding: calc(env(safe-area-inset-top) + 20rpx) 32rpx 24rpx;
  background: linear-gradient(180deg, #084b39 0%, #0c6b50 100%);

  .header-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20rpx;

    .city-tag {
      display: flex;
      align-items: center;
      font-size: 30rpx;
      font-weight: 600;
      color: #fff;

      .city-arrow {
        margin-left: 6rpx;
        font-size: 22rpx;
      }
    }

    .header-actions {
      display: flex;
      gap: 24rpx;

      .action-icon {
        .icon-text {
          font-size: 36rpx;
        }
      }
    }
  }

  .search-bar {
    display: flex;
    align-items: center;
    height: 72rpx;
    padding: 0 24rpx;
    background: #fff;
    border-radius: 36rpx;

    .search-icon {
      margin-right: 12rpx;
      font-size: 28rpx;
    }

    .search-placeholder {
      font-size: 28rpx;
      color: #999;
    }
  }
}

// §1b 首屏
.hero-section {
  padding: 48rpx 32rpx 40rpx;
  text-align: center;
  background: linear-gradient(180deg, #0c6b50 0%, #f5f6f8 100%);

  .hero-title {
    font-size: 40rpx;
    font-weight: 700;
    color: #fff;
    letter-spacing: 2rpx;
  }

  .hero-subtitle {
    margin-top: 16rpx;
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.85);
  }

  .time-slots {
    display: flex;
    justify-content: center;
    gap: 20rpx;
    margin-top: 36rpx;

    .slot-btn {
      padding: 16rpx 36rpx;
      font-size: 28rpx;
      color: #fff;
      background: rgba(255, 255, 255, 0.2);
      border: 1rpx solid rgba(255, 255, 255, 0.4);
      border-radius: 32rpx;

      &--active {
        color: #084b39;
        background: #d4f0e5;
        border-color: #d4f0e5;
      }
    }
  }

  .hero-cta {
    width: 80%;
    height: 96rpx;
    margin: 36rpx auto 0;
    font-size: 34rpx;
    font-weight: 700;
    line-height: 96rpx;
    color: #084b39;
    background: #fff;
    border-radius: 48rpx;
    box-shadow: 0 8rpx 24rpx rgba(8, 75, 57, 0.25);
  }

  .hero-note {
    margin-top: 20rpx;
    font-size: 22rpx;
    color: rgba(255, 255, 255, 0.7);
  }
}

// §2 Banner
.banner-section {
  margin: 0 32rpx;

  .banner-swiper {
    height: 280rpx;
    border-radius: 20rpx;
    overflow: hidden;

    .banner-img {
      width: 100%;
      height: 100%;
    }
  }
}

// §3 金刚区
.kingkong-section {
  margin: 32rpx 32rpx 0;
  padding: 32rpx 0;
  background: #fff;
  border-radius: 20rpx;

  .kingkong-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    row-gap: 32rpx;

    .kingkong-item {
      display: flex;
      flex-direction: column;
      align-items: center;

      .kingkong-icon {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 88rpx;
        height: 88rpx;
        margin-bottom: 12rpx;
        background: #f0f7f4;
        border-radius: 24rpx;

        .kk-icon-img {
          width: 56rpx;
          height: 56rpx;
        }

        .kk-icon-emoji {
          font-size: 44rpx;
        }
      }

      .kingkong-name {
        font-size: 26rpx;
        font-weight: 500;
        color: #333;
      }

      .kingkong-sub {
        margin-top: 4rpx;
        font-size: 20rpx;
        color: #c0c4cc;
      }

      &--disabled {
        opacity: 0.4;
      }
    }
  }
}

// §4 技师区
.therapist-section {
  margin: 32rpx 0 0;

  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 32rpx 20rpx;

    .section-title {
      font-size: 32rpx;
      font-weight: 700;
      color: #1a1a1a;
    }

    .section-more {
      font-size: 26rpx;
      color: #999;
    }
  }

  .therapist-scroll {
    width: 100%;
  }

  .therapist-cards {
    display: flex;
    gap: 20rpx;
    padding: 0 32rpx;
  }

  .therapist-card {
    flex-shrink: 0;
    width: 240rpx;
    padding: 24rpx;
    text-align: center;
    background: #fff;
    border-radius: 20rpx;

    .t-avatar {
      width: 120rpx;
      height: 120rpx;
      margin: 0 auto 12rpx;
      border-radius: 50%;
    }

    .t-name {
      font-size: 28rpx;
      font-weight: 600;
      color: #333;
    }

    .t-rating {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 4rpx;
      margin-top: 8rpx;

      .t-star {
        font-size: 22rpx;
      }

      .t-score {
        font-size: 24rpx;
        font-weight: 600;
        color: #f5a623;
      }
    }

    .t-tags {
      display: flex;
      flex-wrap: wrap;
      justify-content: center;
      gap: 8rpx;
      margin-top: 10rpx;

      .t-tag {
        padding: 4rpx 12rpx;
        font-size: 20rpx;
        color: #0c6b50;
        background: #e8f5ef;
        border-radius: 6rpx;
      }
    }

    .t-book-btn {
      height: 56rpx;
      margin-top: 16rpx;
      font-size: 24rpx;
      font-weight: 600;
      line-height: 56rpx;
      color: #fff;
      background: linear-gradient(135deg, #0c6b50, #084b39);
      border-radius: 28rpx;
    }
  }
}

// §7 评价区
.review-section {
  margin: 32rpx 32rpx 0;

  .section-header {
    padding-bottom: 20rpx;

    .section-title {
      font-size: 32rpx;
      font-weight: 700;
      color: #1a1a1a;
    }
  }

  .review-card {
    margin-bottom: 20rpx;
    padding: 28rpx;
    background: #fff;
    border-radius: 20rpx;

    .review-header {
      display: flex;
      align-items: center;

      .r-avatar {
        flex-shrink: 0;
        width: 64rpx;
        height: 64rpx;
        border-radius: 50%;
      }

      .r-info {
        flex: 1;
        margin-left: 16rpx;

        .r-nickname {
          font-size: 26rpx;
          font-weight: 500;
          color: #333;
        }

        .r-stars {
          margin-top: 4rpx;

          .r-star {
            margin-right: 2rpx;
            font-size: 22rpx;
            color: #ddd;

            &--filled {
              color: #f5a623;
            }
          }
        }
      }

      .r-time {
        font-size: 22rpx;
        color: #c0c4cc;
      }
    }

    .r-content {
      display: -webkit-box;
      margin-top: 16rpx;
      overflow: hidden;
      font-size: 28rpx;
      line-height: 1.6;
      color: #555;
      -webkit-line-clamp: 3;
      -webkit-box-orient: vertical;
    }

    .r-images {
      display: flex;
      gap: 12rpx;
      margin-top: 16rpx;

      .r-img {
        width: 160rpx;
        height: 160rpx;
        border-radius: 12rpx;
      }
    }

    .r-service {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-top: 16rpx;
      padding: 16rpx 20rpx;
      background: #f8f9fa;
      border-radius: 12rpx;

      .r-service-name {
        font-size: 24rpx;
        color: #666;
      }

      .r-service-price {
        font-size: 28rpx;
        font-weight: 700;
        color: #e8730c;
      }
    }
  }

  .review-empty,
  .review-loading,
  .review-end {
    padding: 40rpx 0;
    font-size: 26rpx;
    color: #999;
    text-align: center;
  }
}

.bottom-safe {
  height: 120rpx;
}
</style>