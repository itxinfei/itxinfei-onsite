/**
 * 排班日历的数据与动作层（38 §4 / 08 §3.6）。
 * 保存、切周、切换时段与清空共用 saving 锁；清空确认后到 reload 完成才解锁。
 */
import type { IScheduleDay, IScheduleSlot } from '@/api/therapist/types'
import { computed, ref } from 'vue'
import { onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { batchUpdateSchedule, getScheduleRange, setScheduleRest } from '@/api/therapist/schedule'
import { handleControlKeydown, handleControlKeyup } from '@/composables/use-control-keyboard'
import { formatYmd } from '@/utils'

/** 4 时段块（38 §4.1，顺序从深夜开始，与日历纵向一致） */
const BLOCKS = [
  { key: 'night', label: '深夜', start: '00:00', end: '06:00' },
  { key: 'morning', label: '上午', start: '06:00', end: '12:00' },
  { key: 'afternoon', label: '下午', start: '12:00', end: '18:00' },
  { key: 'evening', label: '晚间', start: '18:00', end: '23:59' },
] as const

const WEEK_LABELS = ['一', '二', '三', '四', '五', '六', '日']

export function useSchedule() {
  const weekOffset = ref(0)
  const dates = ref<string[]>([])
  const todayYmd = formatYmd(new Date())

  /** date -> 4 个布尔（true = 该时段可约） */
  const grid = ref<Record<string, boolean[]>>({})
  const dirty = ref<Set<string>>(new Set())
  const saving = ref(false)
  const loading = ref(false)
  const loadError = ref(false)
  let loadSequence = 0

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

  /** 保存/清空自己的 reload 也走这里，调用期间 saving 始终保持 true。 */
  async function reload() {
    const requestId = ++loadSequence
    const range = weekDates(weekOffset.value)
    dates.value = range
    loading.value = true
    loadError.value = false
    try {
      const days = await getScheduleRange(range[0], range[6])
      if (requestId !== loadSequence)
        return
      const next: Record<string, boolean[]> = {}
      range.forEach((d) => {
        next[d] = BLOCKS.map(() => false)
      })
      days.forEach((day) => {
        next[day.date] = toBlocks(day)
      })
      grid.value = next
      dirty.value = new Set()
    }
    catch {
      if (requestId !== loadSequence)
        return
      grid.value = {}
      dirty.value = new Set()
      loadError.value = true
    }
    finally {
      if (requestId === loadSequence)
        loading.value = false
    }
  }

  /** 页面刷新入口；写请求期间不允许另起 load 覆盖本次修改。 */
  function load() {
    if (!saving.value)
      return reload()
  }

  onShow(() => {
    load()
  })

  onPullDownRefresh(async () => {
    await load()
    uni.stopPullDownRefresh()
  })

  function switchWeek(offset: number) {
    if (saving.value || weekOffset.value === offset)
      return
    weekOffset.value = offset
    void load()
  }

  function isPast(date: string): boolean {
    return date < todayYmd
  }

  function dayNum(date: string): string {
    return date.slice(8, 10)
  }

  function scheduleCellLabel(date: string, blockLabel: string, blockIndex: number): string {
    let state = '休息'
    if (isPast(date))
      state = '历史日期，不可修改'
    else if (grid.value[date]?.[blockIndex])
      state = '已排班'
    return `${date} ${blockLabel}，${state}`
  }

  function toggle(date: string, blockIndex: number) {
    if (loadError.value || loading.value || saving.value)
      return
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
    if (saving.value)
      return
    if (loadError.value) {
      uni.showToast({ icon: 'none', title: '排班加载失败，请先重试' })
      return
    }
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
      await reload()
    }
    finally {
      saving.value = false
    }
  }

  function clearWeek() {
    if (saving.value)
      return
    if (loadError.value) {
      uni.showToast({ icon: 'none', title: '排班加载失败，请先重试' })
      return
    }
    const targets = dates.value.filter(d => !isPast(d))
    if (!targets.length) {
      uni.showToast({ icon: 'none', title: '本周无未来日期可清空' })
      return
    }
    uni.showModal({
      title: '清空排班',
      content: `将清空本周 ${targets.length} 天的排班，清空后该时段不可被派单。`,
      success: async (res) => {
        if (!res.confirm || saving.value)
          return
        saving.value = true
        try {
          await setScheduleRest(targets)
          uni.showToast({ icon: 'none', title: '已清空本周排班' })
          await reload()
        }
        catch {
          // 请求层已提示
        }
        finally {
          saving.value = false
        }
      },
    })
  }

  return {
    BLOCKS,
    WEEK_LABELS,
    todayYmd,
    weekOffset,
    dates,
    grid,
    saving,
    loading,
    loadError,
    totalHours,
    dirtyDates,
    load,
    switchWeek,
    isPast,
    dayNum,
    scheduleCellLabel,
    toggle,
    save,
    clearWeek,
    handleControlKeydown,
    handleControlKeyup,
  }
}
