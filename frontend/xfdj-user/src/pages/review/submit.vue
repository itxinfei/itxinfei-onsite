<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { submitReview } from '@/api/review'

defineOptions({ name: 'ReviewSubmit' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '评价服务',
  },
})

// 订单上下文：由订单详情「评价」入口携带（08 §2.8 review/submit 以 orderId 关联订单）
const orderId = ref('')
const orderNo = ref('')

onLoad((options) => {
  orderId.value = options?.orderId || ''
  orderNo.value = options?.orderNo || ''
})

// ============ 轻提示（原型 toast） ============
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

// ============ 星级评分（总体 + 分项，原型默认 5/5/5/4） ============
const overallRating = ref(5)
const skillRating = ref(5)
const serviceRating = ref(5)
const punctualRating = ref(4)

/** 总体评分文案（原型 TEXT 表） */
const OVERALL_TEXT: Record<number, string> = {
  1: '很不满意',
  2: '不满意',
  3: '一般',
  4: '满意',
  5: '非常满意，推荐体验',
}
const overallText = computed(() => OVERALL_TEXT[overallRating.value] || '')
const overallScoreText = computed(() => overallRating.value.toFixed(1))

type ScoreKey = 'skill' | 'service' | 'punctual'
const subScores = computed(() => [
  { key: 'skill' as ScoreKey, label: '技能', value: skillRating.value },
  { key: 'service' as ScoreKey, label: '服务', value: serviceRating.value },
  { key: 'punctual' as ScoreKey, label: '准时', value: punctualRating.value },
])

function setScore(key: ScoreKey | 'overall', value: number) {
  if (key === 'overall')
    overallRating.value = value
  else if (key === 'skill')
    skillRating.value = value
  else if (key === 'service')
    serviceRating.value = value
  else punctualRating.value = value
}

function scoreText(v: number) {
  return (v || 0).toFixed(1)
}

// ============ 标签多选（原型默认选中：手法专业 / 准时） ============
const TAG_OPTIONS = [
  '手法专业',
  '准时',
  '力度好',
  '环境整洁',
  '服务贴心',
  '性价比高',
  '沟通顺畅',
  '会回购',
]
const selectedTags = ref<string[]>(['手法专业', '准时'])

function toggleTag(tag: string) {
  const idx = selectedTags.value.indexOf(tag)
  if (idx >= 0) {
    selectedTags.value.splice(idx, 1)
    say(`已取消：${tag}`)
  }
  else {
    selectedTags.value.push(tag)
    say(`已选：${tag}`)
  }
}

// ============ 图文评价（图片为原型演示占位，M1 未接真实上传） ============
const images = ref<string[]>([
  '/static/proto/deals/deal-shoulder.jpg',
  '/static/proto/deals/deal-thai.jpg',
])

function addImage() {
  say('图片上传（演示流程）')
}

function removeImage(index: number) {
  images.value.splice(index, 1)
  say('已删除该图片')
}

// ============ 文字评价（上限 500 字） ============
const content = ref('')
const CONTENT_MAX = 500
const textCount = computed(() => `${content.value.length} / ${CONTENT_MAX} 字`)

function onContentInput(e: any) {
  const v: string = e.detail?.value ?? ''
  if (v.length > CONTENT_MAX)
    content.value = v.slice(0, CONTENT_MAX)
  else content.value = v
}

// ============ 匿名评价 ============
const anonymous = ref(false)

function toggleAnonymous() {
  anonymous.value = !anonymous.value
  say(anonymous.value ? '已开启匿名评价' : '已关闭匿名评价')
}

// ============ 提交（08 §2.8 POST /api/v1/user/review/submit） ============
const submitting = ref(false)

