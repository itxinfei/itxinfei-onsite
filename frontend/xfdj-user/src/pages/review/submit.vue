<script lang="ts" setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { submitReview } from '@/api/review'

defineOptions({ name: 'ReviewSubmit' })

definePage({
  style: {
    navigationBarTitleText: '评价服务',
  },
})

const orderId = ref('')
const orderNo = ref('')
const serviceName = ref('')

onLoad((options) => {
  orderId.value = options?.orderId || ''
  orderNo.value = options?.orderNo || ''
  serviceName.value = options?.serviceName ? decodeURIComponent(options.serviceName) : ''
})

// ---- 星级评分 ----
const overallRating = ref(0)
const skillRating = ref(0)
const serviceRating = ref(0)
const punctualRating = ref(0)

const ratingLabels = ['', '很差', '较差', '一般', '满意', '非常满意']

function setRating(field: 'overall' | 'skill' | 'service' | 'punctual', value: number) {
  switch (field) {
    case 'overall': overallRating.value = value; break
    case 'skill': skillRating.value = value; break
    case 'service': serviceRating.value = value; break
    case 'punctual': punctualRating.value = value; break
  }
}

// ---- 文字评价 ----
const content = ref('')
const CONTENT_MAX = 1024

// ---- 快捷标签 ----
const quickTags = [
  '手法专业', '服务周到', '准时到达', '环境整洁',
  '态度亲切', '力度适中', '效果明显', '值得推荐',
]
const selectedTags = ref<string[]>([])

function toggleTag(tag: string) {
  const idx = selectedTags.value.indexOf(tag)
  if (idx >= 0) {
    selectedTags.value.splice(idx, 1)
  }
  else {
    if (selectedTags.value.length >= 10) {
      uni.showToast({ title: '最多选择 10 个标签', icon: 'none' })
      return
    }
    selectedTags.value.push(tag)
  }
}

// ---- 匿名 ----
const isAnonymous = ref(false)

// ---- 提交 ----
const submitting = ref(false)

