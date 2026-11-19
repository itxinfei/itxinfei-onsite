import type { IWorkbench } from './types'
import { http } from '@/utils/request'

/** 工作台数据（08 §3.3 GET /api/v1/therapist/workbench） */
export function getWorkbench() {
  return http.get<IWorkbench>('/api/v1/therapist/workbench')
}

/** 上线接单（08 §3.3 POST /api/v1/therapist/online，online_status 0→1） */
export function goOnline() {
  return http.post<void>('/api/v1/therapist/online')
}

/** 下线停止接单（08 §3.3 POST /api/v1/therapist/offline，online_status →0） */
export function goOffline() {
  return http.post<void>('/api/v1/therapist/offline')
}