async function handleSubmit() {
  if (!orderId.value) {
    say('订单信息缺失，请从订单详情进入评价')
    return
  }
  if (submitting.value)
    return
  submitting.value = true
  try {
    await submitReview({
      orderId: orderId.value,
      overallRating: overallRating.value,
      skillRating: skillRating.value,
      serviceRating: serviceRating.value,
      punctualRating: punctualRating.value,
      content: content.value.trim() || undefined,
      tags: selectedTags.value.length ? selectedTags.value : undefined,
      isAnonymous: anonymous.value,
    })
    say('评价已提交，感谢您的反馈')
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  }
  catch (err) {
    console.error('评价提交失败', err)
    say('评价提交失败，请稍后重试')
  }
  finally {
    submitting.value = false
  }
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">评价服务</text>
    <app-page-head title="评价服务" />

    <!-- 总体评分 -->
    <view class="section--panel" aria-label="总体评分">
      <view class="sec-label">
        <image class="icon" src="/static/proto/icons/i-star-accent.svg" mode="aspectFit" /><text>总体评分</text>
      </view>
      <view class="overall">
        <text class="overall__score">{{ overallScoreText }}<text class="overall__unit"> / 5.0</text></text>
        <view class="stars" role="radiogroup" aria-label="总体评分">
          <view
            v-for="star in 5"
            :key="star"
            class="star-btn"
            :class="{ 'is-on': star <= overallRating }"
            role="radio"
            :aria-checked="star === overallRating"
            :aria-label="`${star} 星`"
            @tap="setScore('overall', star)"
            hover-class="press-hover"
            hover-stay-time="80"
          >
            <image
              class="icon"
              :src="star <= overallRating ? '/static/proto/icons/i-star.svg' : '/static/proto/icons/i-star-muted.svg'"
              mode="aspectFit"
            />
          </view>
        </view>
        <text class="overall__text">{{ overallText }}</text>
      </view>
    </view>

    <!-- 分项评分 -->
    <view class="section--panel" aria-label="分项评分">
      <view class="sec-label">
        <text>分项评分</text>
      </view>
      <view class="score-list">
        <view v-for="row in subScores" :key="row.key" class="score-row">
          <text class="score-row__label">{{ row.label }}</text>
          <view class="stars" role="radiogroup" :aria-label="`${row.label}评分`">
            <view
              v-for="star in 5"
              :key="star"
              class="star-btn"
              :class="{ 'is-on': star <= row.value }"
              role="radio"
              :aria-checked="star === row.value"
              :aria-label="`${row.label} ${star} 星`"
              @tap="setScore(row.key, star)"
              hover-class="press-hover"
              hover-stay-time="80"
            >
              <image
                class="icon"
                :src="star <= row.value ? '/static/proto/icons/i-star.svg' : '/static/proto/icons/i-star-muted.svg'"
                mode="aspectFit"
              />
            </view>
          </view>
          <text class="score-row__val">{{ scoreText(row.value) }}</text>
        </view>
      </view>
    </view>

    <!-- 标签多选 -->
    <view class="section--panel" aria-label="评价标签">
      <view class="sec-label">
        <text>评价标签</text><text class="sec-hint">可多选</text>
      </view>
      <view class="tag-grid">
        <view
          v-for="tag in TAG_OPTIONS"
          :key="tag"
          class="chip"
          :class="{ 'is-on': selectedTags.includes(tag) }"
          :aria-pressed="selectedTags.includes(tag)"
          @tap="toggleTag(tag)"
          hover-class="press-hover"
          hover-stay-time="80"
        >
          {{ tag }}
        </view>
      </view>
    </view>

    <!-- 图文评价 -->
    <view class="section--panel" aria-label="图文评价">
      <view class="sec-label">
        <text>图文评价</text><text class="sec-hint">选填</text>
      </view>
      <view class="upload-grid upload-grid--loose">
        <view v-for="(img, i) in images" :key="img" class="upload-tile">
          <image class="upload-tile__img" :src="img" mode="aspectFill" />
          <view class="upload-tile__del" :aria-label="`删除第 ${i + 1} 张图片`" @tap="removeImage(i)" hover-class="press-hover" hover-stay-time="80">
            <image class="icon" src="/static/proto/icons/i-close-w.svg" mode="aspectFit" />
          </view>
        </view>
        <view class="upload-tile upload-tile--add" aria-label="上传图片（JPG/PNG，单张 ≤10MB）" @tap="addImage" hover-class="press-hover" hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-plus-accent.svg" mode="aspectFit" />
        </view>
      </view>
      <view class="upload-text">
        <textarea
          class="input"
          :value="content"
          placeholder="说说本次服务体验，帮助更多用户做出选择…"
          :maxlength="CONTENT_MAX"
          @input="onContentInput"
        />
        <view class="upload-count">
          <text>{{ textCount }}</text>
          <text>图文评价为选填</text>
        </view>
      </view>
    </view>

    <!-- 匿名评价 -->
    <view class="section--panel" aria-label="匿名评价">
      <view class="anon-row">
        <view class="anon-text">
          <text class="anon-text__title">匿名评价</text>
          <text class="anon-text__desc">开启后评价不展示您的用户昵称</text>
        </view>
        <view
          class="switch"
          :aria-pressed="anonymous"
          aria-label="匿名评价开关"
          @tap="toggleAnonymous"
          hover-class="press-hover"
          hover-stay-time="80"
        />
      </view>
    </view>

    <!-- 提交区 -->
    <view class="submit-bar">
      <view class="btn btn--primary" @tap="handleSubmit" hover-class="press-hover" hover-stay-time="80">
        提交评价
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 共享类（section--panel / sec-label / stars / star-btn / chip / input / upload-* /
 * switch / submit-bar / btn / page-head 及 head 前缀类）已迁全局 style/，
 * 此处仅保留本页私有的版式类（原型 c-review.html 内联样式）。 */

/* 总体评分（原型 .overall 系列） */
.overall {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-xs);
  margin-top: var(--space-md);
  text-align: center;
}

