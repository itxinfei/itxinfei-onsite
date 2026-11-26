<script lang="ts" setup>
/**
 * 心飞到家 · C 端技师列表（搜索结果）
 * 1:1 复刻 docs/prototypes/c-therapist-list.html
 * 结构：返回 + 搜索 + 筛选顶栏 → 排序条 → 筛选 chip 条 → 技师卡列表 + 上拉加载 + 空态
 * 数据：08 §2.3 GET /api/v1/user/therapist/list（真实数据，2026-11-21 接线）；
 * 未登录 / 接口失败 / 返回空时回落原型示例数据（56 计划 §5-Q3 甲，与 order/list 同口径）。
 *
 * M1 字段口径（TherapistListItemResp）：仅 id/name/avatar/gender/rating/level/distance/
 * tags[]/services[]（前 3 条摘要）/isFavorite。原型中「从业年限/接单量/好评率/评价摘要/
 * 今晚可约时段」无后端字段来源，本页不渲染（不发明字段，AGENTS §3.1）。
 */
import { onLoad, onReachBottom } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { fenToYuan } from '@/api/service'
import { formatDistance, getTherapistList, levelLabel } from '@/api/therapist'
import type { ITherapistListItem, ITherapistListQuery } from '@/api/therapist'
import DemoBadge from '@/components/demo-badge.vue'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'TherapistList' })

const tokenStore = useTokenStore()

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '技师列表',
  },
})

/**
 * 排序条（原型 6 项；「综合」无箭头，距离/评分带排序箭头）
 * 后端 sort 仅支持 distance/rating/orders（08 §2.3），其余项点击提示暂不支持。
 */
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

/* ============ 列表数据（08 §2.3 GET /user/therapist/list） ============ */
const PAGE_SIZE = 20
/** 头像缺省占位（后端 avatar 为空时） */
const FALLBACK_AVATAR = '/static/proto/avatars/tech-senior.jpg'

/** 原型示例数据（c-therapist-list.html：王师傅 / 李师傅 / 张师傅） */
const DEMO_THERAPISTS: ITherapistListItem[] = [
  {
    id: 'T20260001',
    name: '王师傅',
    avatar: '/static/proto/avatars/tech-senior.jpg',
    gender: 1,
    rating: 4.9,
    level: 4,
    distance: 0.8,
    tags: ['红牌技师', '实名认证', '本月 TOP1', '肩颈专精', '女客推荐'],
    services: [{ serviceId: 'S20260001', name: '中式全身推拿', duration: 90, price: '16800' }],
    isFavorite: false,
  },
  {
    id: 'T20260002',
    name: '李师傅',
    avatar: '/static/proto/avatars/tech-expert.jpg',
    gender: 1,
    rating: 4.8,
    level: 3,
    distance: 1.2,
    tags: ['实名认证', '好评王', '全身推拿', '精油 SPA'],
    services: [{ serviceId: 'S20260002', name: '全身推拿', duration: 90, price: '19800' }],
    isFavorite: true,
  },
  {
    id: 'T20260003',
    name: '张师傅',
    avatar: '/static/proto/avatars/tech-care.jpg',
    gender: 1,
    rating: 4.7,
    level: 3,
    distance: 1.8,
    tags: ['实名认证', '足疗', '头部减压'],
    services: [{ serviceId: 'S20260003', name: '足疗', duration: 60, price: '12800' }],
    isFavorite: false,
  },
]

/** 原型「已加载 3 / 23 位技师」汇总口径（示例仅列 3 条明细） */
const DEMO_TOTAL = 23

