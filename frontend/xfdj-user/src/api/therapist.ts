import type { IPageResult } from './types/common'
import type { IScheduleDay, ITherapistDetail, ITherapistListItem, ITherapistListQuery, ITherapistService } from './types/therapist'
import { http } from '@/utils/request'

/** LBS 技师列表（08 §2.3 GET /api/v1/user/therapist/list） */
export function getTherapistList(query: ITherapistListQuery) {
  return http.get<IPageResult<ITherapistListItem>>('/api/v1/user/therapist/list', query)
}

/** 技师详情（08 §2.3 GET /api/v1/user/therapist/{id}） */
export function getTherapistDetail(id: string) {
  return http.get<ITherapistDetail>(`/api/v1/user/therapist/${id}`)
}

/** 技师服务项目（08 §2.3 GET /api/v1/user/therapist/{id}/services） */
export function getTherapistServices(id: string) {
  return http.get<ITherapistService[]>(`/api/v1/user/therapist/${id}/services`)
}

/** 技师排班可约时间（08 §2.3 GET /api/v1/user/therapist/{id}/schedule?date=） */
export function getTherapistSchedule(id: string, date: string) {
  return http.get<IScheduleDay>(`/api/v1/user/therapist/${id}/schedule`, { date })
}

/** 技师搜索（08 §2.3 GET /api/v1/user/therapist/search?keyword=） */
export function searchTherapists(keyword: string, cityId?: number, pageNum = 1, pageSize = 20) {
  return http.get<IPageResult<ITherapistListItem>>('/api/v1/user/therapist/search', { keyword, cityId, pageNum, pageSize })
}

/** 收藏/取消收藏技师（08 §2.9 POST /api/v1/user/favorite/toggle） */
export function toggleFavorite(therapistId: string) {
  return http.post<{ therapistId: string, favorited: boolean }>('/api/v1/user/favorite/toggle', { therapistId })
}