.overall__score {
  font-family: var(--font-num);
  font-size: var(--text-display-xl);
  font-weight: 800;
  line-height: 1;
  color: var(--color-alert);
}

.overall__unit {
  font-size: var(--text-base);
  font-weight: 600;
  color: var(--color-muted);
}

.overall__text {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

/* 分项评分（原型 .score-list / .score-row 系列） */
.score-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
  margin-top: var(--space-md);
}

.score-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.score-row__label {
  flex: none;
  width: 56px;
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}

/* 分项星星行占满中段（原型 .score-row .stars { flex: 1 }），星星比总体大一档 */
.score-row .stars {
  flex: 1;
}

.score-row .star-btn .icon {
  width: var(--icon-md);
  height: var(--icon-md);
}

.score-row__val {
  flex: none;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  color: var(--color-muted);
}

/* 标签多选（原型 .tag-grid） */
.tag-grid {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-md);
}

/* 图文评价（原型 .upload-text / .upload-count） */
.upload-text {
  margin-top: var(--space-md);
}

.upload-text .input {
  display: block;
  height: 96px;
  min-height: 96px;
  /* 原型 textarea 为 inline-block，与下方 .upload-count（margin-top 4）之间有
   * 6px 基线间隙，合计 10px；uni-app 组件根为 block，相邻 margin 会折叠，
   * 故此处直接给 10px 保持与原型一致。 */
  margin-bottom: 10px;
  padding: var(--space-sm);
  resize: none;
}

.upload-count {
  display: flex;
  justify-content: space-between;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

/* 匿名评价（原型 .anon-row / .anon-text） */
.anon-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.anon-text {
  flex: 1;
  min-width: 0;
}

.anon-text__title {
  display: block;
  font-size: var(--text-md);
  font-weight: 600;
  line-height: var(--leading-body);
  color: var(--color-ink);
}

/* 描述保持 inline：原型 span 与块级 p 之间由匿名行盒（strut 25.6）撑开，
 * 总高 = 标题 22.4 + 行盒 25.6 = 48，与原型一致。 */
.anon-text__desc {
  font-size: var(--text-xs);
  line-height: var(--leading-body);
  color: var(--color-muted);
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：评分 / 标签 / 图文 / 匿名各区块加载即错峰轻升（仅一次）。
 * 点按反馈：标签 chip、上传入口、匿名开关、提交按钮按下微缩，过渡走令牌。 */
@keyframes rv-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > .section--panel,
.app > .submit-bar {
  animation: rv-rise var(--dur-long) var(--ease-out) both;
}

.app > .section--panel:nth-of-type(1) {
  animation-delay: 0ms;
}
.app > .section--panel:nth-of-type(2) {
  animation-delay: 60ms;
}
.app > .section--panel:nth-of-type(3) {
  animation-delay: 120ms;
}
.app > .section--panel:nth-of-type(4) {
  animation-delay: 180ms;
}
.app > .section--panel:nth-of-type(5) {
  animation-delay: 240ms;
}
.app > .submit-bar {
  animation-delay: 300ms;
}

.chip {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    border-color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    border-color: var(--color-accent);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.94);
  }
}

.upload-tile--add {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    background-color: var(--color-accent-soft);
    transform: scale(1.02);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.95);
  }
}

.upload-tile__del {
  transition: transform var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.9);
  }
}

.switch {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-short) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.92);
  }
}

.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    transform: translateY(-1px);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.96);
  }

  &--primary:hover {
    box-shadow: var(--shadow-btn);
  }

  &--primary:active {
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
