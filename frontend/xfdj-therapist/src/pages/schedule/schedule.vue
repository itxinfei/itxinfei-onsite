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
import FgTabbar from '@/tabbar/index.vue'
import { useSchedule } from './_components/use-schedule'

defineOptions({ name: 'ScheduleCalendar' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '排班',
    enablePullDownRefresh: true,
  },
})

const { BLOCKS, WEEK_LABELS, todayYmd, weekOffset, dates, grid, saving, loading, loadError, totalHours, dirtyDates, load, switchWeek, isPast, dayNum, scheduleCellLabel, toggle, save, clearWeek, handleControlKeydown, handleControlKeyup } = useSchedule()
</script>

<template>
  <view class="page page--inset">
    <FgTabbar />
    <!-- ① 顶栏（共享组件 TechPageHead；口径 = 原型 t-schedule.html:180 .tt-header） -->
    <TechPageHead title="排班日历" bleed />

    <!-- 周切换 -->
    <view class="week-bar" role="group" aria-label="排班周期">
      <view
        class="week-tab"
        :class="{ 'week-tab--active': weekOffset === 0 }"
        role="button"
        tabindex="0"
        :aria-pressed="weekOffset === 0"
        :aria-disabled="saving"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="switchWeek(0)"
        @keydown="handleControlKeydown($event, () => switchWeek(0))"
        @keyup="handleControlKeyup($event, () => switchWeek(0))"
      >
        本周
      </view>
      <view
        class="week-tab"
        :class="{ 'week-tab--active': weekOffset === 1 }"
        role="button"
        tabindex="0"
        :aria-pressed="weekOffset === 1"
        :aria-disabled="saving"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="switchWeek(1)"
        @keydown="handleControlKeydown($event, () => switchWeek(1))"
        @keyup="handleControlKeyup($event, () => switchWeek(1))"
      >
        下周
      </view>
      <view class="week-range">
        {{ dates[0]?.slice(5) }} ~ {{ dates[6]?.slice(5) }}
      </view>
    </view>

    <!-- 日历网格 -->
    <view v-if="loading" class="card calendar-state" role="status">
      <text>排班加载中…</text>
    </view>
    <view v-else-if="loadError" class="card calendar-state" role="alert">
      <text>排班加载失败，请检查网络后重试</text>
      <view
        class="btn btn--primary btn--sm"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="load"
        @keydown="handleControlKeydown($event, load)"
        @keyup="handleControlKeyup($event, load)"
      >
        重新加载
      </view>
    </view>
    <view v-else class="card calendar">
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
          role="switch"
          tabindex="0"
          :aria-label="scheduleCellLabel(date, block.label, bi)"
          :aria-checked="Boolean(grid[date]?.[bi])"
          :aria-disabled="isPast(date) || saving"
          hover-class="press-hover"
          :hover-stay-time="80"
          @click="toggle(date, bi)"
          @keydown="handleControlKeydown($event, () => toggle(date, bi))"
          @keyup="handleControlKeyup($event, () => toggle(date, bi))"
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
    <view v-if="!loading && !loadError" class="card stat-card">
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
    <view v-if="!loading && !loadError" class="action-bar">
      <view
        class="btn btn--ghost btn--lg btn--auto"
        :class="{ 'btn--disabled': saving }"
        role="button"
        tabindex="0"
        :aria-disabled="saving"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="clearWeek"
        @keydown="handleControlKeydown($event, clearWeek)"
        @keyup="handleControlKeyup($event, clearWeek)"
      >
        清空本周
      </view>
      <view
        class="btn btn--primary btn--lg"
        :class="{ 'btn--disabled': saving }"
        role="button"
        tabindex="0"
        :aria-disabled="saving"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="save"
        @keydown="handleControlKeydown($event, save)"
        @keyup="handleControlKeyup($event, save)"
      >
        {{ saving ? '保存中…' : '保存排班' }}
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 页面骨架 .page--inset / 页头 .tt-header* / 卡片 .card / 按钮 .btn* 均由 style/app-shell.scss 提供（AGENTS §9.1） */

/* 周切换 */
.week-bar {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
}
.week-tab {
  min-height: var(--control-h-touch);
  display: flex;
  align-items: center;
  padding: var(--space-tight) var(--space-sm);
  border-radius: var(--radius-pill);
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--color-rule);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.week-tab:focus-visible {
  outline: 2px solid var(--color-focus);
  outline-offset: 2px;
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
/* .card 外观由 app-shell 提供 */

/* 日历 */
.calendar-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-2xl) var(--page-gutter);
  color: var(--color-muted);
  font-size: var(--text-sm);
  text-align: center;
}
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
  min-height: var(--control-h-touch);
  display: flex;
  align-items: center;
  justify-content: center;
}
.cal-cell:focus-visible {
  outline: 2px solid var(--color-focus);
  outline-offset: -2px;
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
  position: relative;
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
.cell-dot--on:not(.cell-dot--past)::after {
  content: '';
  position: absolute;
  left: 50%;
  top: 46%;
  width: var(--space-tight);
  height: var(--space-sm);
  border-left: 2px solid var(--color-on-accent);
  border-bottom: 2px solid var(--color-on-accent);
  transform: translate(-50%, -50%) rotate(-45deg);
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
/* .btn / .btn--ghost / .btn--primary / .btn--disabled 外观由 app-shell 提供；
   本页差异只用修饰类表达：底部操作栏用 btn--lg，次要按钮用 btn--auto（不争宽） */
</style>
