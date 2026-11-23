<script lang="ts" setup>
/**
 * 心飞到家 · C 端商户动态
 * 1:1 复刻 docs/prototypes/c-merchant-feed.html
 * 结构：吸顶页头（返回 + 标题 + 副标题）→ 动态分类 chip 条
 *       → 动态卡列表（3 条，文 + 图）+ 加载更多 + 空态
 * 交互：list-filter.js 同构（chips 切换 + data-cat 过滤 + 空态/加载更多显隐）
 * 数据：M1 先用原型示例数据（婉娜健康 3 条动态 / 12 条总量），后续版本接 08 接口
 */
import { computed, ref } from 'vue'
import DemoBadge from '@/components/demo-badge.vue'

defineOptions({ name: 'MerchantFeed' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '商户动态',
  },
})

interface IChip {
  label: string
  key: string
}

interface IFeed {
  id: string
  cat: string
  avatar: string
  name: string
  sub: string
  time: string
  text: string
  img: string
}

const CHIPS = ref<IChip[]>([
  { label: '全部', key: 'all' },
  { label: '项目上新', key: 'project' },
  { label: '优惠活动', key: 'promo' },
  { label: '门店动态', key: 'store' },
])

const activeKey = ref<string>('all')

const list = ref<IFeed[]>([
  {
    id: 'cmf-01',
    cat: 'project',
    avatar: '/static/proto/avatars/tech-senior.jpg',
    name: '婉娜健康',
    sub: '官方账号',
    time: '11-15',
    text: '本店新增「肩颈舒缓 45 分钟」短时项目，适合午休间隙放松，欢迎预约体验。',
    img: '/static/proto/deals/deal-shoulder.jpg',
  },
  {
    id: 'cmf-02',
    cat: 'promo',
    avatar: '/static/proto/avatars/tech-senior.jpg',
    name: '婉娜健康',
    sub: '官方账号',
    time: '11-10',
    text: '本月满 3 单赠足疗按摩 1 次，下单后自动累计，客服确认后发放。',
    img: '/static/proto/deals/deal-head.jpg',
  },
  {
    id: 'cmf-03',
    cat: 'store',
    avatar: '/static/proto/avatars/tech-senior.jpg',
    name: '婉娜健康',
    sub: '官方账号',
    time: '11-01',
    text: '门店形象照已更新（2026.10.01 上传），环境实拍，欢迎到店体验。',
    img: '/static/proto/hero/detail-hero.jpg',
  },
])

const visible = computed(() =>
  activeKey.value === 'all'
    ? list.value
    : list.value.filter(f => f.cat === activeKey.value),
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
  say('切回全部分类')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">商户动态</text>

    <!-- 吸顶页头 -->
    <app-page-head title="商户动态" sub="婉娜健康 · 3 条动态" mode="bar" modifier="page-head--float" back-label="返回商户详情" @back="handleBack" />

    <!-- 演示数据角标（56 计划 §5-Q3 甲：M1 无接口，展示原型示例数据） -->
    <view class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">当前展示原型示例数据，后续版本接入真实接口</text>
    </view>

    <!-- 动态分类筛选 -->
    <view class="chips chips--scroll" aria-label="动态分类筛选">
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

    <!-- 动态列表 -->
    <section class="feed-list" aria-label="商户动态列表">
      <article
        v-for="f in list"
        v-show="visible.includes(f)"
        :key="f.id"
        class="feed-card"
        :data-cat="f.cat"
      >
        <view class="feed-card__head">
          <view class="feed-card__avatar">
            <image :src="f.avatar" lazy-load mode="aspectFill" />
          </view>
          <view>
            <view class="feed-card__name">
              {{ f.name }}
            </view>
            <view class="feed-card__sub">
              {{ f.sub }}
            </view>
          </view>
          <text class="feed-card__time">{{ f.time }}</text>
        </view>
        <text class="feed-card__text">{{ f.text }}</text>
        <image class="feed-card__img" :src="f.img" lazy-load mode="aspectFill" />
      </article>

      <!-- 加载更多 -->
      <view v-show="moreVisible" class="more-loading">
        <image class="icon" src="/static/proto/icons/i-loading-muted.svg" mode="aspectFit" />
        上拉加载更多 · 已加载 {{ visible.length }} / 12 条动态
      </view>
    </section>

    <!-- 空态（筛选无结果时展示） -->
    <view v-show="emptyVisible" class="empty-state empty-state--compact">
      <image class="icon" src="/static/proto/icons/i-empty-rule.svg" mode="aspectFit" />
      <view class="empty-state__text">
        <text>该分类暂无动态</text>
        <text>看看其他分类？</text>
      </view>
      <view class="btn btn--primary" @tap="resetFilter">
        看全部动态
      </view>
    </view>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchant-feed.html <style>（feed 组件为页内私有，逐条搬运）。
 * 下列末两条为 uni-app 编译适配（共享层元素选择器 img 不匹配 uni-image）。 */

.feed-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: 0 var(--page-gutter);
}

.feed-card {
  padding: var(--space-md) var(--space-lg);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.feed-card__head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.feed-card__avatar {
  flex: none;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  background: var(--color-accent-mid);
}

.feed-card__name {
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}

.feed-card__sub {
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.feed-card__time {
  margin-left: auto;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.feed-card__text {
  margin-top: var(--space-sm);
  font-size: var(--text-md);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

.feed-card__img {
  margin-top: var(--space-sm);
  width: 100%;
  aspect-ratio: 3 / 2;
  border-radius: var(--radius-sm);
}

/* ── uni-app 编译适配 ── */

/* 原型 .feed-card__avatar img（不匹配 uni-image） */
.feed-card__avatar :deep(uni-image) {
  display: block;
  width: 100%;
  height: 100%;
}

/* 原型 .feed-card__text 是 <p>（块级），vue 用 text 需补 display:block */
.feed-card__text {
  display: block;
}

/* uni-image 默认 320×240，需显式覆盖高度，否则 aspect-ratio 不生效 */
.feed-card__img {
  display: block;
  height: auto;
}

/* 空态文案（原型为无类 <p> + <br>；按项目既有口径用 .empty-state__text 两行） */
.empty-state__text {
  font-size: var(--text-md);
  line-height: 1.5;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：动态列表加载即一次轻升（仅一次）。
 * 点按反馈：筛选/重置按钮按下微缩，过渡走令牌。 */
@keyframes mf-rise {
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
  animation: mf-rise var(--dur-long) var(--ease-out) both;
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
