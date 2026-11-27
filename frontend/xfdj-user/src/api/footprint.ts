import type { IPageQuery, IPageResult } from './types/common'
import type { CustomRequestOptions } from '@/utils/http/types'
import { http } from '@/utils/request'

/** 足迹对象类型（08 §2.9：1=项目 / 2=技师） */
export type FootprintTargetType = 1 | 2

/** 足迹来源（08 §2.9：1=搜索 / 2=运营位 / 3=分享 / 4=复购） */
export type FootprintSource = 1 | 2 | 3 | 4

/** 足迹列表项（FootprintResp，08 §2.9 GET /api/v1/user/footprint/list） */
export interface IFootprint {
  id: string
  type: FootprintTargetType
  targetId: string
  viewDuration: number
  source: FootprintSource
  viewedAt: string
}

/** 足迹上报参数（FootprintReportReq，08 §2.9 POST /api/v1/user/footprint） */
export interface IFootprintReport {
  type: FootprintTargetType
  targetId: string
  viewDuration: number
  source: FootprintSource
}

/** 足迹列表（08 §2.9 · 分页 · 近 30 天 · 可按类型过滤） */
export function getFootprintList(query: IPageQuery & { type?: FootprintTargetType }, options?: Partial<CustomRequestOptions>) {
  return http.get<IPageResult<IFootprint>>('/api/v1/user/footprint/list', query, undefined, options)
}

/** 足迹上报（幂等键 userId+type+targetId+date，同日重复上报只更新时长） */
export function reportFootprint(body: IFootprintReport) {
  return http.post<void>('/api/v1/user/footprint', body)
}

/** 删除单条足迹（仅本人 id） */
export function deleteFootprint(id: string) {
  return http.delete<void>(`/api/v1/user/footprint/${id}`)
}
