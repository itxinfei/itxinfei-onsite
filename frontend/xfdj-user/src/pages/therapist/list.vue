<script lang="ts" setup>
/**
 * 心飞到家 · C 端技师列表（搜索结果）
 * 1:1 复刻 docs/prototypes/c-therapist-list.html
 * 结构：返回 + 搜索 + 筛选顶栏 → 排序条 → 筛选 chip 条 → 技师卡列表（3 条）+ 加载更多 + 空态
 * 数据：M1 先用原型示例数据（3 位技师 / 23 位总量），后续版本接 08 接口
 */
import { computed, ref } from 'vue'
import DemoBadge from '@/components/demo-badge.vue'

defineOptions({ name: 'TherapistList' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '技师列表',
  },
})

interface ITherapist {
  id: string
  name: string
  level: string
  levelClass: string
  rating: string
  years: string
  orders: string
  goodRate: string
  distance: string
  duration: string
  tags: { label: string, type: 'default' | 'brand' | 'alert' }[]
  skills: string[]
  review: string
  slots: string
  price: string
  avatar: string
}

/** 排序条（原型 6 项；「综合」无箭头，距离/评分带排序箭头） */
const SORTS = [
  { key: 'default', label: '综合', arrow: false },
  { key: 'distance', label: '距离', arrow: true },
  { key: 'rating', label: '评分', arrow: true },
  { key: 'good', label: '好评率', arrow: false },
  { key: 'orders', label: '接单量', arrow: false },
  { key: 'new', label: '新人', arrow: false },
] as const

/** 筛选 chip 条（原型 6 项，默认选中：5km 内 / 只看在线） */
const CHIPS = ref([
  { label: '5km 内', on: true },
  { label: '4.8 分以上', on: false },
  { label: '今日可约', on: false },
  { label: '只看在线', on: true },
  { label: '等级 ▼', on: false },
  { label: '标签 ▼', on: false },
])

const activeSort = ref<string>('default')

const list = ref<ITherapist[]>([
  {
    id: '1',
    name: '王师傅',
    level: '金牌',
    levelClass: '',
    rating: '4.9',
    years: '8 年',
    orders: '2,341 单',
    goodRate: '98%',
    distance: '0.8km',
    duration: '12min',
    tags: [
      { label: '红牌技师', type: 'alert' },
      { label: '实名认证', type: 'brand' },
      { label: '本月 TOP1', type: 'default' },
    ],
    skills: ['肩颈专精', '女客推荐'],
    review: '手法专业，力道适中，推荐',
    slots: '19:00 / 20:30',
    price: '168',
    avatar: '/static/proto/avatars/tech-senior.jpg',
  },
  {
    id: '2',
    name: '李师傅',
    level: '专家',
    levelClass: 'tc-level--expert',
    rating: '4.8',
    years: '6 年',
    orders: '1,856 单',
    goodRate: '96%',
    distance: '1.2km',
    duration: '18min',
    tags: [
      { label: '实名认证', type: 'brand' },
      { label: '好评王', type: 'default' },
    ],
    skills: ['全身推拿', '精油 SPA'],
    review: '手法很稳，全程很放松，会回购',
    slots: '20:00 / 21:30',
    price: '198',
    avatar: '/static/proto/avatars/tech-expert.jpg',
  },
  {
    id: '3',
    name: '张师傅',
    level: '专家',
    levelClass: 'tc-level--expert',
    rating: '4.7',
    years: '5 年',
    orders: '1,203 单',
    goodRate: '95%',
    distance: '1.8km',
    duration: '22min',
    tags: [{ label: '实名认证', type: 'brand' }],
    skills: ['足疗', '头部减压'],
    review: '足底手法很好，做完很解乏',
    slots: '19:30 / 21:00',
    price: '128',
    avatar: '/static/proto/avatars/tech-care.jpg',
  },
])

const empty = computed(() => list.value.length === 0)