async function handleSubmit() {
  if (!orderId.value) {
    uni.showToast({ title: '订单信息缺失', icon: 'none' })
    return
  }
  if (overallRating.value < 1) {
    uni.showToast({ title: '请先选择总体评分', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    await submitReview({
      orderId: orderId.value,
      overallRating: overallRating.value,
      skillRating: skillRating.value || undefined,
      serviceRating: serviceRating.value || undefined,
      punctualRating: punctualRating.value || undefined,
      content: content.value.trim() || undefined,
      tags: selectedTags.value.length ? selectedTags.value : undefined,
      isAnonymous: isAnonymous.value,
    })
    uni.showToast({ title: '评价成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  }
  catch (err) {
    console.error('评价提交失败', err)
  }
  finally {
    submitting.value = false
  }
}
</script>

<template>
  <view class="review-page">
    <!-- 服务信息 -->
    <view class="service-card">
      <text class="service-name">{{ serviceName || '服务订单' }}</text>
      <text class="order-no">{{ orderNo }}</text>
    </view>

    <!-- 总体评分（必选） -->
    <view class="section-card">
      <view class="section-title">
        总体评分 <text class="required">*</text>
      </view>
      <view class="rating-row">
        <view
          v-for="star in 5"
          :key="star"
          class="star"
          :class="{ 'star--active': star <= overallRating }"
          @tap="setRating('overall', star)"
        >
          ★
        </view>
        <text v-if="overallRating" class="rating-label">{{ ratingLabels[overallRating] }}</text>
      </view>
    </view>

    <!-- 分项评分（可选） -->
    <view class="section-card">
      <view class="section-title">
        分项评分 <text class="optional">（可选）</text>
      </view>
      <view v-for="item in [
        { field: 'skill', label: '技能评分', value: skillRating },
        { field: 'service', label: '服务态度', value: serviceRating },
        { field: 'punctual', label: '准时程度', value: punctualRating },
      ]" :key="item.field" class="sub-rating-row">
        <text class="sub-label">{{ item.label }}</text>
        <view class="sub-stars">
          <view
            v-for="star in 5"
            :key="star"
            class="star star--sm"
            :class="{ 'star--active': star <= item.value }"
            @tap="setRating(item.field as 'skill' | 'service' | 'punctual', star)"
          >
            ★
          </view>
        </view>
      </view>
    </view>

    <!-- 快捷标签 -->
    <view class="section-card">
      <view class="section-title">
        服务标签 <text class="optional">（可选）</text>
      </view>
      <view class="tag-wrap">
        <view
          v-for="tag in quickTags"
          :key="tag"
          class="tag"
          :class="{ 'tag--active': selectedTags.includes(tag) }"
          @tap="toggleTag(tag)"
        >
          {{ tag }}
        </view>
      </view>
    </view>

    <!-- 文字评价 -->
    <view class="section-card">
      <view class="section-title">
        文字评价 <text class="optional">（可选）</text>
      </view>
      <textarea
        v-model="content"
        class="review-textarea"
        placeholder="分享您的服务体验，帮助其他用户做出选择..."
        :maxlength="CONTENT_MAX"
      />
      <text class="char-count">{{ content.length }}/{{ CONTENT_MAX }}</text>
    </view>

    <!-- 匿名开关 -->
    <view class="section-card anon-card">
      <text class="anon-label">匿名评价</text>
      <text class="anon-sub">开启后其他用户将看不到您的昵称和头像</text>
      <switch :checked="isAnonymous" color="var(--color-accent-ink)" @change="isAnonymous = $event.detail.value" />
    </view>

    <!-- 提交按钮 -->
    <view class="submit-section">
      <view
        class="submit-btn"
        :class="{ 'submit-btn--disabled': submitting || overallRating < 1 }"
        @tap="overallRating >= 1 && !submitting && handleSubmit()"
      >
        {{ submitting ? '提交中...' : '提交评价' }}
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.review-page {
  min-height: 100vh;
  padding-bottom: $space-xl;
  background: var(--color-page-bg);
}

.service-card {
  padding: $space-md;
  background: linear-gradient(135deg, var(--color-accent-ink), var(--color-accent-ink));

  .service-name {
    font-size: $text-base;
    font-weight: 600;
    color: #fff;
  }

  .order-no {
    display: block;
    margin-top: $space-2xs;
    font-size: $text-xs;
    color: rgba(255, 255, 255, 0.7);
  }
}

.section-card {
  margin: $space-sm $space-md 0;
  padding: $space-md $space-md;
  background: #fff;
  border-radius: $radius-card;

  .section-title {
    font-size: $text-control;
    font-weight: 600;
    color: var(--color-ink);

    .required {
      color: var(--color-alert-cta);
    }

    .optional {
      font-size: $text-xs;
      font-weight: 400;
      color: #999;
    }
  }
}

.rating-row {
  display: flex;
  align-items: center;
  margin-top: $space-snug;

  .star {
    margin-right: $space-tight;
    font-size: $text-3xl;
    color: var(--color-rule);
    transition: color 0.2s;

    &--active {
      color: var(--color-star);
    }
  }

  .rating-label {
    margin-left: $space-xs;
    font-size: $text-md;
    font-weight: 500;
    color: var(--color-star);
  }
}

.sub-rating-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: $space-sm;

  .sub-label {
    font-size: $text-md;
    color: #666;
  }

  .sub-stars {
    display: flex;

    .star {
      margin-left: $space-2xs;
      font-size: $text-xl;
      color: var(--color-rule);

      &--active {
        color: var(--color-star);
      }
    }
  }
}

.tag-wrap {
  display: flex;
  flex-wrap: wrap;
  gap: $space-xs;
  margin-top: $space-snug;

  .tag {
    padding: $space-tight $space-md;
    font-size: $text-sm;
    color: #666;
    background: var(--color-page-bg);
    border: 1rpx solid transparent;
    border-radius: $radius-pill;

    &--active {
      color: var(--color-accent-ink);
      background: var(--color-accent-mid);
      border-color: var(--color-accent-ink);
    }
  }
}

.review-textarea {
  width: 100%;
  height: 240rpx;
  margin-top: $space-snug;
  padding: $space-snug;
  font-size: $text-md;
  line-height: 1.6;
  background: var(--color-page-bg);
  border-radius: $radius-2xs;
}

.char-count {
  display: block;
  margin-top: $space-2xs;
  font-size: $text-xs;
  color: #ccc;
  text-align: right;
}

.anon-card {
  display: flex;
  align-items: center;

  .anon-label {
    font-size: $text-control;
    font-weight: 600;
    color: var(--color-ink);
  }

  .anon-sub {
    flex: 1;
    margin-left: $space-xs;
    font-size: $text-xs;
    color: #999;
  }
}

.submit-section {
  margin: $space-lg $space-md;

  .submit-btn {
    height: 96rpx;
    font-size: $text-base;
    font-weight: 600;
    line-height: 96rpx;
    color: #fff;
    text-align: center;
    background: linear-gradient(135deg, var(--color-accent-ink), var(--color-accent-ink));
    border-radius: $radius-pill;

    &--disabled {
      opacity: 0.5;
    }
  }
}
</style>