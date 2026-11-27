import type { IMockPayResp, IOrderCalcReq, IOrderCalcResp, IOrderCreateReq, IOrderCreateResp, IOrderDetail, IOrderListItem, IOrderTrack, IPayCallbackMockReq, IPayStatusResp, IPrivacyCallResp, IRefundApplyReq, IRefundApplyResp, IUrgeResp } from './types/order'
import type { CustomRequestOptions } from '@/utils/http/types'
import { http } from '@/utils/request'

/** 费用试算（08 §2.5 POST /api/v1/user/order/calc） */
export function calcOrder(data: IOrderCalcReq) {
  return http.post<IOrderCalcResp>('/api/v1/user/order/calc', data)
}

/** 创建订单（08 §2.5 POST /api/v1/user/order/create） */
export function createOrder(data: IOrderCreateReq) {
  return http.post<IOrderCreateResp>('/api/v1/user/order/create', data)
}

/** 订单详情（08 §2.5 GET /api/v1/user/order/{orderNo}） */
export function getOrderDetail(orderNo: string) {
  return http.get<IOrderDetail>(`/api/v1/user/order/${orderNo}`)
}

/** 我的订单列表（08 §2.5 GET /api/v1/user/order/list） */
export function getOrderList(status?: number, options?: Partial<CustomRequestOptions>) {
  return http.get<IOrderListItem[]>('/api/v1/user/order/list', { status }, undefined, options)
}

/** 取消订单（08 §2.5 POST /api/v1/user/order/{orderNo}/cancel） */
export function cancelOrder(orderNo: string, reason: string) {
  return http.post<string>(`/api/v1/user/order/${orderNo}/cancel`, { reason })
}

/** 发起支付（08 §2.5 POST /api/v1/user/order/{orderNo}/pay，M1 Mock 通道） */
export function payOrder(orderNo: string) {
  return http.post<IMockPayResp>(`/api/v1/user/order/${orderNo}/pay`)
}

/** 查询支付状态（08 §2.6 GET /api/v1/user/pay/status?orderNo=） */
export function getPayStatus(orderNo: string) {
  return http.get<IPayStatusResp>(`/api/v1/user/pay/status`, { orderNo })
}

/** Mock 支付回调（08 §6.1 POST /api/v1/common/callback/wechat-pay，M1 Mock 通道，无需登录态） */
export function mockPayCallback(data: IPayCallbackMockReq) {
  return http.post<void>('/api/v1/common/callback/wechat-pay', data)
}

/** 发起验收确认（08 §2.5 POST /api/v1/user/order/{orderNo}/confirm-start） */
export function confirmStart(orderNo: string) {
  return http.post<string>(`/api/v1/user/order/${orderNo}/confirm-start`)
}

/** 完成验收确认（08 §2.5 POST /api/v1/user/order/{orderNo}/confirm-end） */
export function confirmEnd(orderNo: string) {
  return http.post<string>(`/api/v1/user/order/${orderNo}/confirm-end`)
}

/** 催单（08 §2.7 POST /api/v1/user/order/{orderNo}/urge） */
export function urgeOrder(orderNo: string) {
  return http.post<IUrgeResp>(`/api/v1/user/order/${orderNo}/urge`)
}

/** 履约轨迹（08 §2.7 GET /api/v1/user/order/{orderNo}/track） */
export function getOrderTrack(orderNo: string) {
  return http.get<IOrderTrack>(`/api/v1/user/order/${orderNo}/track`)
}

/** 退款申请（08 §2.5 POST /api/v1/user/order/{orderNo}/refund-apply） */
export function refundApply(orderNo: string, data: IRefundApplyReq) {
  return http.post<IRefundApplyResp>(`/api/v1/user/order/${orderNo}/refund-apply`, data)
}

/** 虚拟号拨打（08 §2.5 POST /api/v1/user/order/{orderNo}/privacy-call，隐私号 AXB · M1 Mock） */
export function privacyCall(orderNo: string) {
  return http.post<IPrivacyCallResp>(`/api/v1/user/order/${orderNo}/privacy-call`)
}
