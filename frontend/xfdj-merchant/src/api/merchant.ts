// 商户端 API 层（13 §16.2）：只放端点函数 + 类型，一律 import request from '@/utils/request'
// 金额分制 BIGINT / 雪花 ID Long 出参一律 String（10 §1）；请求体金额为 number（分，安全整数范围内）
// 路径严格对齐 08 §4（v1.25），禁止发明路径
import request from '@/utils/request'

// ======================== Auth（08 §4.1） ========================

export interface IMerchantLoginReq {
  mobile: string
  password: string
}

export interface IMerchantLoginResp {
  token: string
  tokenTimeout: number
  staffId: string
  merchantId: string
  name: string
  role: number
}

export interface IMerchantRegisterReq {
  merchantType: number
  name: string
  contactPhone: string
  idCard: string
  businessLicense?: string
  cityId: number
  address: string
  longitude: number
  latitude: number
  intro?: string
}

export interface IMerchantRegisterResp {
  merchantId: string
  status: number
}

export function merchantLogin(data: IMerchantLoginReq) {
  return request.post<IMerchantLoginResp>('/api/v1/merchant/auth/login', data)
}

export function merchantRegister(data: IMerchantRegisterReq) {
  return request.post<IMerchantRegisterResp>('/api/v1/merchant/auth/register', data)
}

// ======================== 技师管理（08 §4.2） ========================

export interface IMerchantTherapistResp {
  id: string
  name: string
  mobile: string
  /** 入驻状态：0 待审核 / 1 上岗 / 2 休息 / 3 下线 / 4 冻结 */
  status: number
  /** 在线状态：0 离线 / 1 空闲 / 2 服务中 / 3 忙碌 */
  onlineStatus: number
  /** 技师等级：1 初级 / 2 中级 / 3 高级 / 4 专家 */
  level: number
  totalOrders: number
  rating: string
  createdAt: string
}

/** 招募/绑定技师请求（08 §4.2；后端待实现，字段按业务最小集） */
export interface ITherapistHireReq {
  mobile: string
  name: string
}

export interface ITherapistAuditReq {
  approved: boolean
  auditRemark?: string
}

export function getMerchantTherapistList() {
  return request.get<IMerchantTherapistResp[]>('/api/v1/merchant/therapist/list')
}

export function hireTherapist(data: ITherapistHireReq) {
  return request.post<void>('/api/v1/merchant/therapist/hire', data)
}

export function fireTherapist(id: string) {
  return request.post<void>(`/api/v1/merchant/therapist/${id}/fire`)
}

export function getMerchantTherapistDetail(id: string) {
  return request.get<IMerchantTherapistResp>(`/api/v1/merchant/therapist/${id}/detail`)
}

export function auditTherapist(id: string, data: ITherapistAuditReq) {
  return request.post<void>(`/api/v1/merchant/therapist/${id}/audit`, data)
}

// ======================== 服务管理（08 §4.3） ========================

export interface IMerchantServiceResp {
  id: string
  categoryId: number
  cityId: number
  name: string
  description: string
  coverImage: string
  images: string[]
  durationMin: number
  /** 价格（分，String 出参） */
  price: string
  /** 原价（分，String 出参） */
  originalPrice: string
  /** 出行费类型：0 免 / 1 按距离 / 2 固定 */
  travelFeeType: number
  travelFeeRule: string
  tags: string[]
  /** 1 上架 / 2 下架 / 0 已删除 */
  status: number
  createdAt: string
  updatedAt: string
}

export interface IMerchantServiceCreateReq {
  categoryId: number
  cityId?: number
  name: string
  description?: string
  coverImage?: string
  images?: string[]
  durationMin: number
  /** 价格（分） */
  price: number
  /** 原价（分） */
  originalPrice?: number
  travelFeeType?: number
  travelFeeRule?: string
  tags?: string[]
}

export interface IMerchantServiceUpdateReq {
  categoryId?: number
  cityId?: number
  name?: string
  description?: string
  coverImage?: string
  images?: string[]
  durationMin?: number
  price?: number
  originalPrice?: number
  travelFeeType?: number
  travelFeeRule?: string
  tags?: string[]
  /** 1 上架 / 2 下架 */
  status?: number
}

