import type { ILocationReportReq } from './types'
import { http } from '@/utils/request'

/** GPS 位置上报（08 §3.5 / §7.1 POST /api/v1/therapist/location/report，后台每 30s） */
export function reportLocation(data: ILocationReportReq) {
  return http.post<void>('/api/v1/therapist/location/report', data)
}
