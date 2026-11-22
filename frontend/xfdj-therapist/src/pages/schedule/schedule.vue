<script lang="ts" setup>
/**
 * 排班日历 —— 38 §4（周日历网格 + 4 时段块 + 底统计）
 * 数据：08 §3.6 GET /schedule（区间 ≤31 天）+ POST /schedule/batch-update + POST /schedule/rest
 *
 * 时段块口径（38 §4.1）：深夜 00-06 / 上午 06-12 / 下午 12-18 / 晚间 18-24。
 * 后端时段为任意 HH:mm 区间，前端按「是否与该块重叠且可约」折算成 4 格开关；
 * 保存时把开启的块还原为区间（晚间收尾用 23:59，后端 LocalTime 不接受 24:00）。
 * 后端拒绝过去日期（SCHEDULE_DATE_EXPIRED），故历史日只读。
 */
import type { IScheduleDay, IScheduleSlot } from '@/api/therapist/types'
import { computed, ref } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { batchUpdateSchedule, getScheduleRange, setScheduleRest } from '@/api/therapist/schedule'
import { formatYmd } from '@/utils'

defineOptions({ name: 'ScheduleCalendar' })

definePage({
  style: {
    navigationBarTitleText: '排班',
    enablePullDownRefresh: true,
  },
})

/** 4 时段块（38 §4.1，顺序从深夜开始，与日历纵向一致） */
const BLOCKS = [
  { key: 'night', label: '深夜', start: '00:00', end: '06:00' },
  { key: 'morning', label: '上午', start: '06:00', end: '12:00' },
  { key: 'afternoon', label: '下午', start: '12:00', end: '18:00' },
  { key: 'evening', label: '晚间', start: '18:00', end: '23:59' },
] as const

const WEEK_LABELS = ['一', '二', '三', '四', '五', '六', '日']

const weekOffset = ref(0)
const dates = ref<string[]>([])
const todayYmd = formatYmd(new Date())

/** date -> 4 个布尔（true = 该时段可约） */
const grid = ref<Record<string, boolean[]>>({})
const dirty = ref<Set<string>>(new Set())
const saving = ref(false)

function toMinutes(hhmm: string): number {
  const [h, m] = hhmm.split(':').map(Number)
  return h * 60 + m
}

/** 取 offset 周（周一为起点）的 7 个日期 */
function weekDates(offset: number): string[] {
  const now = new Date()
  const weekday = now.getDay() === 0 ? 7 : now.getDay()
  const monday = new Date(now.getFullYear(), now.getMonth(), now.getDate() - (weekday - 1) + offset * 7)
  return Array.from({ length: 7 }, (_, i) =>
    formatYmd(new Date(monday.getFullYear(), monday.getMonth(), monday.getDate() + i)))
}

/** 后端时段 → 4 格开关（块内有任意可约时段即视为开启） */
function toBlocks(day: IScheduleDay | undefined): boolean[] {
  const result = BLOCKS.map(() => false)
  if (!day)
    return result
  for (const slot of day.slots) {
    if (slot.available !== 1)
      continue
    const s = toMinutes(slot.start)
    const e = toMinutes(slot.end)
    BLOCKS.forEach((block, i) => {
      const bs = toMinutes(block.start)
      const be = toMinutes(block.end)
      if (s < be && e > bs)
        result[i] = true
    })
  }
  return result
}

/** 4 格开关 → 后端时段列表（只提交开启的块） */
function toSlots(states: boolean[]): IScheduleSlot[] {
  return BLOCKS
    .filter((_, i) => states[i])
    .map(block => ({ start: block.start, end: block.end, available: 1 }))
}

async function load() {
  const range = weekDates(weekOffset.value)
  dates.value = range
  const next: Record<string, boolean[]> = {}
  range.forEach((d) => {
    next[d] = BLOCKS.map(() => false)
  })
  try {
    const days = await getScheduleRange(range[0], range[6])
    days.forEach((day) => {
      next[day.date] = toBlocks(day)
    })
  }
  catch {
    // 请求层已提示，保留空网格
  }
  grid.value = next
  dirty.value = new Set()
}

onShow(() => {
  load()
})

onPullDownRefresh(async () => {
  await load()
  uni.stopPullDownRefresh()
})

function switchWeek(offset: number) {
  if (weekOffset.value === offset)
    return
  weekOffset.value = offset
  load()
}

