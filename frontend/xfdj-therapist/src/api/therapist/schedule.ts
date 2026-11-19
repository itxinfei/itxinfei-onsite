import type { IScheduleBatchUpdateReq, IScheduleDay, IScheduleSlot } from './types'
import { http } from '@/utils/request'

/** 单日排班（08 §3.6 GET /api/v1/therapist/schedule?date=） */
export function getSchedule(date: string) {
  return http.get<IScheduleDay[]>('/api/v1/therapist/schedule', { date })
}

/** 区间排班（08 §3.6 GET /api/v1/therapist/schedule?startDate=&endDate=，跨度 ≤31 天） */
export function getScheduleRange(startDate: string, endDate: string) {
  return http.get<IScheduleDay[]>('/api/v1/therapist/schedule', { startDate, endDate })
}

/** 批量设置排班（按日覆盖，08 §3.6 POST /api/v1/therapist/schedule/batch-update） */
export function batchUpdateSchedule(date: string, slots: IScheduleSlot[]) {
  const data: IScheduleBatchUpdateReq = { date, slots }
  return http.post<void>('/api/v1/therapist/schedule/batch-update', data)
}

/** 设置休息（批量清空指定日期排班，08 §3.6 POST /api/v1/therapist/schedule/rest） */
export function setScheduleRest(dates: string[]) {
  return http.post<void>('/api/v1/therapist/schedule/rest', { dates })
}
