<script lang="ts" setup>
/**
 * 收入明细 —— 38 §5（概览卡 + 结算说明 + 流水瀑布 + 抽佣说明）
 * 数据：08 §3.7 GET /income/summary + GET /income/entries（分页）
 *
 * 口径说明（M1）：后端收入 = 已完成订单（7/8/13）实付金额合计，未扣平台抽佣；
 * 分账实体 split_record 属 M2，故「阶梯抽佣」区 M1 只做说明卡、不展示虚构数字。
 * 08 契约只提供 本月/累计/待结算 三项，38 §5.2 的「今日/本周」无契约支撑，故不展示。
 */
import type { IIncomeEntry, IIncomeSummary } from '@/api/therapist/types'
import { computed, ref } from 'vue'
import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { getIncomeEntries, getIncomeSummary } from '@/api/therapist/income'
import { formatPrice } from '@/utils'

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

/* ============ 筛选（原型 t-earnings.html:186「筛选收入流水（按时间/类型）」） ============ */
const filterOpen = ref(false)
const RANGES = ['全部', '近 7 天', '近 30 天', '本月']
const draftRange = ref('全部')
const appliedRange = ref('全部')

function openFilter() {
  draftRange.value = appliedRange.value
  filterOpen.value = true
}

function closeFilter() {
  filterOpen.value = false
}

function resetFilter() {
  draftRange.value = '全部'
}

function applyFilter() {
  appliedRange.value = draftRange.value
  filterOpen.value = false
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

function typeLabel(type: string) {
  switch (type) {
    case 'ORDER_INCOME': return '服务报酬'
    default: return '收入'
  }
}

const timeHm = (time: string) => (time ? time.slice(11, 16) : '')

function weekdayOf(date: string): string {
  const d = new Date(`${date}T00:00:00`)
  if (Number.isNaN(d.getTime()))
    return ''
  return ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][d.getDay()]
}

async function loadSummary() {
  try {
    summary.value = await getIncomeSummary()
  }
  catch {
    // 请求层已提示
  }
}

async function loadEntries(reset = false) {
  if (loading.value)
    return
  if (reset) {
    page.value = 1
    finished.value = false
    entries.value = []
  }
  if (finished.value)
    return
  loading.value = true
  try {
    const res = await getIncomeEntries(page.value, PAGE_SIZE)
    entries.value = reset ? res.list : [...entries.value, ...res.list]
    if (entries.value.length >= res.total || res.list.length < PAGE_SIZE)
      finished.value = true
    else
      page.value += 1
  }
  catch {
    finished.value = true
  }
  finally {
    loading.value = false
  }
}

async function reload() {
  await Promise.all([loadSummary(), loadEntries(true)])
}