export function getMerchantServiceList() {
  return request.get<IMerchantServiceResp[]>('/api/v1/merchant/service/list')
}

export function createMerchantService(data: IMerchantServiceCreateReq) {
  return request.post<void>('/api/v1/merchant/service/create', data)
}

export function updateMerchantService(id: string, data: IMerchantServiceUpdateReq) {
  return request.put<void>(`/api/v1/merchant/service/${id}`, data)
}

export function deleteMerchantService(id: string) {
  return request.delete<void>(`/api/v1/merchant/service/${id}`)
}

// ======================== 接单派单（08 §4.4） ========================

export interface IDispatchOrderResp {
  orderNo: string
  status: number
  statusLabel: string
  serviceName: string
  address: string
  appointTime: string
  /** 实付金额（分，String 出参） */
  payAmount: string
  therapistId: string
  createdAt: string
}

export interface IAssignReq {
  therapistId: string
  remark?: string
}

export interface IRejectReq {
  reason?: string
}

export interface INearbyTherapistResp {
  therapistId: string
  name: string
  /** 距离 km */
  distance: number
  /** 0 离线 / 1 空闲 / 2 服务中 / 3 忙碌 */
  onlineStatus: number
  /** 1 新人 / 2 资深 / 3 专家 / 4 金牌 */
  level: number
}

export interface IUrgeResp {
  urgeCount: number
  nextUrgeAfterSec: number
}

/** 待接单池（08 §4.4；后端待实现） */
export function getPendingOrders() {
  return request.get<IDispatchOrderResp[]>('/api/v1/merchant/order/pending')
}

export function assignOrder(orderNo: string, data: IAssignReq) {
  return request.post<string>(`/api/v1/merchant/order/${orderNo}/assign`, data)
}

export function reassignOrder(orderNo: string, data: IAssignReq) {
  return request.post<string>(`/api/v1/merchant/order/${orderNo}/reassign`, data)
}

export function rejectOrder(orderNo: string, data: IRejectReq) {
  return request.post<string>(`/api/v1/merchant/order/${orderNo}/reject`, data)
}

export function urgeOrder(orderNo: string) {
  return request.post<IUrgeResp>(`/api/v1/merchant/order/${orderNo}/urge`)
}

export function getNearbyTherapists(longitude: number, latitude: number, radiusKm?: number) {
  return request.get<INearbyTherapistResp[]>('/api/v1/merchant/order/nearby-therapists', {
    longitude,
    latitude,
    radiusKm: radiusKm ?? 5,
  })
}

// ======================== 订单管理（08 §4.5） ========================

export interface IOrderDetailResp {
  orderId: string
  orderNo: string
  status: number
  statusLabel: string
  serviceId: string
  serviceName: string
  duration: number
  /** 金额（分，String 出参） */
  amount: string
  travelFee: string
  discountAmount: string
  payAmount: string
  appointTime: string
  therapistId: string
  merchantId: string
  /** 下单时冻结的地址 JSON 原文 */
  addressSnapshot: string
  userRemark: string
  cancelReason: string
  payTime: string
  createdAt: string
}

export interface ITrackPointResp {
  /** 0 已接单 / 1 出发 / 2 到达 / 3 开始 / 4 结束 / 5 异常 / 9 报警 */
  eventType: number
  eventTypeLabel: string
  longitude: number
  latitude: number
  snapshotImage: string
  createdAt: string
}

export function getMerchantOrderList(status?: number) {
  return request.get<IDispatchOrderResp[]>('/api/v1/merchant/order/list', { status })
}

export function getMerchantOrderDetail(orderNo: string) {
  return request.get<IOrderDetailResp>(`/api/v1/merchant/order/${orderNo}/detail`)
}

export function getMerchantOrderTrack(orderNo: string) {
  return request.get<ITrackPointResp[]>(`/api/v1/merchant/order/${orderNo}/track`)
}

// ======================== 财务对账（08 §4.6；后端待实现） ========================

