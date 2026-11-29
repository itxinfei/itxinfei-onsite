<script lang="ts" setup>
/**
 * 收入明细 —— 38 §5（概览卡 + 结算说明 + 流水瀑布 + 抽佣说明）
 * 数据：08 §3.7 GET /income/summary + GET /income/entries（分页）
 *
 * 口径说明（M1）：后端收入 = 已完成订单（7/8/13）实付金额合计，未扣平台抽佣；
 * 分账实体 split_record 属 M2，故「阶梯抽佣」区 M1 只做说明卡、不展示虚构数字。
 * 08 契约只提供 本月/累计/待结算 三项，38 §5.2 的「今日/本周」无契约支撑，故不展示。
 *
 * 组件：概览卡 / 结算说明 / 按日流水卡 / 筛选面板各自独立成 SFC（13 §19.2 单页 ≤400 行）；
 * 本页只保留取数分页、本地筛选口径与页面级说明块。
 */
import FgTabbar from '@/tabbar/index.vue'
import type { IIncomeEntry, IIncomeSummary } from '@/api/therapist/types'
import { computed, onBeforeUnmount, ref } from 'vue'
import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { getIncomeEntries, getIncomeSummary } from '@/api/therapist/income'
import TechEmpty from '@/components/tech-empty.vue'
import TechSectionState from '@/components/tech-section-state.vue'
import { asArray } from '@/utils'
import TechPageHead from '@/components/tech-page-head.vue'
import EntryDayGroup from './_components/entry-day-group.vue'
import FilterSheet from './_components/filter-sheet.vue'
import IncomeSummary from './_components/income-summary.vue'
import SettleCard from './_components/settle-card.vue'

defineOptions({ name: 'IncomeDetail' })

definePage({
  style: {
    // 自绘顶栏（原型 t-earnings.html:180 tt-header，含「筛选」入口）
    navigationStyle: 'custom',
    navigationBarTitleText: '收入',
    enablePullDownRefresh: true,
  },
})

const PAGE_SIZE = 20

const summary = ref<IIncomeSummary | null>(null)
const entries = ref<IIncomeEntry[]>([])
const page = ref(1)
const finished = ref(false)
const loading = ref(false)
const summaryLoading = ref(false)
const summaryError = ref(false)
const entriesError = ref(false)
let summarySequence = 0
let entriesSequence = 0

function handleKeydown(event: KeyboardEvent, action: () => void) {
  if (event.key === 'Enter' && !event.repeat) {
    event.preventDefault()
    action()
  }
  else if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
  }
}

function handleKeyup(event: KeyboardEvent, action: () => void) {
  if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
    if (!event.repeat)
      action()
  }
}

/* ============ 筛选（原型 t-earnings.html:186「筛选收入流水（按时间/类型）」） ============ */
const filterOpen = ref(false)
const appliedRange = ref('全部')

function applyFilter(range: string) {
  appliedRange.value = range
}

function inRange(time: string, range: string) {
  if (range === '全部' || !time)
    return true
  const d = new Date(time.replace(/-/g, '/'))
  const now = new Date()
  if (Number.isNaN(d.getTime()))
    return true
  if (range === '本月')
    return d.getFullYear() === now.getFullYear() && d.getMonth() === now.getMonth()
  const days = range === '近 7 天' ? 6 : 29
  const start = new Date(now)
  start.setDate(start.getDate() - days)
  start.setHours(0, 0, 0, 0)
  return d >= start
}

/** 筛选后的流水（M1 无筛选契约，仅本地过滤已加载数据） */
const filtered = computed(() => entries.value.filter(e => inRange(e.time, appliedRange.value)))

/** 按日期分组，渲染瀑布流（38 §5.2 ③） */
const grouped = computed(() => {
  const map = new Map<string, IIncomeEntry[]>()
  filtered.value.forEach((entry) => {
    const date = entry.time ? entry.time.slice(0, 10) : '未知日期'
    const list = map.get(date) || []
    list.push(entry)
    map.set(date, list)
  })
  return Array.from(map.entries()).map(([date, list]) => ({ date, list }))
})

async function loadSummary() {
  const requestId = ++summarySequence
  summaryLoading.value = true
  summaryError.value = false
  try {
    const next = await getIncomeSummary({ hideErrorToast: true })
    if (requestId !== summarySequence)
      return
    summary.value = next
  }
  catch {
    if (requestId === summarySequence)
      summaryError.value = true
  }
  finally {
    if (requestId === summarySequence)
      summaryLoading.value = false
  }
}

async function loadEntries(reset = false) {
  if (!reset && (loading.value || finished.value))
    return
  const requestId = ++entriesSequence
  if (reset) {
    page.value = 1
    finished.value = false
  }
  loading.value = true
  entriesError.value = false
  try {
    const res = await getIncomeEntries(page.value, PAGE_SIZE, { hideErrorToast: true })
    if (requestId !== entriesSequence)
      return
    const rows = asArray<IIncomeEntry>(res?.list)
    entries.value = reset ? rows : [...entries.value, ...rows]
    if (entries.value.length >= (res?.total ?? 0) || rows.length < PAGE_SIZE)
      finished.value = true
    else
      page.value += 1
  }
  catch {
    if (requestId === entriesSequence)
      entriesError.value = true
  }
  finally {
    if (requestId === entriesSequence)
      loading.value = false
  }
}