onShow(() => {
  reload()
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
  <view class="page">
    <!-- ① 顶栏（自绘：标题 + 筛选入口；口径 = 原型 t-earnings.html:180 .tt-header） -->
    <view class="tt-header">
      <text class="tt-header__title">收入明细</text>
      <view class="spacer" />
      <view class="tt-header__filter" :class="{ 'is-on': appliedRange !== '全部' }" @click="openFilter">
        <text>筛选</text>
      </view>
    </view>

    <!-- ② 收入概览卡 -->
    <view class="card summary-card">
      <view class="summary-item">
        <text class="summary-num">{{ formatPrice(summary?.monthIncome, true) }}</text>
        <text class="summary-label">本月收入</text>
      </view>
      <view class="summary-divider" />
      <view class="summary-item">
        <text class="summary-num">{{ formatPrice(summary?.totalIncome, true) }}</text>
        <text class="summary-label">累计收入</text>
      </view>
      <view class="summary-divider" />
      <view class="summary-item">
        <text class="summary-num summary-num--pending">{{ formatPrice(summary?.pendingSettle, true) }}</text>
        <text class="summary-label">待结算</text>
      </view>
    </view>

    <!-- ② 结算说明 -->
    <view class="card settle-card">
      <view class="settle-head">
        <text class="settle-title">T+1 自动结算</text>
        <text class="settle-tag">模拟结算</text>
      </view>
      <view class="settle-line">
        可结算余额：<text class="settle-amount">{{ formatPrice(summary?.pendingSettle, true) }}</text>
      </view>
      <view class="settle-tip">
        实际到账以运营结算单为准，结算周期以平台规则为准。
      </view>
    </view>

    <!-- ③ 流水瀑布 -->
    <view class="section-title">
      收支明细
    </view>

    <view v-for="group in grouped" :key="group.date" class="day-group">
      <view class="day-head">
        <text class="day-date">{{ group.date }}</text>
        <text class="day-week">{{ weekdayOf(group.date) }}</text>
      </view>
      <view class="card entry-card">
        <view v-for="(entry, idx) in group.list" :key="entry.orderNo + idx" class="entry">
          <view class="entry-left">
            <text class="entry-title">{{ typeLabel(entry.type) }}</text>
            <text class="entry-no">订单 {{ entry.orderNo }}</text>
          </view>
          <view class="entry-right">
            <text class="entry-amount">+{{ formatPrice(entry.amount, true) }}</text>
            <text class="entry-time">{{ timeHm(entry.time) }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 已应用筛选时展示当前条件（点击「筛选」可修改） -->
    <view v-if="appliedRange !== '全部'" class="filter-applied">
      <text class="filter-applied__text">筛选：{{ appliedRange }}</text>
      <text class="filter-applied__clear" @click="appliedRange = '全部'">清除</text>
    </view>

    <view v-if="!grouped.length && !loading" class="empty">
      <view class="empty-icon i-carbon-wallet" />
      <text class="empty-text">暂无收入流水</text>
      <text class="empty-sub">完成订单后自动入账</text>
    </view>

    <view v-if="loading" class="load-tip">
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
    <view v-if="filterOpen" class="sheet-scrim" @click="closeFilter" />
    <view v-if="filterOpen" class="sheet" role="dialog" aria-label="筛选收入流水">
      <view class="sheet__grab" />
      <view class="sheet__head">
        <text class="sheet__title">筛选</text>
        <view class="sheet__close" @click="closeFilter">
          <wd-icon name="close" class="sheet__close-x" size="16" />
        </view>
      </view>
      <view class="sheet__body">
        <view class="sheet__field">
          <text class="sheet__label">时间范围</text>
          <view class="sheet__opts">
            <view
              v-for="r in RANGES"
              :key="r"
              class="sheet__opt"
              :class="{ 'is-on': draftRange === r }"
              @click="draftRange = r"
            >
              <text>{{ r }}</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <text class="sheet__label">类型</text>
          <view class="sheet__opts">
            <view class="sheet__opt is-on">
              <text>服务报酬</text>
            </view>
          </view>
          <text class="sheet__hint">当前收入类型仅「服务报酬」，其余类型将在结算功能上线后开放</text>
        </view>
      </view>
      <view class="sheet__foot">
        <view class="sheet__btn sheet__btn--ghost" @click="resetFilter">
          <text>重置</text>
        </view>
        <view class="sheet__btn sheet__btn--primary" @click="applyFilter">
          <text>确定</text>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: var(--color-page-bg);
  /* 自绘顶栏：留出状态栏高度 */
  padding: calc(var(--status-bar-height, 0px) + var(--space-sm)) var(--page-gutter)
    calc(var(--tabbar-h) + var(--space-3xl));
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

/* ① 顶栏（口径 = app.css .tt-header：accent 渐变 + 反白；原型 t-earnings.html:180） */
.tt-header {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  /* 通栏：抵消 .page 的顶部（状态栏高度 + sm）与左右 gutter，渐变背景铺到屏幕边缘 */
  margin: calc(-1 * (var(--status-bar-height, 0px) + var(--space-sm))) calc(-1 * var(--page-gutter)) 0;
  padding: calc(var(--status-bar-height, 0px) + var(--space-md)) var(--page-gutter) var(--space-md);
  background: var(--color-accent-gradient);
  color: var(--color-ink-inverse);
}
.tt-header__title {
  font-size: var(--text-lg);
  font-weight: 700;
  letter-spacing: -0.01em;
  color: inherit;
}
.spacer {
  flex: 1;
  min-width: 0;
}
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

/* 筛选面板（点击触发） */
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
}
.sheet__close-x {
  display: grid;
  place-items: center;
  color: var(--color-ink-2);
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
.sheet__hint {
  display: block;
  margin-top: var(--space-xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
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

.card {
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  padding: var(--space-sm);
}

/* ① 概览 */
.summary-card {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  background: var(--color-accent-ink);
  border-color: var(--color-accent-ink);
}
.summary-item {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
}
.summary-num {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--color-ink-inverse);
}
.summary-num--pending {
  color: var(--color-accent-mid);
}
.summary-label {
  font-size: var(--text-2xs);
  color: var(--color-accent-mid);
}
.summary-divider {
  width: var(--rule-hair);
  height: var(--space-xl);
  background: oklch(100% 0 0 / 0.18);
}

/* ② 结算说明 */
.settle-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.settle-title {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}
.settle-tag {
  padding: var(--space-3xs) var(--space-xs);
  border-radius: var(--radius-xs);
  background: var(--color-accent-mid);
  color: var(--color-accent-ink);
  font-size: var(--text-2xs);
  font-weight: 600;
}
.settle-line {
  margin-top: var(--space-tight);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.settle-amount {
  font-family: var(--font-num);
  font-weight: 600;
  color: var(--color-alert-strong);
}
.settle-tip {
  margin-top: var(--space-2xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
  line-height: var(--leading-snug);
}

/* ③ 流水 */
.section-title {
  margin-top: var(--space-2xs);
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}
.day-group {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
}
.day-head {
  display: flex;
  align-items: baseline;
  gap: var(--space-xs);
  padding-left: var(--space-2xs);
}
.day-date {
  font-family: var(--font-num);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-ink-2);
}
.day-week {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.entry-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}
.entry {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-xs);
}
.entry-left {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
}
.entry-title {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}
.entry-no {
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.entry-right {
  flex: none;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: var(--space-3xs);
}
.entry-amount {
  font-family: var(--font-num);
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-accent-ink);
}
.entry-time {
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

/* 空态 / 加载 */
.empty {
  padding: var(--space-2xl) 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-xs);
}
.empty-icon {
  font-size: 40px;
  color: var(--color-rule-strong);
}
.empty-text {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.empty-sub {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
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