/* ============ 交互 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  uni.navigateBack()
}

function handleSearch() {
  say('搜索技师或商圈')
}

/* ============ 筛选面板（原型 c-therapist-list.html:188「弹出筛选面板」） ============ */
const filterOpen = ref(false)
const DISTANCES = ['3km 内', '5km 内', '10km 内', '不限']
const RATINGS = ['4.5 分以上', '4.8 分以上', '不限']
const LEVELS = ['新人', '资深', '专家', '金牌']
const TAGS = ['红牌技师', '好评王', '新人', '超人气']

interface IFilterDraft {
  distance: string
  rating: string
  level: string
  tag: string
}

const EMPTY_FILTER: IFilterDraft = { distance: '5km 内', rating: '4.8 分以上', level: '', tag: '' }
const draft = ref<IFilterDraft>({ ...EMPTY_FILTER })
const applied = ref<IFilterDraft>({ ...EMPTY_FILTER })

function openFilter() {
  draft.value = { ...applied.value }
  filterOpen.value = true
}

function closeFilter() {
  filterOpen.value = false
}

function resetFilter() {
  draft.value = { ...EMPTY_FILTER }
}

/** 确定：把面板条件写回 chip 条（距离/评分/等级/标签） */
function applyFilter() {
  applied.value = { ...draft.value }
  CHIPS.value[0].on = applied.value.distance === '5km 内'
  CHIPS.value[1].on = applied.value.rating === '4.8 分以上'
  CHIPS.value[4].on = Boolean(applied.value.level)
  CHIPS.value[5].on = Boolean(applied.value.tag)
  filterOpen.value = false
  say('已应用筛选条件')
}

function handleSort(key: string) {
  activeSort.value = key
}

function toggleChip(index: number) {
  // 「等级 ▼」「标签 ▼」chip 点击打开筛选面板（原型 215/216 ▼）
  if (index === 4 || index === 5) {
    openFilter()
    return
  }
  CHIPS.value[index].on = !CHIPS.value[index].on
}

function handleCard(item: ITherapist) {
  uni.navigateTo({ url: `/pages/therapist/detail?id=${item.id}` })
}

function handleBook(item: ITherapist) {
  uni.navigateTo({ url: `/pages/order/create?therapistId=${item.id}&therapistName=${encodeURIComponent(item.name)}` })
}

function handleExpand() {
  say('扩大搜索范围至 10km')
}
</script>