function isPast(date: string): boolean {
  return date < todayYmd
}

function dayNum(date: string): string {
  return date.slice(8, 10)
}

function toggle(date: string, blockIndex: number) {
  if (isPast(date)) {
    uni.showToast({ icon: 'none', title: '历史日期不可修改' })
    return
  }
  const states = grid.value[date]
  if (!states)
    return
  states[blockIndex] = !states[blockIndex]
  dirty.value = new Set(dirty.value).add(date)
}

/** 本周/下周已排时长（小时） */
const totalHours = computed(() => {
  let hours = 0
  dates.value.forEach((date) => {
    const states = grid.value[date] || []
    states.forEach((on, i) => {
      if (on)
        hours += (toMinutes(BLOCKS[i].end) - toMinutes(BLOCKS[i].start)) / 60
    })
  })
  return Math.round(hours)
})

const dirtyDates = computed(() => dates.value.filter(d => dirty.value.has(d)))

async function save() {
  const targets = dirtyDates.value.filter(d => !isPast(d))
  if (!targets.length) {
    uni.showToast({ icon: 'none', title: '没有需要保存的修改' })
    return
  }
  saving.value = true
  try {
    const results = await Promise.allSettled(
      targets.map(date => batchUpdateSchedule(date, toSlots(grid.value[date] || []))),
    )
    const failed = results.filter(r => r.status === 'rejected').length
    if (failed) {
      uni.showToast({ icon: 'none', title: `${targets.length - failed} 天保存成功，${failed} 天失败` })
    }
    else {
      uni.showToast({ icon: 'none', title: '排班已保存' })
    }
    await load()
  }
  finally {
    saving.value = false
  }
}

function clearWeek() {
  const targets = dates.value.filter(d => !isPast(d))
  if (!targets.length) {
    uni.showToast({ icon: 'none', title: '本周无未来日期可清空' })
    return
  }
  uni.showModal({
    title: '清空排班',
    content: `将清空本周 ${targets.length} 天的排班，清空后该时段不可被派单。`,
    success: async (res) => {
      if (!res.confirm)
        return
      try {
        await setScheduleRest(targets)
        uni.showToast({ icon: 'none', title: '已清空本周排班' })
        await load()
      }
      catch {
        // 请求层已提示
      }
    },
  })
}
</script>

<template>
  <view class="page">
    <!-- ① 顶栏（口径 = 原型 t-schedule.html:180 .tt-header：标题） -->
    <view class="tt-header">
      <text class="tt-header__title">排班日历</text>
    </view>

    <!-- 周切换 -->
    <view class="week-bar">
      <view class="week-tab" :class="{ 'week-tab--active': weekOffset === 0 }" @click="switchWeek(0)">
        本周
      </view>
      <view class="week-tab" :class="{ 'week-tab--active': weekOffset === 1 }" @click="switchWeek(1)">
        下周
      </view>
      <view class="week-range">
        {{ dates[0]?.slice(5) }} ~ {{ dates[6]?.slice(5) }}
      </view>
    </view>

    <!-- 日历网格 -->
    <view class="card calendar">
      <!-- 日期行 -->
      <view class="cal-row cal-row--head">
        <view class="cal-label" />
        <view v-for="(date, i) in dates" :key="date" class="cal-cell cal-cell--head">
          <text class="cal-day" :class="{ 'cal-day--today': date === todayYmd }">{{ dayNum(date) }}</text>
          <text class="cal-week">{{ WEEK_LABELS[i] }}</text>
        </view>
      </view>

      <!-- 4 时段行 -->
      <view v-for="(block, bi) in BLOCKS" :key="block.key" class="cal-row">
        <view class="cal-label">
          <text class="cal-label-name">{{ block.label }}</text>
          <text class="cal-label-time">{{ block.start }}-{{ block.end }}</text>
        </view>
        <view
          v-for="date in dates"
          :key="`${date}-${block.key}`"
          class="cal-cell"
          @click="toggle(date, bi)"
        >
          <view
            class="cell-dot"
            :class="{
              'cell-dot--on': grid[date]?.[bi],
              'cell-dot--past': isPast(date),
            }"
          />
        </view>
      </view>

      <view class="legend">
        <view class="legend-item">
          <view class="cell-dot cell-dot--on legend-dot" />
          <text>已排班</text>
        </view>
        <view class="legend-item">
          <view class="cell-dot legend-dot" />
          <text>休息</text>
        </view>
        <view class="legend-item">
          <view class="cell-dot cell-dot--past legend-dot" />
          <text>历史日</text>
        </view>
      </view>
    </view>

    <!-- 统计 -->
    <view class="card stat-card">
      <view class="stat-row">
        <text class="stat-label">{{ weekOffset === 0 ? '本周' : '下周' }}排班总时长</text>
        <text class="stat-value">{{ totalHours }} h</text>
      </view>
      <view class="stat-row">
        <text class="stat-label">待保存改动</text>
        <text class="stat-value">{{ dirtyDates.length }} 天</text>
      </view>
      <view class="stat-tip">
        单次最长连续 16h；当天排班需在 02:00 前修改，之后锁定（38 §4.5）。
      </view>
    </view>

    <!-- 操作栏 -->
    <view class="action-bar">
      <view class="btn btn--ghost" @click="clearWeek">
        清空本周
      </view>
      <view class="btn btn--primary" :class="{ 'btn--disabled': saving }" @click="save">
        {{ saving ? '保存中…' : '保存排班' }}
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

