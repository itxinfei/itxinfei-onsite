<script lang="ts" setup>
import { onMounted, ref } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { getMyReviews } from '@/api/review'
import type { IReviewListItem } from '@/api/review'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'ReviewList' })

definePage({
  style: {
    navigationBarTitleText: '我的评价',
    enablePullDownRefresh: true,
  },
})

const tokenStore = useTokenStore()

const loading = ref(false)
const reviews = ref<IReviewListItem[]>([])

async function loadData() {
  if (!tokenStore.hasLogin) return
  if (loading.value) return
  loading.value = true
  try {
    reviews.value = await getMyReviews()
  }
  catch (err) {
    console.error('加载评价列表失败', err)
  }
  finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})

onPullDownRefresh(async () => {
  await loadData()
  uni.stopPullDownRefresh()
})

function formatStars(rating: number) {
  return '★'.repeat(rating) + '☆'.repeat(5 - rating)
}

function formatTime(dateStr: string) {
  if (!dateStr) return ''
  return dateStr.replace('T', ' ').slice(0, 16)
}
</script>

<template>
  <view class="review-list-page">
    <!-- 未登录 -->
    <view v-if="!tokenStore.hasLogin" class="empty-state">
      <text class="empty-icon">🔒</text>
      <text class="empty-text">登录后查看我的评价</text>
    </view>

    <!-- 空状态 -->
    <view v-else-if="!loading && reviews.length === 0" class="empty-state">
      <text class="empty-icon">📝</text>
      <text class="empty-text">暂无评价，完成服务后可以评价哦</text>
    </view>

    <!-- 评价列表 -->
    <view v-else class="review-list">
      <view v-for="item in reviews" :key="item.reviewId" class="review-card">
        <!-- 技师信息 + 评分 -->
        <view class="card-header">
          <view class="therapist-info">
            <text class="therapist-name">{{ item.isAnonymous ? '匿名用户' : item.therapistName }}</text>
            <text class="review-time">{{ formatTime(item.createdAt) }}</text>
          </view>
          <view class="rating-area">
            <text class="stars">{{ formatStars(item.overallRating) }}</text>
            <text class="rating-num">{{ item.overallRating }}.0</text>
          </view>
        </view>

        <!-- 分项评分 -->
        <view v-if="item.skillRating || item.serviceRating || item.punctualRating" class="sub-ratings">
          <text v-if="item.skillRating" class="sub-tag">技术 {{ item.skillRating }}.0</text>
          <text v-if="item.serviceRating" class="sub-tag">服务 {{ item.serviceRating }}.0</text>
          <text v-if="item.punctualRating" class="sub-tag">守时 {{ item.punctualRating }}.0</text>
        </view>

        <!-- 标签 -->
        <view v-if="item.tags && item.tags.length > 0" class="tag-list">
          <text v-for="tag in item.tags" :key="tag" class="tag">{{ tag }}</text>
        </view>

        <!-- 评价内容 -->
        <text v-if="item.content" class="review-content">{{ item.content }}</text>

        <!-- 追评 -->
        <view v-if="item.reply" class="reply-box">
          <text class="reply-label">追评</text>
          <text class="reply-content">{{ item.reply }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.review-list-page {
  min-height: 100vh;
  padding: 24rpx 32rpx;
  background: #f5f6f8;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;

  .empty-icon {
    font-size: 80rpx;
  }

  .empty-text {
    margin-top: 24rpx;
    font-size: 28rpx;
    color: #999;
  }
}

.review-list {
  .review-card {
    margin-bottom: 24rpx;
    padding: 28rpx;
    background: #fff;
    border-radius: 20rpx;
  }
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;

  .therapist-info {
    .therapist-name {
      font-size: 30rpx;
      font-weight: 600;
      color: #333;
    }

    .review-time {
      display: block;
      margin-top: 6rpx;
      font-size: 24rpx;
      color: #999;
    }
  }

  .rating-area {
    display: flex;
    align-items: center;

    .stars {
      font-size: 26rpx;
      color: #f5a623;
    }

    .rating-num {
      margin-left: 8rpx;
      font-size: 26rpx;
      font-weight: 600;
      color: #f5a623;
    }
  }
}

.sub-ratings {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 16rpx;

  .sub-tag {
    padding: 4rpx 16rpx;
    font-size: 22rpx;
    color: #0c6b50;
    background: rgba(12, 107, 80, 0.08);
    border-radius: 8rpx;
  }
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 16rpx;

  .tag {
    padding: 4rpx 16rpx;
    font-size: 22rpx;
    color: #666;
    background: #f5f5f5;
    border-radius: 8rpx;
  }
}

.review-content {
  display: block;
  margin-top: 16rpx;
  font-size: 28rpx;
  line-height: 1.6;
  color: #333;
}

.reply-box {
  display: flex;
  margin-top: 16rpx;
  padding: 16rpx 20rpx;
  background: #f9f9f9;
  border-radius: 12rpx;

  .reply-label {
    flex-shrink: 0;
    margin-right: 12rpx;
    font-size: 24rpx;
    font-weight: 600;
    color: #0c6b50;
  }

  .reply-content {
    flex: 1;
    font-size: 24rpx;
    line-height: 1.5;
    color: #666;
  }
}
</style>