<template>
  <view class="app app--bottom-lg">
    <text class="visually-hidden">技师列表</text>

    <!-- A 顶栏：返回 + 搜索框 + 筛选入口 -->
    <header class="page-head page-head--bar">
      <view class="head-back" @tap="handleBack">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <view class="search-entry" @tap="handleSearch">
        <image class="icon" src="/static/proto/icons/i-search-muted.svg" mode="aspectFit" />
        <text class="search-entry__text">搜索技师或商圈</text>
        <view class="search-entry__near">
          <image class="icon" src="/static/proto/icons/i-65-accent.svg" mode="aspectFit" />
          附近
        </view>
      </view>
      <view class="filter-btn" @tap="openFilter">
        <image class="icon" src="/static/proto/icons/i-filter-ink2.svg" mode="aspectFit" />
        筛选
        <view class="filter-btn__dot" />
      </view>
    </header>

    <!-- 演示数据角标（56 计划 §5-Q3 甲：M1 无接口，展示原型示例数据） -->
    <view class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">当前展示原型示例数据，后续版本接入真实接口</text>
    </view>

    <!-- C 排序条 -->
    <view class="sort-bar">
      <view
        v-for="s in SORTS"
        :key="s.key"
        class="sort-btn"
        :class="{ 'is-on': activeSort === s.key }"
        @tap="handleSort(s.key)"
      >
        {{ s.label }}
        <image
          v-if="s.arrow"
          class="icon"
          :src="activeSort === s.key ? '/static/proto/icons/i-sort-accent.svg' : '/static/proto/icons/i-sort-ink2.svg'"
          mode="aspectFit"
        />
      </view>
    </view>

    <!-- D 筛选 chip 条 -->
    <view class="filter-chips">
      <view
        v-for="(c, i) in CHIPS"
        :key="c.label"
        class="chip chip--sm"
        :class="{ 'is-on': c.on }"
        @tap="toggleChip(i)"
      >
        {{ c.label }}
      </view>
    </view>

    <!-- 技师卡列表 -->
    <view class="stack stack--pad-top">
      <view
        v-for="item in list"
        :key="item.id"
        class="therapist-card"
        @tap="handleCard(item)"
      >
        <view class="therapist-card__avatar">
          <image class="therapist-card__img" :src="item.avatar" mode="aspectFill" />
          <view class="therapist-card__online" />
        </view>

        <view class="therapist-card__body">
          <view class="tc-top">
            <text class="tc-name">{{ item.name }}</text>
            <text class="tc-level" :class="item.levelClass">{{ item.level }}</text>
            <view class="tc-rating">
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              {{ item.rating }}
            </view>
          </view>

          <view class="tc-stats">
            <text>从业 <text class="b">{{ item.years }}</text></text>
            <text class="dot-sep">·</text>
            <text>已接 <text class="b">{{ item.orders }}</text></text>
            <text class="dot-sep">·</text>
            <text>好评 <text class="b">{{ item.goodRate }}</text></text>
          </view>

          <view class="tc-distance">
            <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
            距您 {{ item.distance }} · 预计 {{ item.duration }} 到达
          </view>

          <view class="tc-tags">
            <text
              v-for="t in item.tags"
              :key="t.label"
              class="tag"
              :class="t.type === 'brand' ? 'tag--brand' : t.type === 'alert' ? 'tag--alert' : ''"
            >
              {{ t.label }}
            </text>
          </view>

          <view class="tc-skill-tags">
            <text v-for="s in item.skills" :key="s" class="tag">{{ s }}</text>
          </view>

          <text class="tc-review">{{ item.review }}</text>

          <view class="tc-slots">
            <image class="icon" src="/static/proto/icons/i-slots-warn.svg" mode="aspectFit" />
            今晚 {{ item.slots }} 可约
          </view>

          <view class="tc-foot">
            <view class="tc-price">
              <text class="b">¥{{ item.price }}</text>
              <text class="s">起</text>
            </view>
            <view class="btn" @tap.stop="handleBook(item)">
              立即预约
            </view>
          </view>
        </view>
      </view>

      <!-- 加载更多 -->
      <view class="more-loading">
        <image class="icon" src="/static/proto/icons/i-loading-muted.svg" mode="aspectFit" />
        上拉加载更多 · 已加载 {{ list.length }} / 23 位技师
      </view>
    </view>

    <!-- 空态（切换条件无结果时展示） -->
    <view v-if="empty" class="empty-state">
      <image class="icon" src="/static/proto/icons/i-empty-rule.svg" mode="aspectFit" />
      <view class="empty-state__text">
        <text>该服务 5km 内暂无技师</text>
        <text>试试扩大搜索范围？</text>
      </view>
      <view class="btn btn--primary" @tap="handleExpand">
        扩大至 10km
      </view>
    </view>

    <!-- 筛选面板（点击「筛选」或「等级 ▼ / 标签 ▼」后显示） -->
    <view v-if="filterOpen" class="sheet-scrim" @tap="closeFilter" />
    <view v-if="filterOpen" class="sheet" role="dialog" aria-label="筛选">
      <view class="sheet__grab" />
      <view class="sheet__head">
        <text class="sheet__title">筛选</text>
        <view class="sheet__close" @tap="closeFilter">
          <image src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" />
        </view>
      </view>
      <view class="sheet__body">
        <view class="sheet__field">
          <text class="sheet__label">距离</text>
          <view class="sheet__opts">
            <view
              v-for="d in DISTANCES"
              :key="d"
              class="sheet__opt"
              :class="{ 'is-on': draft.distance === d }"
              @tap="draft.distance = d"
            >
              <text>{{ d }}</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <text class="sheet__label">评分</text>
          <view class="sheet__opts">
            <view
              v-for="r in RATINGS"
              :key="r"
              class="sheet__opt"
              :class="{ 'is-on': draft.rating === r }"
              @tap="draft.rating = r"
            >
              <text>{{ r }}</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <text class="sheet__label">等级</text>
          <view class="sheet__opts">
            <view
              v-for="l in LEVELS"
              :key="l"
              class="sheet__opt"
              :class="{ 'is-on': draft.level === l }"
              @tap="draft.level = draft.level === l ? '' : l"
            >
              <text>{{ l }}</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <text class="sheet__label">标签</text>
          <view class="sheet__opts">
            <view
              v-for="t in TAGS"
              :key="t"
              class="sheet__opt"
              :class="{ 'is-on': draft.tag === t }"
              @tap="draft.tag = draft.tag === t ? '' : t"
            >
              <text>{{ t }}</text>
            </view>
          </view>
        </view>
      </view>
      <view class="sheet__foot">
        <view class="sheet__btn sheet__btn--ghost" @tap="resetFilter">
          <text>重置</text>
        </view>
        <view class="sheet__btn sheet__btn--primary" @tap="applyFilter">
          <text>确定</text>
        </view>
      </view>
    </view>

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-therapist-list.html <style>（卡片私有组件）+ app.css 共享层
 * 注：原型原第 19-23 行「无选择器的 .search-entry 声明块」系 CSS 笔误（无 { 选择器，整块被解析器丢弃），
 * 2026-11-20 第 160 批修复为 .page-head--bar .search-entry { flex:1; min-width:0 }（外观归共享层，40 高白胶囊）。
 * 搜索框与 .sort-bar 均按原型修复后的渲染复刻。 */

/* ============ 顶栏：返回 + 搜索 + 筛选 ============ */
/* 搜索框撑满剩余宽度（原型修复后新增，外观见共享层 .search-entry） */
.page-head--bar .search-entry {
  flex: 1;
  min-width: 0;
}

/* ============ 排序条 ============ */
/* 原型 .sort-bar 主规则：padding 8/12、白底、下边框、gap 12 */
.sort-bar {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-xs) var(--page-gutter);
  overflow-x: auto;
  scrollbar-width: none;
  background: var(--color-paper);
  border-bottom: 1px solid var(--color-rule);
}

