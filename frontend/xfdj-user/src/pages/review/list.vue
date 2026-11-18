<script lang="ts" setup>
import { onMounted, ref } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { getMyReviews } from '@/api/review'
import type { IReviewListItem } from '@/api/review'
import { useTokenStore } from '@/stores/token'
import EmptyState from '@/components/empty-state.vue'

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
  if (!tokenStore.hasLogin)
    return
  if (loading.value)
    return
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
  if (!dateStr)
    return ''
  return dateStr.replace('T', ' ').slice(0, 16)
}
</script>

<template>
  <view class="review-list-page">
    <!-- 未登录 -->
    <EmptyState v-if="!tokenStore.hasLogin" icon="lock" text="登录后查看我的评价" />

    <!-- 空状态 -->
    <EmptyState v-else-if="!loading && reviews.length === 0" icon="no-content" text="暂无评价，完成服务后可以评价哦" />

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
  padding: $space-sm $space-md;
  background: var(--color-page-bg);
}

.review-list {
  .review-card {
    margin-bottom: $space-sm;
    padding: $space-md;
    background: #fff;
    border-radius: $radius-card;
  }
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;

  .therapist-info {
    .therapist-name {
      font-size: $text-control;
      font-weight: 600;
      color: #333;
    }

    .review-time {
      display: block;
      margin-top: $space-tight;
      font-size: $text-xs;
      color: #999;
    }
  }

  .rating-area {
    display: flex;
    align-items: center;

    .stars {
      font-size: $text-sm;
      color: var(--color-star);
    }

    .rating-num {
      margin-left: $space-2xs;
      font-size: $text-sm;
      font-weight: 600;
      color: var(--color-star);
    }
  }
}

.sub-ratings {
  display: flex;
  flex-wrap: wrap;
  gap: $space-tight;
  margin-top: $space-xs;

  .sub-tag {
    padding: $space-3xs $space-xs;
    font-size: $text-2xs;
    color: var(--color-accent-ink);
    background: rgba(12, 107, 80, 0.08);
    border-radius: $radius-2xs;
  }
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: $space-tight;
  margin-top: $space-xs;

  .tag {
    padding: $space-3xs $space-xs;
    font-size: $text-2xs;
    color: #666;
    background: var(--color-paper-2);
    border-radius: $radius-2xs;
  }
}

.review-content {
  display: block;
  margin-top: $space-xs;
  font-size: $text-md;
  line-height: 1.6;
  color: #333;
}

.reply-box {
  display: flex;
  margin-top: $space-xs;
  padding: $space-xs $space-snug;
  background: var(--color-paper-2);
  border-radius: $radius-2xs;

  .reply-label {
    flex-shrink: 0;
    margin-right: $space-tight;
    font-size: $text-xs;
    font-weight: 600;
    color: var(--color-accent-ink);
  }

  .reply-content {
    flex: 1;
    font-size: $text-xs;
    line-height: 1.5;
    color: #666;
  }
}
</style>
