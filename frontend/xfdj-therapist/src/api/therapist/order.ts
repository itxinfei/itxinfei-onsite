import type { IArriveReq, IDispatchOrder, IExtendReq, IExtendResp, IPageResult, IRejectReq } from './types'
import type { CustomRequestOptions } from '@/utils/http/types'
import { http } from '@/utils/request'

/** 指派给我的订单（status=2，08 §3.4 GET /api/v1/therapist/order/dispatch-list） */
export function getDispatchList(options?: Partial<CustomRequestOptions>) {
  return http.get<IDispatchOrder[]>('/api/v1/therapist/order/dispatch-list', undefined, undefined, options)
}

/** 抢单池（status=1，08 §3.4 GET /api/v1/therapist/order/new-pool） */
export function getNewPool(options?: Partial<CustomRequestOptions>) {
  return http.get<IDispatchOrder[]>('/api/v1/therapist/order/new-pool', undefined, undefined, options)
}

/** 我的订单列表（08 §3.4 GET /api/v1/therapist/order/list，status 可空=全部） */
export function getMyOrders(status?: number, page = 1, pageSize = 20, options?: Partial<CustomRequestOptions>) {
  return http.get<IPageResult<IDispatchOrder>>('/api/v1/therapist/order/list', { status, page, pageSize }, undefined, options)
}

/** 接单确认（2→2 自环，08 §3.4 POST /order/{orderNo}/accept） */
export function acceptOrder(orderNo: string) {
  return http.post<string>(`/api/v1/therapist/order/${orderNo}/accept`)
}

/** 抢单（1→2，08 §3.4 POST /order/{orderNo}/grab） */
export function grabOrder(orderNo: string) {
  return http.post<string>(`/api/v1/therapist/order/${orderNo}/grab`)
}

/** 拒单回池（2→1，08 §3.4 POST /order/{orderNo}/reject） */
export function rejectOrder(orderNo: string, reason: string) {
  const data: IRejectReq = { reason }
  return http.post<string>(`/api/v1/therapist/order/${orderNo}/reject`, data)
}

/** 出发（2→3，08 §3.4 POST /order/{orderNo}/depart） */
export function departOrder(orderNo: string) {
  return http.post<string>(`/api/v1/therapist/order/${orderNo}/depart`)
}

/** 到达打卡（3→4，08 §3.5 POST /order/{orderNo}/arrive） */
export function arriveOrder(orderNo: string, data: IArriveReq) {
  return http.post<string>(`/api/v1/therapist/order/${orderNo}/arrive`, data)
}

/** 开始服务（4→5，08 §3.4 POST /order/{orderNo}/start，image 走 query） */
export function startOrder(orderNo: string, image?: string) {
  return http.post<string>(`/api/v1/therapist/order/${orderNo}/start`, undefined, { image })
}

/** 完成服务（5→6，08 §3.4 POST /order/{orderNo}/complete） */
export function completeOrder(orderNo: string) {
  return http.post<string>(`/api/v1/therapist/order/${orderNo}/complete`)
}

/** 代用户完成验收确认（G9 透传，08 §3.5 POST /order/{orderNo}/user-confirm-end） */
export function userConfirmEnd(orderNo: string) {
  return http.post<string>(`/api/v1/therapist/order/${orderNo}/user-confirm-end`)
}

/** 发起加钟（生成补差价单，08 §3.5 POST /order/{orderNo}/extend） */
export function extendOrder(orderNo: string, data: IExtendReq) {
  return http.post<IExtendResp>(`/api/v1/therapist/order/${orderNo}/extend`, data)
}