.sort-bar::-webkit-scrollbar {
  display: none;
}

/* ============ 筛选 chip 条 ============ */
.filter-chips {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  padding: var(--space-xs) var(--page-gutter);
  overflow-x: auto;
  scrollbar-width: none;
  background: var(--color-page-bg);
}

/* ============ 技师卡 ============ */
.therapist-card {
  display: flex;
  gap: var(--space-md);
  align-items: flex-start;
  /* 头像顶对齐（原型的 2026-11-17 修正：center 会使 64px 头像悬在卡中部） */
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.therapist-card__avatar {
  position: relative;
  flex: none;
  width: 64px;
  height: 64px;
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.therapist-card__img {
  display: block;
  width: 100%;
  height: 100%;
}

.therapist-card__online {
  position: absolute;
  right: var(--space-2xs);
  bottom: var(--space-2xs);
  width: 10px;
  height: 10px;
  background: var(--color-accent);
  border: 2px solid var(--color-paper);
  border-radius: 50%;
}

.therapist-card__body {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.tc-top {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}

.tc-name {
  font-size: var(--text-md);
  font-weight: 800;
  color: var(--color-ink-deep);
}

.tc-level {
  padding: 1px var(--space-tight);
  font-size: var(--text-2xs);
  font-weight: 600;
  color: var(--color-gold-ink);
  background: var(--color-gold);
  border-radius: var(--radius-2xs);
}

.tc-level--expert {
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
}

.tc-rating {
  display: inline-flex;
  align-items: center;
  gap: var(--space-3xs);
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-alert-strong);
}

.tc-rating .icon {
  width: 13px;
  height: 13px;
}

.tc-stats {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-top: 3px;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.tc-stats .dot-sep {
  opacity: 0.5;
}

.tc-stats .b {
  font-weight: 600;
  color: var(--color-ink-2);
}

.tc-distance {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-accent-deep);
}

.tc-distance .icon {
  width: 12px;
  height: 12px;
}

.tc-tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-xs);
}

.tc-skill-tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-2xs);
}

/* 原型是 <p>（block），vue text 默认 inline，显式 block 保证行盒高度一致 */
.tc-review {
  display: block;
  margin-top: 6px;
  font-size: var(--text-xs);
  line-height: 1.4;
  color: var(--color-muted);
}

