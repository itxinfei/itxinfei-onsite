<script lang="ts" setup>
/**
 * 下单页「预约时间」卡：日期/时段摘要 + schedule-picker 日期条与时段矩阵。
 * props：date 摘要日期（yyyy-MM-dd）；time 摘要「周几 HH:mm」；days 近 7 天日期条；
 *        slots 当日时段；loading 排班加载态；activeDate 当前选中日期；selectedStart 当前选中时段起点。
 * emits：update:activeDate(date) 切日期；pick({date, slot}) 选中时段。
 * 依赖令牌：schedule-picker 内部自带样式，本卡只负责摘要行与容器。
 */
import type { IScheduleSlot } from '@/api/types/therapist'
import type { ScheduleDayOption } from '@/utils/schedule'
import SchedulePicker from '@/components/schedule-picker.vue'
import { computed } from 'vue'

defineOptions({ name: 'AppointCard' })

const props = defineProps<{
  date: string
  time: string
  days: ScheduleDayOption[]
  slots: IScheduleSlot[]
  loading: boolean
  activeDate: string
  selectedStart: string
}>()

const emit = defineEmits<{
  (e: 'update:activeDate', date: string): void
  (e: 'pick', payload: { date: string, slot: IScheduleSlot }): void
}>()

const activeDateProxy = computed({
  get: () => props.activeDate,
  set: v => emit('update:activeDate', v),
})

/** 「修改」= 把下方日期条与时段矩阵滚回视口（原型此处 data-tip「点击重新选择预约时间」） */
function scrollToPicker() {
  uni.pageScrollTo({ selector: '.schedule-card', duration: 200 })
}
</script>

<template>
  <section class="section section--panel">
    <text class="section__title">预约时间</text>
    <view class="time-display">
      <text class="time-display__date">{{ date }}</text>
      <text class="time-display__time">{{ time }}</text>
      <text
        class="time-display__change"
        @tap="scrollToPicker"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        修改<image class="icon" src="/static/proto/icons/i-chevron-right-accent.svg" mode="aspectFit" />
      </text>
    </view>
    <schedule-picker
      v-model:active-date="activeDateProxy"
      :days="days"
      :slots="slots"
      :loading="loading"
      :selected-start="selectedStart"
      note="亮色为可约时段，灰色为已占用 · 点击选择预约时间"
      @pick="payload => emit('pick', payload)"
    />
  </section>
</template>

<style lang="scss" scoped>
.time-display {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.time-display__date {
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}

.time-display__time {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-accent-deep);
}

.time-display__change {
  display: inline-flex;
  flex: none;
  align-items: center;
  gap: var(--space-3xs);
  min-height: var(--control-h);
  margin-left: auto;
  font-size: var(--text-xs);
  color: var(--color-accent-deep);
  transition:
    transform var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.97);
  }
}

.time-display__change .icon {
  width: 14px;
  height: 14px;
}
</style>
