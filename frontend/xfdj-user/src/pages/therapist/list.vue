<script lang="ts" setup>
import FgTabbar from '@/tabbar/index.vue'
import { allowGuest } from '@/utils/guest'
/**
 * 心飞到家 · C 端技师列表（搜索结果）
 * 1:1 复刻 docs/prototypes/c-therapist-list.html
 * 结构：顶栏 → 排序条 → 筛选 chip 条 → 技师卡列表 + 上拉加载 + 空态 + 筛选面板
 *       （顶栏/排序条/chip 条/技师卡/筛选面板已拆到 ./_components/）
 * 数据：08 §2.3 GET /api/v1/user/therapist/list（真实数据，2026-11-21 接线）；
 * 未登录 / 接口失败时回落原型示例数据；接口成功但返回空时保持真实空态。
 *
 * M1 字段口径（TherapistListItemResp）：仅 id/name/avatar/gender/rating/level/distance/
 * tags[]/services[]（前 3 条摘要）/isFavorite。原型中「从业年限/接单量/好评率/评价摘要/
 * 今晚可约时段」无后端字段来源，本页不渲染（不发明字段，AGENTS §3.1）。
 */
import { onLoad, onReachBottom, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { getTherapistList } from '@/api/therapist'
import type { ITherapistListItem, ITherapistListQuery } from '@/api/therapist'
import DemoBadge from '@/components/demo-badge.vue'
import { useRealNameGuard } from '@/hooks/useRealNameGuard'
import { useTokenStore } from '@/stores/token'
import { consumePendingTherapistTag } from '@/utils/therapist-route'
import SearchHead from './_components/search-head.vue'
import SortBar from './_components/sort-bar.vue'
import FilterChips from './_components/filter-chips.vue'
import TherapistCard from './_components/therapist-card.vue'
import FilterSheet from './_components/filter-sheet.vue'
import type { IChip, IFilterDraft } from './_components/list-types'

defineOptions({ name: 'TherapistList' })

const tokenStore = useTokenStore()
const { ensureRealName } = useRealNameGuard()

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '技师列表',
  },
})

/** 筛选 chip 条（原型 6 项，默认选中：5km 内 / 只看在线） */
const CHIPS = ref<IChip[]>([
  { label: '5km 内', on: true },
  { label: '4.8 分以上', on: false },
  { label: '今日可约', on: false },
  { label: '只看在线', on: true },
  { label: '等级 ▼', on: false },
  { label: '标签 ▼', on: false },
])

const ROUTE_TAGS = new Map([
  ['shoulder', '肩颈推拿'],
  ['fullbody', '全身中式'],
  ['foot', '足疗按摩'],
  ['waist', '腰椎调理'],
  ['spa', '精油SPA'],
])
const routeTag = ref('')
const routeTagLabel = computed(() => ROUTE_TAGS.get(routeTag.value) ?? '')

function applyRouteTag(tag?: string) {
  routeTag.value = tag && ROUTE_TAGS.has(tag) ? tag : ''
  CHIPS.value[5].on = Boolean(routeTag.value)
}

const activeSort = ref<string>('default')

/* ============ 列表数据（08 §2.3 GET /user/therapist/list） ============ */
const PAGE_SIZE = 20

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

/** true = 当前渲染的是原型示例数据（未登录 / 接口失败） */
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
  if (!tokenStore.hasLogin && !allowGuest()) {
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
    if (!reset)
      pageNum.value += 1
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

onLoad((options) => {
  applyRouteTag(options?.tag || consumePendingTherapistTag())
  loadList(true)
})

onShow(() => {
  const pendingTag = consumePendingTherapistTag()
  if (pendingTag) {
    applyRouteTag(pendingTag)
    loadList(true)
  }
})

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
const LEVELS = ['新人', '资深', '专家', '金牌']

const EMPTY_FILTER: IFilterDraft = { distance: '5km 内', rating: '4.8 分以上', level: '', tag: '' }
const applied = ref<IFilterDraft>({ ...EMPTY_FILTER })

function openFilter() {
  filterOpen.value = true
}

function closeFilter() {
  filterOpen.value = false
}

/**
 * 确定：把面板条件写回 chip 条。
 * 后端 list 仅支持 level 参数（08 §2.3），距离/评分/标签无对应入参，
 * 选中这些条件时提示「M1 暂不支持」，不发明参数（AGENTS §3.1）。
 */
function applyFilter(draft: IFilterDraft) {
  applied.value = { ...draft }
  CHIPS.value[4].on = Boolean(draft.level)
  query.value.level = draft.level ? LEVELS.indexOf(draft.level) + 1 : undefined
  filterOpen.value = false
  if (!draft.level)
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

async function handleBook(item: ITherapistListItem) {
  if (isDemo.value) {
    say('当前为演示数据，登录后预约真实技师')
    return
  }
  if (!(await ensureRealName()))
    return
  uni.navigateTo({ url: `/pages/order/create?therapistId=${item.id}&therapistName=${encodeURIComponent(item.name)}` })
}

function handleExpand() {
  say('扩大搜索范围至 10km')
}
</script>

<template>
  <view class="app">
    <FgTabbar />
    <text class="visually-hidden">技师列表</text>

    <SearchHead @back="handleBack" @search="handleSearch" @filter="openFilter" />

    <view v-if="routeTagLabel" class="filter-hint" role="status" aria-live="polite" aria-atomic="true">
      <text>已选择「{{ routeTagLabel }}」 · 类目仅作提示，结果未收窄</text>
    </view>

    <!-- 演示数据角标（56 计划 §5-Q3 甲：未登录/接口不可用时展示原型示例数据） -->
    <view v-if="isDemo" class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">未登录或接口不可用，当前展示原型示例技师</text>
    </view>

    <SortBar :active="activeSort" @select="handleSort" />

    <FilterChips :chips="CHIPS" @toggle="toggleChip" />

    <!-- 技师卡列表 -->
    <view class="stack stack--pad-top">
      <TherapistCard
        v-for="item in list"
        :key="item.id"
        :item="item"
        @open="handleCard(item)"
        @book="handleBook(item)"
      />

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

    <FilterSheet
      :model-value="applied"
      :open="filterOpen"
      @close="closeFilter"
      @apply="applyFilter"
    />

    <!-- 轻提示 -->
    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-therapist-list.html <style> + app.css 共享层
 * 顶栏 / 排序条 / chip 条 / 技师卡 / 筛选面板已拆到 ./_components/，页面只留列表容器与空态文案。 */

.filter-hint {
  padding: var(--space-2xs) var(--page-gutter);
  color: var(--color-accent-deep);
  background: var(--color-accent-soft);
  font-size: var(--text-xs);
  line-height: var(--leading-snug);
}

/* ── 动效层 ──
 * 入场：列表加载即一次轻升（仅一次，复用全局 idx-rise）。 */
.stack--pad-top {
  animation: idx-rise var(--dur-long) var(--ease-out) both;
}

/* 空态文案（两行） */
.empty-state__text {
  font-size: var(--text-md);
  line-height: 1.5;
}

@media (prefers-reduced-motion: reduce) {
  .stack--pad-top {
    animation: none;
  }
}
</style>
