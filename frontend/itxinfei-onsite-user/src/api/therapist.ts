import type { IPageResult } from './types/common'
import type { IScheduleDay, ITherapistDetail, ITherapistListItem, ITherapistListQuery, ITherapistService, IUserFavorite } from './types/therapist'
import type { CustomRequestOptions } from '@/utils/http/types'
import { http } from '@/utils/request'

// 类型再导出：页面从 api 层统一引入（13 §16.2 单一请求入口口径）
export type { IScheduleDay, IScheduleSlot, ITherapistDetail, ITherapistListItem, ITherapistListQuery, ITherapistService, IUserFavorite } from './types/therapist'

/** LBS 技师列表（08 §2.3 GET /api/v1/user/therapist/list） */
export function getTherapistList(query: ITherapistListQuery, options?: Partial<CustomRequestOptions>) {
  return http.get<IPageResult<ITherapistListItem>>('/api/v1/user/therapist/list', query, undefined, options)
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

/** 我的收藏技师列表（08 §2.9 GET /api/v1/user/favorite/list） */
export function getFavoriteList(options?: Partial<CustomRequestOptions>) {
  return http.get<IUserFavorite[]>('/api/v1/user/favorite/list', undefined, undefined, options)
}

/** 等级字典（08 §2.3：1 新人 / 2 资深 / 3 专家 / 4 金牌） */
const LEVEL_LABELS: Record<number, string> = { 1: '新人', 2: '资深', 3: '专家', 4: '金牌' }

/** 等级数字 → 文案；未知等级返回空串 */
export function levelLabel(level?: number | null): string {
  if (!level)
    return ''
  return LEVEL_LABELS[level] || ''
}

/** 运行态文案（08 §2.3：0 离线 / 1 空闲 / 2 服务中 / 3 忙碌） */
const ONLINE_LABELS: Record<number, string> = { 0: '离线', 1: '空闲', 2: '服务中', 3: '忙碌' }

/** 运行态数字 → 文案；未知状态返回空串 */
export function onlineStatusText(status?: number | null): string {
  if (status === null || status === undefined)
    return ''
  return ONLINE_LABELS[status] || ''
}

/** 距离（km）展示；无定位（null）时返回「距离未知」 */
export function formatDistance(km?: number | null): string {
  if (km === null || km === undefined || Number.isNaN(Number(km)))
    return '距离未知'
  return `${Number(km).toFixed(1)}km`
}
