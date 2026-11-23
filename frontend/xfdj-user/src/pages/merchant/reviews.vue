<script lang="ts" setup>
/**
 * 心飞到家 · C 端商户用户评价
 * 1:1 复刻 docs/prototypes/c-merchant-reviews.html
 * 结构：吸顶页头（返回 + 标题 + 副标题）→ 评分汇总卡 → 评价筛选 chip 条
 *       → 评价卡列表（4 条）+ 加载更多 + 空态
 * 交互：list-filter.js 同构（chips 切换 + data-cat 过滤 + 空态/加载更多显隐）
 * 数据：M1 先用原型示例数据（婉娜健康 4 条评价 / 89 条总量），后续版本接 08 接口
 */
import { computed, ref } from 'vue'
import DemoBadge from '@/components/demo-badge.vue'

defineOptions({ name: 'MerchantReviews' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '用户评价',
  },
})

interface IChip {
  label: string
  key: string
}

interface IReview {
  id: string
  cat: string
  avatar: string
  name: string
  time: string
  stars: number
  text: string
  tags: string[]
}

/** 筛选条（原型 chip 文案含静态计数） */
const CHIPS = ref<IChip[]>([
  { label: '全部 89', key: 'all' },
  { label: '好评 89', key: 'good' },
  { label: '中评 0', key: 'mid' },
  { label: '差评 0', key: 'bad' },
])

const activeKey = ref<string>('all')

const list = ref<IReview[]>([
  {
    id: 'cmr-01',
    cat: 'good',
    avatar: '/static/proto/avatars/avatar-w1.jpg',
    name: '王女士',
    time: '2026-11-14',
    stars: 5,
    text: '手法很专业，法式SPA做完整个人都放松了，技师准时到场，全程无推销，下次还约。',
    tags: ['手法专业', '准时'],
  },
  {
    id: 'cmr-02',
    cat: 'good',
    avatar: '/static/proto/avatars/avatar-w2.jpg',
    name: '李先生',
    time: '2026-11-12',
    stars: 5,
    text: '泰式SPA力度到位，腰腿酸软明显缓解。到店环境干净，和服务描述一致。',
    tags: ['力度到位', '环境好'],
  },
  {
    id: 'cmr-03',
    cat: 'good',
    avatar: '/static/proto/avatars/avatar-w1.jpg',
    name: '陈女士',
    time: '2026-11-10',
    stars: 5,
    text: '通络培元做完整个人都轻松了，技师人很好，全程沟通舒服，值得回购。',
    tags: ['态度好'],
  },
  {
    id: 'cmr-04',
    cat: 'good',
    avatar: '/static/proto/avatars/avatar-w2.jpg',
    name: '赵先生',
    time: '2026-11-08',
    stars: 5,
    text: '中式推拿性价比很高，60分钟强度刚好，师傅手上有功夫，缓解了一天的疲劳。',
    tags: ['性价比高'],
  },
])

const visible = computed(() =>
  activeKey.value === 'all'
    ? list.value
    : list.value.filter(r => r.cat === activeKey.value),
)

/* 空态：筛选无结果时展示；加载更多：无结果时隐藏（对齐 list-filter.js） */
const emptyVisible = computed(() => visible.value.length === 0)
const moreVisible = computed(() => visible.value.length > 0)

