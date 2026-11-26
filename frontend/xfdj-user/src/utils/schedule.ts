/**
 * 排班日期条工具 —— C 端「TA 的排班」与「确认订单-预约时间」共用。
 * 口径：08 §2.3 `GET /api/v1/user/therapist/{id}/schedule?date=yyyy-MM-dd`。
 */

/** 日期条选项（day=展示文案，date=yyyy-MM-dd） */
export interface ScheduleDayOption {
  day: string
  date: string
}

/** 近 7 天日期（本地生成，避免依赖服务器时间） */
export function buildScheduleDays(): ScheduleDayOption[] {
  const weekNames = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const today = new Date()
  return Array.from({ length: 7 }, (_, i) => {
    const d = new Date(today)
    d.setDate(today.getDate() + i)
    const day = i === 0 ? '今天' : i === 1 ? '明天' : weekNames[d.getDay()]
    const mm = String(d.getMonth() + 1).padStart(2, '0')
    const dd = String(d.getDate()).padStart(2, '0')
    return { day, date: `${d.getFullYear()}-${mm}-${dd}` }
  })
}
