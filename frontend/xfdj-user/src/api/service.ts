import { http } from '@/utils/request'

/**
 * 服务项目列表项（UserServiceItemResp，08 §2.2）
 * 金额单位：分，String 出参（10 §1）
 */
export interface IUserServiceItem {
  id: string
  name: string
  coverImage: string | null
  durationMin: number
  price: string
  originalPrice: string | null
  tags: string[]
}

/**
 * 服务项目详情（UserServiceDetailResp，08 §2.2）
 */
export interface IUserServiceDetail extends IUserServiceItem {
  description: string | null
  travelFeeType: number
  travelFeeRule: string | null
  images: string[]
  therapistCount: number
  reviewRating: number
  skuList: Array<Record<string, unknown>>
}

/** 类目下的服务项目列表（08 §2.2 GET /api/v1/user/service/list） */
export function getServiceList(query?: { categoryId?: number, merchantId?: string, cityId?: number }) {
  return http.get<IUserServiceItem[]>('/api/v1/user/service/list', query)
}

/** 服务项目详情（08 §2.2 GET /api/v1/user/service/{id}） */
export function getServiceDetail(id: string) {
  return http.get<IUserServiceDetail>(`/api/v1/user/service/${id}`)
}

/** 分 → 元展示（10 §1：金额出参为分，前端展示换算） */
export function fenToYuan(fen?: string | null) {
  if (!fen)
    return ''
  const n = Number(fen)
  if (Number.isNaN(n))
    return ''
  return (n / 100).toFixed(n % 100 === 0 ? 0 : 2)
}