/** 经营总览（39 §2.2 KPI 卡数据源） */
export interface IMerchantFinanceSummaryResp {
  /** 今日收入（分，String） */
  todayIncome: string
  /** 本月收入（分，String） */
  monthIncome: string
  /** 累计收入（分，String） */
  totalIncome: string
  todayOrders: number
  monthOrders: number
  /** 待结算金额（分，String） */
  pendingSettle: string
  /** 已结算金额（分，String） */
  settledAmount: string
}

/** 结算单列表项 */
export interface IMerchantSettlementResp {
  settlementId: string
  orderNo: string
  serviceName: string
  /** 实付金额（分，String） */
  payAmount: string
  /** 平台抽佣（分，String） */
  commission: string
  /** 商户应得（分，String） */
  merchantIncome: string
  /** 0 待结算 / 1 已结算 */
  settleStatus: number
  settledAt: string
}

/** 收支流水明细项 */
export interface IMerchantFinanceEntryResp {
  id: string
  /** 流水类型：1 订单收入 / 2 抽佣 / 3 退款 / 4 调整 */
  type: number
  typeLabel: string
  /** 金额（分，String；正=收入 负=支出） */
  amount: string
  orderNo: string
  remark: string
  createdAt: string
}

/** 收入趋势点（39 §2.2 折线图数据源） */
export interface IMerchantIncomeTrendResp {
  date: string
  /** 当日收入（分，String） */
  income: string
  orders: number
}

export function getMerchantFinanceSummary() {
  return request.get<IMerchantFinanceSummaryResp>('/api/v1/merchant/finance/summary')
}

export function getMerchantSettlements() {
  return request.get<IMerchantSettlementResp[]>('/api/v1/merchant/finance/settlements')
}

export function getMerchantFinanceEntries() {
  return request.get<IMerchantFinanceEntryResp[]>('/api/v1/merchant/finance/entries')
}

export function getMerchantIncomeTrend(days?: number) {
  return request.get<IMerchantIncomeTrendResp[]>('/api/v1/merchant/finance/income-trend', { days })
}

// ======================== 子账号管理（08 §4.7） ========================

export interface IStaffResp {
  id: string
  name: string
  /** 脱敏手机号 */
  mobile: string
  /** 角色：1 店长 / 2 前台 / 3 财务 */
  role: number
  /** 0 禁用 / 1 正常 */
  status: number
  lastLoginAt: string
}

export interface IStaffSaveReq {
  name: string
  mobile: string
  role: number
  /** 新增必填；编辑 null=不改密码 */
  password?: string
  status?: number
}

export function getStaffList() {
  return request.get<IStaffResp[]>('/api/v1/merchant/staff/list')
}

export function createStaff(data: IStaffSaveReq) {
  return request.post<void>('/api/v1/merchant/staff/create', data)
}

export function updateStaff(id: string, data: IStaffSaveReq) {
  return request.put<void>(`/api/v1/merchant/staff/${id}`, data)
}

export function deleteStaff(id: string) {
  return request.delete<void>(`/api/v1/merchant/staff/${id}`)
}

// ======================== 商户信息（08 §4.7） ========================

export interface IMerchantInfoResp {
  id: string
  merchantName: string
  /** 1 个体 / 2 企业 */
  merchantType: number
  logo: string
  mobile: string
  contactName: string
  province: string
  cityId: number
  cityName: string
  district: string
  address: string
  longitude: number
  latitude: number
  intro: string
  businessHours: string
  avgRating: number
  /** 0 待审核 / 1 正常 / 2 冻结 */
  status: number
  auditRemark: string
  joinedAt: string
}

export interface IMerchantInfoUpdateReq {
  merchantName?: string
  logo?: string
  mobile?: string
  contactName?: string
  province?: string
  cityName?: string
  district?: string
  address?: string
  longitude?: number
  latitude?: number
  intro?: string
  businessHours?: string
}

export function getMerchantInfo() {
  return request.get<IMerchantInfoResp>('/api/v1/merchant/info')
}

export function updateMerchantInfo(data: IMerchantInfoUpdateReq) {
  return request.put<void>('/api/v1/merchant/info', data)
}