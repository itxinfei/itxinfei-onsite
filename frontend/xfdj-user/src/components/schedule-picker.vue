<script lang="ts" setup>
/**
 * 技师排班选择器（日期条 + 可约时段 chips）—— 08 §2.3 GET /user/therapist/{id}/schedule。
 * 用途：C 端「TA 的排班」（pages/therapist/detail）与「确认订单-预约时间」（pages/order/create）共用，
 *       消除同构模板块重复（13 §19.1 复用红线、AGENTS §10）。
 * props：days 日期条选项；activeDate 当前日期（v-model）；slots 该日时段；loading 加载态；
 *       selectedStart 已选时段 start（高亮）；note 底部说明文案。
 * emits：update:activeDate（切换日期，父级重新拉取排班）；pick（{date, slot} 选中可约时段）。
 * 依赖令牌：全部走 tokens.css 变量，无硬编码尺寸。
 */
import type { IScheduleSlot } from '@/api/types/therapist'
import type { ScheduleDayOption } from '@/utils/schedule'

defineOptions({ name: 'SchedulePicker' })

const props = withDefaults(defineProps<{
  days: ScheduleDayOption[]
  activeDate: string
  slots: IScheduleSlot[]
  loading?: boolean
  selectedStart?: string
  note?: string
}>(), {
  loading: false,
  selectedStart: '',
  note: '',
})

const emit = defineEmits<{
  (e: 'update:activeDate', date: string): void
  (e: 'pick', payload: { date: string, slot: IScheduleSlot }): void
}>()

function handleDateTap(d: ScheduleDayOption) {
  if (props.activeDate === d.date)
    return
  emit('update:activeDate', d.date)
}

function handleSlotTap(slot: IScheduleSlot) {
  if (slot.available !== 1)
    return
  emit('pick', { date: props.activeDate, slot })
}
</script>

<template>
  <view class="schedule-card">
    <view class="schedule-dates">
      <view
        v-for="d in days"
        :key="d.date"
        class="date-chip"
        :class="{ 'is-on': activeDate === d.date }"
        @tap="handleDateTap(d)"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        <text class="date-chip__day">{{ d.day }}</text>
        <text class="date-chip__date">{{ d.date.slice(5) }}</text>
      </view>
    </view>
    <view v-if="slots.length" class="schedule-times">
      <view
        v-for="s in slots"
        :key="s.start"
        class="time-slot"
        :class="[s.available === 1 ? 'time-slot--normal' : 'time-slot--disabled', { 'is-on': selectedStart === s.start }]"
        @tap="handleSlotTap(s)"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        {{ s.start }}
      </view>
    </view>
    <text v-else-if="loading" class="load-more">排班加载中…</text>
    <text v-else class="load-more">当日暂无排班</text>
    <text v-if="note" class="schedule-note">{{ note }}</text>
  </view>
</template>

<style scoped lang="scss">
.schedule-card {
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.schedule-dates {
  display: flex;
  gap: var(--space-xs);
  padding-bottom: var(--space-sm);
  overflow-x: auto;
  scrollbar-width: none;
}

.date-chip {
  display: flex;
  flex: none;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  min-width: 52px;
  padding: var(--space-xs) 0;
  background: transparent;
  border: 1px solid transparent;
  border-radius: var(--radius-sm);
}

.date-chip.is-on {
  background: var(--color-accent-soft);
  border-color: var(--color-accent-deep);
}

.date-chip__day {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

.date-chip__date {
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink);
}

.date-chip.is-on .date-chip__day,
.date-chip.is-on .date-chip__date {
  color: var(--color-accent-ink);
}

.schedule-times {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-xs);
  margin-top: var(--space-xs);
}

.time-slot {
  display: grid;
  place-items: center;
  height: 44px;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-xs);
}

.time-slot.is-on {
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-color: var(--color-accent);
}

.time-slot--disabled {
  color: var(--color-muted);
  text-decoration: line-through;
  background: var(--color-paper-2);
}

.time-slot--few {
  color: var(--color-warn-text);
  border-color: var(--color-warn);
}

.schedule-note {
  display: block;
  margin-top: var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.load-more {
  display: block;
  padding: var(--space-sm) 0;
  font-size: var(--text-xs);
  color: var(--color-muted);
  text-align: center;
}
</style>