/* ① 顶栏（口径 = app.css .tt-header：accent 渐变 + 反白；原型 t-schedule.html:180） */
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

/* 周切换 */
.week-bar {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
}
.week-tab {
  padding: var(--space-tight) var(--space-sm);
  border-radius: var(--radius-pill);
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--color-rule);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.week-tab--active {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: var(--color-on-accent);
  font-weight: 600;
}
.week-range {
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

/* 通用卡 */
.card {
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  padding: var(--space-sm);
}

/* 日历 */
.cal-row {
  display: flex;
  align-items: center;
  padding: var(--space-tight) 0;
}
.cal-row--head {
  padding-bottom: var(--space-xs);
  border-bottom: var(--rule-hair) solid var(--color-rule);
  margin-bottom: var(--space-2xs);
}
.cal-label {
  width: 68px;
  flex: none;
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
}
.cal-label-name {
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-ink);
}
.cal-label-time {
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.cal-cell {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}
.cal-cell--head {
  flex-direction: column;
  gap: var(--space-3xs);
}
.cal-day {
  font-family: var(--font-num);
  font-size: var(--text-xs);
  color: var(--color-ink-2);
}
.cal-day--today {
  color: var(--color-accent-ink);
  font-weight: 700;
}
.cal-week {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

/* 时段开关 */
.cell-dot {
  width: var(--icon-lg);
  height: var(--icon-lg);
  border-radius: var(--radius-xs);
  background: var(--color-paper-3);
  border: var(--rule-hair) solid var(--color-rule-strong);
}
.cell-dot--on {
  background: var(--color-accent);
  border-color: var(--color-accent);
}
.cell-dot--past {
  background: var(--color-paper-2);
  border-style: dashed;
}

/* 图例 */
.legend {
  display: flex;
  gap: var(--space-md);
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: var(--rule-hair) solid var(--color-rule);
}
.legend-item {
  display: flex;
  align-items: center;
  gap: var(--space-tight);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.legend-dot {
  width: var(--icon-sm);
  height: var(--icon-sm);
}

/* 统计 */
.stat-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-tight);
}
.stat-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}
.stat-label {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.stat-value {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 600;
  color: var(--color-accent-ink);
}
.stat-tip {
  margin-top: var(--space-2xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
  line-height: var(--leading-snug);
}

/* 操作栏 */
.action-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: var(--tabbar-h);
  display: flex;
  gap: var(--space-snug);
  padding: var(--space-sm) var(--page-gutter);
  background: var(--glass-bg-strong);
  border-top: var(--rule-hair) solid var(--color-rule);
  z-index: var(--z-sticky);
}
.btn {
  flex: 1;
  height: var(--control-h-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-pill);
  font-size: var(--text-control);
  font-weight: 600;
}
.btn--ghost {
  flex: none;
  padding: 0 var(--space-lg);
  border: var(--rule-hair) solid var(--color-rule-strong);
  color: var(--color-ink-2);
}
.btn--primary {
  background: var(--color-accent);
  color: var(--color-on-accent);
}
.btn--disabled {
  opacity: 0.6;
}
</style>