/* ============ 交互 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  uni.navigateBack()
}

function filter(key: string) {
  activeKey.value = key
}

function resetFilter() {
  activeKey.value = 'all'
  say('切回全部评价')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">用户评价</text>

    <!-- 吸顶页头 -->
    <app-page-head title="用户评价" sub="婉娜健康 · 全部评价" mode="bar" modifier="page-head--float" back-label="返回商户详情" @back="handleBack" />

    <!-- 演示数据角标（56 计划 §5-Q3 甲：M1 无接口，展示原型示例数据） -->
    <view class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">当前展示原型示例数据，后续版本接入真实接口</text>
    </view>

    <!-- 评分汇总卡 -->
    <section class="score-card" aria-label="评分汇总">
      <!-- uni-app <text> 会丢弃内部非 text 标签，故用 view 承载，保留原型 <small> 子元素 -->
      <view class="score-card__num">
        5.0<small> / 5</small>
      </view>
      <view class="score-card__meta">
        <view class="stars" aria-hidden="true">
          <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
          <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
          <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
          <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
          <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
        </view>
        <text>全部 <text class="b">153</text> 单 · 满意度 <text class="b">100%</text></text>
        <text>共 <text class="b">89</text> 条评价</text>
      </view>
    </section>

    <!-- 评价筛选 -->
    <view class="chips chips--scroll" aria-label="评价筛选">
      <view
        v-for="c in CHIPS"
        :key="c.key"
        class="chip"
        :class="{ 'is-on': activeKey === c.key }"
        :aria-pressed="activeKey === c.key ? 'true' : 'false'"
        @tap="filter(c.key)"
      >
        {{ c.label }}
      </view>
    </view>

    <!-- 评价列表 -->
    <section class="review-list review-list--page review-list--flush" aria-label="评价列表">
      <article
        v-for="r in list"
        v-show="visible.includes(r)"
        :key="r.id"
        class="review-card"
        :data-cat="r.cat"
      >
        <view class="review-card__head">
          <view class="review-card__avatar">
            <image :src="r.avatar" lazy-load mode="aspectFill" />
          </view>
          <text class="review-card__name">{{ r.name }}</text>
          <text class="review-card__time">{{ r.time }}</text>
        </view>
        <view class="review-card__stars" aria-label="五星好评">
          <image
            v-for="n in r.stars"
            :key="n"
            class="icon"
            src="/static/proto/icons/i-star.svg"
            mode="aspectFit"
          />
        </view>
        <text class="review-card__text">{{ r.text }}</text>
        <view class="review-card__tags">
          <text v-for="t in r.tags" :key="t" class="review-card__tag">{{ t }}</text>
        </view>
      </article>

      <!-- 加载更多 -->
      <view v-show="moreVisible" class="more-loading">
        <image class="icon" src="/static/proto/icons/i-loading-muted.svg" mode="aspectFit" />
        上拉加载更多 · 已加载 {{ visible.length }} / 89 条评价
      </view>
    </section>

    <!-- 空态（筛选无结果时展示） -->
    <view v-show="emptyVisible" class="empty-state empty-state--compact">
      <image class="icon" src="/static/proto/icons/i-empty-rule.svg" mode="aspectFit" />
      <view class="empty-state__text">
        <text>该评分区间暂无评价</text>
        <text>换个筛选看看？</text>
      </view>
      <view class="btn btn--primary" @tap="resetFilter">
        看全部评价
      </view>
    </view>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchant-reviews.html <style>（.score-card 为页内私有，逐条搬运；
 * .review-card 系列走共享层 controls.scss，.stars 走共享层 app-shell.scss）。
 * 下列为 uni-app 编译适配（共享层元素选择器 img / b 不匹配 uni-image / uni-text）。 */

/* ── 评分汇总卡（原型页内 <style>） ── */
.score-card {
  margin: var(--space-md) var(--page-gutter) 0;
  padding: var(--space-md) var(--space-lg);
  display: flex;
  align-items: center;
  gap: var(--space-lg);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.score-card__num {
  font-family: var(--font-num);
  font-size: var(--text-3xl, 34px);
  font-weight: 800;
  color: var(--color-ink);
}

.score-card__num small {
  font-size: var(--text-sm);
  color: var(--color-muted);
  font-weight: 400;
}

.score-card__meta {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
  font-size: var(--text-sm);
  color: var(--color-muted);
}

.score-card__meta .b {
  color: var(--color-ink);
  font-weight: 700;
}

/* ── uni-app 编译适配 ── */

/* 原型 .review-card__avatar img（共享层写 img，不匹配 uni-image） */
.review-card__avatar :deep(uni-image) {
  display: block;
  width: 100%;
  height: 100%;
}

/* 原型 .review-card__text 是 <p>（块级），vue 用 text 需补 display:block */
.review-card__text {
  display: block;
}

/* 空态文案（原型为无类 <p> + <br>；按项目既有口径用 .empty-state__text 两行） */
.empty-state__text {
  font-size: var(--text-md);
  line-height: 1.5;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：评价列表加载即一次轻升（仅一次）。
 * 点按反馈：筛选/重置按钮按下微缩，过渡走令牌。 */
@keyframes mrv-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > .stack {
  animation: mrv-rise var(--dur-long) var(--ease-out) both;
}

.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
  }

  &--primary:active {
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