async function reload() {
  await Promise.all([loadSummary(), loadEntries(true)])
}

onShow(() => {
  void reload()
})

onBeforeUnmount(() => {
  summarySequence++
  entriesSequence++
})

onPullDownRefresh(async () => {
  await reload()
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  loadEntries()
})
</script>

<template>
  <view class="page page--inset">
    <FgTabbar />
    <!-- ① 顶栏（共享组件 TechPageHead；口径 = 原型 t-earnings.html:180 .tt-header：标题 + 筛选） -->
    <TechPageHead title="收入明细" bleed>
      <view
        class="tt-header__filter"
        :class="{ 'is-on': appliedRange !== '全部' }"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="filterOpen = true"
        @keydown="handleKeydown($event, () => filterOpen = true)"
        @keyup="handleKeyup($event, () => filterOpen = true)"
      >
        <text>筛选</text>
      </view>
    </TechPageHead>

    <!-- ② 收入概览卡 -->
    <IncomeSummary :summary="summary" />

    <!-- ② 结算说明 -->
    <SettleCard :summary="summary" :error="summaryError" />

    <!-- ③ 流水瀑布 -->
    <view class="section-title">
      收支明细
    </view>

    <EntryDayGroup v-for="group in grouped" :key="group.date" :group="group" />

    <!-- 已应用筛选时展示当前条件（点击「筛选」可修改） -->
    <view v-if="appliedRange !== '全部'" class="filter-applied">
      <text class="filter-applied__text">筛选：{{ appliedRange }}</text>
      <text
        class="filter-applied__clear"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="appliedRange = '全部'"
        @keydown="handleKeydown($event, () => appliedRange = '全部')"
        @keyup="handleKeyup($event, () => appliedRange = '全部')"
      >
        清除
      </text>
    </view>

    <TechSectionState
      v-if="summaryError"
      status="error"
      error-title="收入汇总加载失败"
      retry-label="重试加载收入汇总"
      @retry="loadSummary"
    />
    <TechSectionState
      v-if="summaryLoading && !summary"
      status="loading"
      loading-text="收入汇总加载中…"
    />

    <TechSectionState
      v-if="entriesError"
      status="error"
      error-title="收入流水加载失败"
      retry-label="重试加载收入流水"
      @retry="loadEntries(true)"
    />
    <TechSectionState
      v-else-if="loading && !grouped.length"
      status="loading"
      loading-text="收入流水加载中…"
    />
    <TechEmpty
      v-else-if="!grouped.length"
      icon="i-carbon-wallet"
      text="暂无收入流水"
      sub="完成订单后自动入账"
      tight
    />

    <view v-if="loading && grouped.length" class="load-tip" role="status">
      加载中…
    </view>
    <view v-else-if="finished && grouped.length" class="load-tip">
      没有更多了
    </view>

    <!-- ④ 抽佣说明（M1 无分账实体，仅说明） -->
    <view class="card commission-card">
      <view class="commission-title">
        平台抽佣说明
      </view>
      <view class="commission-tip">
        收入展示为订单实付金额合计，未扣平台抽佣；阶梯抽佣与分账明细将在结算功能上线后开放。
      </view>
    </view>

    <!-- 筛选面板（点击顶栏「筛选」后显示；M1 本地过滤，无筛选契约） -->
    <FilterSheet v-model:visible="filterOpen" :applied-range="appliedRange" @apply="applyFilter" />
  </view>
</template>

<style lang="scss" scoped>
/* 页面骨架 .page--inset 由 app-shell 提供；页头 .tt-header* / 卡片 .card / 空态 .empty* 亦由 app-shell 提供 */

/* 原型 button.tt-header__filter.tt-action：反白 15% 半透明底（同 .tt-back 口径） */
.tt-header__filter {
  display: inline-flex;
  align-items: center;
  height: var(--control-h-sm);
  padding: 0 var(--space-sm);
  border-radius: var(--radius-pill);
  background: color-mix(in oklab, var(--color-ink-inverse) 15%, transparent);
  font-size: var(--text-sm);
  color: inherit;
}
.tt-header__filter:focus-visible,
.filter-applied__clear:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}
.tt-header__filter.is-on {
  background: color-mix(in oklab, var(--color-ink-inverse) 28%, transparent);
  font-weight: 600;
}

/* 已应用筛选条件 */
.filter-applied {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-2xs) var(--space-sm);
  border-radius: var(--radius-sm);
  background: var(--color-accent-soft);
}
.filter-applied__text {
  font-size: var(--text-xs);
  color: var(--color-accent-ink);
}
.filter-applied__clear {
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-accent-deep);
}

/* ③ 流水 */
.section-title {
  margin-top: var(--space-2xs);
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}

/* 空态 / 加载 */
/* .empty / .empty-icon / .empty-text / .empty-sub 由 app-shell 提供 */
.load-tip {
  padding: var(--space-sm) 0;
  text-align: center;
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

/* ④ 抽佣说明 */
.commission-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
}
.commission-title {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}
.commission-tip {
  font-size: var(--text-2xs);
  color: var(--color-muted);
  line-height: var(--leading-snug);
}
</style>