.tc-review::before {
  content: '「';
  color: var(--color-rule-strong);
}

.tc-review::after {
  content: '」';
  color: var(--color-rule-strong);
}

.tc-slots {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-top: 6px;
  font-size: var(--text-xs);
  color: var(--color-ink-2);
}

.tc-slots .icon {
  width: 12px;
  height: 12px;
}

.tc-foot {
  display: flex;
  align-items: center;
  margin-top: auto;
  padding-top: var(--space-xs);
}

.tc-price {
  display: flex;
  align-items: baseline;
  gap: var(--space-3xs);
}

.tc-price .b {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-alert-cta);
}

.tc-price .s {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

/* 卡内 CTA（原型 .tc-foot .btn 内联修饰） */
.tc-foot .btn {
  min-height: var(--control-h-sm);
  margin-left: auto;
  padding: 0 var(--space-md);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-on-accent);
  background: var(--color-cta-grad);
  border: 0;
  border-radius: var(--radius-sm);
}

/* 空态文案（两行） */
.empty-state__text {
  font-size: var(--text-md);
  line-height: 1.5;
}

/* ============ 筛选面板（点击触发；结构同 index.vue 预约弹层） ============ */
.sheet-scrim {
  position: fixed;
  inset: 0;
  z-index: var(--z-modal);
  background: oklch(18% 0.02 160 / 0.42);
}

.sheet {
  position: fixed;
  bottom: 0;
  left: 50%;
  z-index: calc(var(--z-modal) + 1);
  display: flex;
  flex-direction: column;
  width: 100%;
  max-height: 86vh;
  background: var(--color-paper);
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
  box-shadow: 0 -12px 40px -18px oklch(30% 0.04 160 / 0.5);
  transform: translateX(-50%);
}

.sheet__grab {
  flex: none;
  width: 36px;
  height: var(--space-2xs);
  margin: var(--space-xs) auto 0;
  background: var(--color-rule-strong);
  border-radius: var(--radius-pill);
}

.sheet__head {
  flex: none;
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  padding: var(--space-sm) var(--page-gutter) var(--space-snug);
}

.sheet__title {
  flex: 1;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}

.sheet__close {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  background: var(--color-paper-3);
  border-radius: 50%;

  image {
    width: 14px;
    height: 14px;
  }
}

.sheet__body {
  flex: 1;
  padding: 0 var(--page-gutter) var(--space-xs);
  overflow-y: auto;
}

.sheet__field {
  margin-top: 14px;
}

.sheet__label {
  display: block;
  margin-bottom: var(--space-xs);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink);
}

.sheet__opts {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-xs);
}

.sheet__opt {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  height: var(--control-h-sm);
  padding: 0 14px;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-pill);

  &.is-on {
    font-weight: 700;
    color: var(--color-accent-ink);
    background: var(--color-accent-soft);
    border-color: var(--color-accent);
  }
}

.sheet__foot {
  flex: none;
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  padding: var(--space-sm) var(--page-gutter) calc(var(--space-sm) + env(safe-area-inset-bottom));
  border-top: 1px solid var(--color-rule);
}

.sheet__btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  height: var(--control-h);
  border-radius: var(--radius-pill);
  font-size: var(--text-md);
  font-weight: 700;
}

.sheet__btn--ghost {
  color: var(--color-ink-2);
  background: var(--color-paper-3);
}

.sheet__btn--primary {
  color: var(--color-on-accent);
  background: var(--color-accent);
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：技师列表加载即一次轻升（仅一次）。
 * 点按反馈：搜索入口、筛选钮、排序条、筛选 chip、技师卡、预约按钮按下微缩，过渡走令牌。 */
@keyframes tl-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.stack--pad-top {
  animation: tl-rise var(--dur-long) var(--ease-out) both;
}

.search-entry,
.filter-btn,
.sort-btn,
.chip {
  transition: transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}

.therapist-card {
  transition: transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.985);
    box-shadow: var(--shadow-lift);
  }
}

.tc-foot .btn {
  transition: transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