const list = ref<ITherapistListItem[]>([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const finished = ref(false)

/** true = 当前渲染的是原型示例数据（未登录 / 接口失败 / 接口返回空） */
const isDemo = ref(false)

function useDemo(reason: string) {
  list.value = DEMO_THERAPISTS
  total.value = DEMO_TOTAL
  finished.value = true
  isDemo.value = true
  console.warn('技师列表回落原型示例数据：', reason)
}

const query = ref<ITherapistListQuery>({
  sort: 'rating',
  pageNum: 1,
  pageSize: PAGE_SIZE,
})

const empty = computed(() => !loading.value && list.value.length === 0)

async function loadList(reset = false) {
  // 演示态不再请求（无真实数据可翻页），避免重复回落
  if (loading.value || isDemo.value)
    return
  // 未登录直接展示原型示例数据（与 order/list 同口径），避免空等接口超时
  if (!tokenStore.hasLogin) {
    useDemo('未登录')
    return
  }
  loading.value = true
  if (reset) {
    pageNum.value = 1
    finished.value = false
  }
  try {
    query.value.pageNum = pageNum.value
    query.value.pageSize = PAGE_SIZE
    const res = await getTherapistList(query.value, { hideErrorToast: true })
    const rows = res?.list ?? []
    list.value = reset ? rows : [...list.value, ...rows]
    total.value = res?.total ?? 0
    finished.value = list.value.length >= total.value
    isDemo.value = false
    if (!list.value.length) {
      useDemo('接口返回空列表')
    }
    else if (!reset) {
      pageNum.value += 1
    }
  }
  catch (e) {
    console.error('加载技师列表失败:', e)
    useDemo('接口不可用')
    say('技师列表加载失败，已显示示例技师')
  }
  finally {
    loading.value = false
  }
}

onLoad(() => loadList(true))

onReachBottom(() => {
  if (!loading.value && !finished.value)
    loadList()
})

/* ============ 交互 ============ */
const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  uni.navigateBack()
}

function handleSearch() {
  uni.navigateTo({ url: '/pages/search/index' })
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

/**
 * 确定：把面板条件写回 chip 条。
 * 后端 list 仅支持 level 参数（08 §2.3），距离/评分/标签无对应入参，
 * 选中这些条件时提示「M1 暂不支持」，不发明参数（AGENTS §3.1）。
 */
function applyFilter() {
  applied.value = { ...draft.value }
  CHIPS.value[4].on = Boolean(applied.value.level)
  query.value.level = applied.value.level ? LEVELS.indexOf(applied.value.level) + 1 : undefined
  filterOpen.value = false
  if (!applied.value.level)
    say('该筛选条件暂不支持')
  loadList(true)
}

/** 排序：仅 distance/rating/orders 有后端参数（08 §2.3），其余提示暂不支持 */
function handleSort(key: string) {
  if (!['default', 'distance', 'rating', 'orders'].includes(key)) {
    say('该排序方式暂不支持')
    return
  }
  activeSort.value = key
  query.value.sort = key === 'default' ? 'rating' : key as ITherapistListQuery['sort']
  // 演示态本地重排（真实数据由接口 sort 参数处理）；接单量无契约字段，无法本地排序
  if (isDemo.value) {
    if (key === 'orders') {
      say('演示数据不支持按接单量排序')
      return
    }
    const rows = [...list.value]
    if (key === 'distance')
      rows.sort((a, b) => (a.distance ?? 999) - (b.distance ?? 999))
    else if (key === 'rating')
      rows.sort((a, b) => b.rating - a.rating)
    list.value = rows
    return
  }
  loadList(true)
}

function toggleChip(index: number) {
  // 「等级 ▼」「标签 ▼」chip 点击打开筛选面板（原型 215/216 ▼）
  if (index === 4 || index === 5) {
    openFilter()
    return
  }
  CHIPS.value[index].on = !CHIPS.value[index].on
  say('该筛选条件暂不支持')
}

function handleCard(item: ITherapistListItem) {
  // 详情页无演示回落，演示态仅提示（与 order/list 演示态口径一致）
  if (isDemo.value) {
    say('当前为演示数据，登录后查看真实技师')
    return
  }
  uni.navigateTo({ url: `/pages/therapist/detail?id=${item.id}` })
}

function handleBook(item: ITherapistListItem) {
  if (isDemo.value) {
    say('当前为演示数据，登录后预约真实技师')
    return
  }
  uni.navigateTo({ url: `/pages/order/create?therapistId=${item.id}&therapistName=${encodeURIComponent(item.name)}` })
}

function handleExpand() {
  say('扩大搜索范围至 10km')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">技师列表</text>

    <!-- A 顶栏：返回 + 搜索框 + 筛选入口 -->
    <header class="page-head page-head--bar">
      <view class="head-back" @tap="handleBack" hover-class="press-hover" :hover-stay-time="80">
        <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
      </view>
      <view class="search-entry" @tap="handleSearch" hover-class="press-hover" :hover-stay-time="80">
        <image class="icon" src="/static/proto/icons/i-search-muted.svg" mode="aspectFit" />
        <text class="search-entry__text">搜索技师或商圈</text>
        <view class="search-entry__near">
          <image class="icon" src="/static/proto/icons/i-65-accent.svg" mode="aspectFit" />
          附近
        </view>
      </view>
      <view class="filter-btn" @tap="openFilter" hover-class="press-hover" :hover-stay-time="80">
        <image class="icon" src="/static/proto/icons/i-filter-ink2.svg" mode="aspectFit" />
        筛选
        <view class="filter-btn__dot" />
      </view>
    </header>

    <!-- 演示数据角标（56 计划 §5-Q3 甲：未登录/接口不可用时展示原型示例数据） -->
    <view v-if="isDemo" class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">未登录或接口不可用，当前展示原型示例技师</text>
    </view>

    <!-- C 排序条 -->
    <view class="sort-bar">
      <view
        v-for="s in SORTS"
        :key="s.key"
        class="sort-btn"
        :class="{ 'is-on': activeSort === s.key }"
        @tap="handleSort(s.key)"
        hover-class="press-hover"
        :hover-stay-time="80"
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
        hover-class="press-hover"
        :hover-stay-time="80"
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
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        <view class="therapist-card__avatar">
          <image class="therapist-card__img" :src="item.avatar || FALLBACK_AVATAR" lazy-load mode="aspectFill" />
        </view>

        <view class="therapist-card__body">
          <view class="tc-top">
            <text class="tc-name">{{ item.name }}</text>
            <text v-if="levelLabel(item.level)" class="tc-level" :class="{ 'tc-level--expert': item.level === 3 || item.level === 4 }">
              {{ levelLabel(item.level) }}
            </text>
            <view class="tc-rating">
              <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
              {{ Number(item.rating).toFixed(1) }}
            </view>
          </view>

          <view class="tc-distance">
            <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
            距您 {{ formatDistance(item.distance) }}
          </view>

          <view v-if="item.tags.length" class="tc-tags">
            <text v-for="t in item.tags" :key="t" class="tag">{{ t }}</text>
          </view>

          <!-- 已绑定服务摘要（TherapistListItemResp.services，前 3 条） -->
          <view v-if="item.services.length" class="tc-services">
            <text v-for="s in item.services" :key="s.serviceId" class="tc-service">
              {{ s.name }} {{ s.duration }}min · ¥{{ fenToYuan(s.price) }}
            </text>
          </view>

          <view class="tc-foot">
            <view class="tc-price">
              <template v-if="item.services.length">
                <text class="b">¥{{ fenToYuan(item.services[0].price) }}</text>
                <text class="s">起</text>
              </template>
              <text v-else class="s">暂无可约服务</text>
            </view>
            <view class="btn" @tap.stop="handleBook(item)">
              立即预约
            </view>
          </view>
        </view>
      </view>

      <!-- 加载更多 -->
      <view class="more-loading">
        <image v-if="!finished" class="icon" src="/static/proto/icons/i-loading-muted.svg" mode="aspectFit" />
        {{ finished ? '已加载全部' : '上拉加载更多' }} · 已加载 {{ list.length }} / {{ total }} 位技师
      </view>
    </view>

    <!-- 空态（切换条件无结果时展示） -->
    <view v-if="empty" class="empty-state">
      <image class="icon" src="/static/proto/icons/i-empty-rule.svg" mode="aspectFit" />
      <view class="empty-state__text">
        <text>该服务 5km 内暂无技师</text>
        <text>试试扩大搜索范围？</text>
      </view>
      <view class="btn btn--primary" @tap="handleExpand" hover-class="press-hover" :hover-stay-time="80">
        扩大至 10km
      </view>
    </view>

    <!-- 筛选面板（点击「筛选」或「等级 ▼ / 标签 ▼」后显示） -->
    <view v-if="filterOpen" class="sheet-scrim" @tap="closeFilter" />
    <view v-if="filterOpen" class="sheet" role="dialog" aria-label="筛选">
      <view class="sheet__grab" />
      <view class="sheet__head">
        <text class="sheet__title">筛选</text>
        <view class="sheet__close" @tap="closeFilter" hover-class="press-hover" :hover-stay-time="80">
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
              hover-class="press-hover"
              :hover-stay-time="80"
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
              hover-class="press-hover"
              :hover-stay-time="80"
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
              hover-class="press-hover"
              :hover-stay-time="80"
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
              hover-class="press-hover"
              :hover-stay-time="80"
            >
              <text>{{ t }}</text>
            </view>
          </view>
        </view>
      </view>
      <view class="sheet__foot">
        <view class="sheet__btn sheet__btn--ghost" @tap="resetFilter" hover-class="press-hover" :hover-stay-time="80">
          <text>重置</text>
        </view>
        <view class="sheet__btn sheet__btn--primary" @tap="applyFilter" hover-class="press-hover" :hover-stay-time="80">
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

/* 服务摘要（真实数据 TherapistListItemResp.services） */
.tc-services {
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
  margin-top: var(--space-xs);
}

.tc-service {
  font-size: var(--text-xs);
  color: var(--color-ink-2);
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
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}

.therapist-card {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.985);
    box-shadow: var(--shadow-lift);
  }
}

.tc-foot .btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
