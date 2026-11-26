<script lang="ts" setup>
/**
 * 评价服务页 —— 复刻 docs/prototypes/c-review.html
 * 结构：page-head → 总体评分 → 分项评分 → 评价标签 → 图文评价 → 匿名评价 → 提交区
 * 拆分：评分/标签/图文/匿名各自成组件，数据与提交在 _components/use-review-submit.ts
 *      （13 §19.2 页面 ≤400 行）。
 */
import { ref } from 'vue'
import ReviewAnon from './_components/review-anon.vue'
import ReviewMedia from './_components/review-media.vue'
import ReviewOverall from './_components/review-overall.vue'
import ReviewSubScores from './_components/review-subscores.vue'
import ReviewTags from './_components/review-tags.vue'
import { useReviewSubmit } from './_components/use-review-submit'

defineOptions({ name: 'ReviewSubmit' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '评价服务',
  },
})

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

const {
  overall,
  values,
  setSubScore,
  tags,
  setTags,
  images,
  addImage,
  removeImage,
  content,
  CONTENT_MAX,
  setContent,
  anonymous,
  toggleAnonymous,
  submitting,
  handleSubmit,
} = useReviewSubmit(say)
</script>

<template>
  <view class="app">
    <text class="visually-hidden">评价服务</text>
    <app-page-head title="评价服务" />

    <ReviewOverall v-model="overall" class="rise" />
    <ReviewSubScores :values="values" class="rise rise--d1" @change="setSubScore" />
    <ReviewTags :model-value="tags" class="rise rise--d2" @update:model-value="setTags" />
    <ReviewMedia
      v-model:content="content"
      :images="images"
      :max="CONTENT_MAX"
      class="rise rise--d3"
      @add="addImage"
      @remove="removeImage"
    />
    <ReviewAnon :on="anonymous" class="rise rise--d4" @toggle="toggleAnonymous" />

    <!-- 提交区 -->
    <view class="submit-bar rise rise--d5">
      <view class="btn btn--primary" @tap="handleSubmit" hover-class="press-hover" :hover-stay-time="80">
        提交评价
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<!-- 共享类（section--panel / sec-label / stars / star-btn / chip / input / upload-* / switch /
 * submit-bar / btn / page-head）全部由 style/ 提供；入场动效走共享层 `.rise`，
 * 按压反馈走全局 `hover-class="press-hover"`，本页无私有样式。 -->
