// 运营后台 API 层（13 §16.2）：只放端点函数 + 类型，一律 import request from '@/utils/request'
// 金额分制 BIGINT / 雪花 ID Long 出参一律 String（10 §1）；请求体金额为 number（分，安全整数范围内）
import request from '@/utils/request'
import type { AdminRequestConfig } from '@/utils/request'
import type { PageResult } from './types'

// ======================== Auth（08 §5.1） ========================

export interface IAdminLoginReq {
  username: string
  password: string
}

export interface IAdminLoginResp {
  token: string
  expiresIn: number
  userId: string
  username: string
  realName: string
  roles: string[]
}

export interface IAdminProfileResp {
  userId: string
  username: string
  realName: string
  mobile: string
  email: string
  status: number
  roles: string[]
  lastLoginAt: string
}

export interface IAdminPermissionResp {
  id: string
  parentId: string
  permCode: string
  permName: string
  path: string
  method: string
  type: number
  sortOrder: number
  children: IAdminPermissionResp[]
}

export function adminLogin(data: IAdminLoginReq) {
  return request.post<IAdminLoginResp>('/api/v1/admin/auth/login', data)
}

export function getAdminProfile() {
  return request.get<IAdminProfileResp>('/api/v1/admin/auth/profile')
}

export function getAdminPermissions() {
  return request.get<IAdminPermissionResp[]>('/api/v1/admin/auth/permissions')
}

// ======================== Sys（08 §5.11） ========================

export interface ISysUserListResp {
  id: string
  username: string
  realName: string
  mobile: string
  email: string
  status: number
  roles: string[]
  lastLoginAt: string
  createdAt: string
}

export interface ISysUserCreateReq {
  username: string
  password: string
  realName: string
  mobile: string
  email: string
  roleIds: string[]
  status: number
}

export interface ISysRoleListResp {
  id: string
  roleCode: string
  roleName: string
  isSystem: number
  permissionIds: string[]
  createdAt: string
}

export interface ISysDictResp {
  id: string
  dictCode: string
  dictValue: string
  sortOrder: number
  isActive: number
}

export interface IDictItemReq {
  dictCode: string
  dictValue: string
  sortOrder?: number
  isActive?: number
}

export interface IAuditLogResp {
  id: string
  operatorType: number
  operatorId: string
  action: string
  targetType: string
  targetId: string
  ip: string
  createdAt: string
}

export interface ISysUserQuery {
  keyword?: string
  status?: number
  page?: number
  pageSize?: number
}

export function getSysUserList(params: ISysUserQuery) {
  return request.get<PageResult<ISysUserListResp>>('/api/v1/admin/sys/user/list', params)
}

export function createSysUser(data: ISysUserCreateReq) {
  return request.post<string>('/api/v1/admin/sys/user/create', data)
}

export function getSysRoleList() {
  return request.get<ISysRoleListResp[]>('/api/v1/admin/sys/role/list')
}

export function assignRolePermissions(roleId: string, permissionIds: string[]) {
  return request.put<void>(`/api/v1/admin/sys/role/${roleId}/permissions`, { permissionIds })
}

export function getSysDictList(type: string, config?: AdminRequestConfig) {
  return request.get<ISysDictResp[]>(`/api/v1/admin/sys/dict/${type}`, undefined, config)
}

export function batchUpdateSysDict(type: string, items: IDictItemReq[]) {
  return request.put<void>(`/api/v1/admin/sys/dict/${type}/batch`, { items })
}

export interface IAuditLogQuery {
  operatorType?: number
  operatorId?: string
  action?: string
  targetType?: string
  targetId?: string
  ip?: string
  startTime?: string
  endTime?: string
  page?: number
  pageSize?: number
}

export function getAuditLogList(params: IAuditLogQuery) {
  return request.get<PageResult<IAuditLogResp>>('/api/v1/admin/sys/log/audit', params)
}

// ======================== 订单监控（08 §5.6） ========================

export interface IAdminOrderListResp {
  orderNo: string
  userId: string
  therapistId: string
  merchantId: string
  status: number
  statusLabel: string
  payAmount: string
  appointTime: string
  createdAt: string
}

export interface IOrderDetailResp {
  orderNo: string
  status: number
  statusLabel: string
  serviceId: string
  serviceName: string
  duration: number
  amount: string
  travelFee: string
  discountAmount: string
  payAmount: string
  appointTime: string
  therapistId: string
  merchantId: string
  addressSnapshot: string
  userRemark: string
  cancelReason: string
  payTime: string
  createdAt: string
}

export interface ITrackPointResp {
  eventType: number
  eventTypeLabel: string
  longitude: number
  latitude: number
  snapshotImage: string
  createdAt: string
}

export interface IStatusLogItem {
  fromStatus: number | null
  toStatus: number
  event: string
  operatorType: number
  operatorId: string
  reason: string
  createdAt: string
}

export interface IAdminFullTrackResp {
  orderNo: string
  status: number
  tracks: ITrackPointResp[]
  statusLogs: IStatusLogItem[]
}

export interface IAdminRefundResp {
  id: string
  orderNo: string
  refundNo: string
  refundAmount: string
  reason: string
  refundType: number
  status: number
  auditUser: string
  createdAt: string
}

export interface IRefundAuditReq {
  approved: boolean
  remark: string
}

export interface IAssignReq {
  therapistId: string
  remark: string
}

export interface IAdminOrderQuery {
  status?: number
  keyword?: string
  page?: number
  pageSize?: number
}

export function getAdminOrderList(params: IAdminOrderQuery, config?: AdminRequestConfig) {
  return request.get<PageResult<IAdminOrderListResp>>('/api/v1/admin/order/list', params, config)
}

export function getAdminOrderDetail(orderNo: string) {
  return request.get<IOrderDetailResp>(`/api/v1/admin/order/${orderNo}/detail`)
}

export function getAdminOrderFullTrack(orderNo: string) {
  return request.get<IAdminFullTrackResp>(`/api/v1/admin/order/${orderNo}/full-track`)
}

export function getAdminRefundList(params: { status?: number; page?: number; pageSize?: number }) {
  return request.get<PageResult<IAdminRefundResp>>('/api/v1/admin/refund/list', params)
}

export function auditRefund(id: string, data: IRefundAuditReq) {
  return request.post<void>(`/api/v1/admin/refund/${id}/audit`, data)
}

export function forceAssign(orderNo: string, data: IAssignReq) {
  return request.post<string>(`/api/v1/admin/order/${orderNo}/force-assign`, data)
}

// ======================== 财务（08 §5.7） ========================

export interface IAdminFinanceDashboardResp {
  gmv: string
  orderCount: number
  pendingRefundCount: number
  platformIncome: string
}

export interface IAdminPaymentResp {
  id: string
  payNo: string
  orderNo: string
  payAmount: string
  payType: number
  payStatus: number
  thirdPayNo: string
  paidAt: string
  createdAt: string
}

export interface IAdminSplitResp {
  id: string
  orderNo: string
  paidAmount: string
  serviceAmount: string
  platformAmount: string
  platformRate: string
  merchantAmount: string
  therapistAmount: string
  travelFeeShare: string
  channelCode: string
  isSplitDone: number
  settleTime: string
  createdAt: string
}

export interface IAdminPlatformIncomeResp {
  statDate: string
  platformAmount: string
  merchantAmount: string
  therapistAmount: string
  orderCount: number
}

export function getFinanceDashboard() {
  return request.get<IAdminFinanceDashboardResp>('/api/v1/admin/finance/dashboard')
}

export function getFinancePayments(params: { payStatus?: number; page?: number; pageSize?: number }) {
  return request.get<PageResult<IAdminPaymentResp>>('/api/v1/admin/finance/payments', params)
}

export function getFinanceSplits(params: { isSplitDone?: number; page?: number; pageSize?: number }) {
  return request.get<PageResult<IAdminSplitResp>>('/api/v1/admin/finance/splits', params)
}

export function getFinanceSettlements(params: { page?: number; pageSize?: number }) {
  return request.get<PageResult<IAdminSplitResp>>('/api/v1/admin/finance/settlements', params)
}

export function getFinancePlatformIncome() {
  return request.get<IAdminPlatformIncomeResp[]>('/api/v1/admin/finance/platform-income')
}

// ======================== 营销（08 §5.8） ========================

export interface ICouponTemplateReq {
  name: string
  type: number
  value: number
  minAmount: number
  scopeType: number
  scopeId?: string
  totalCount: number
  perUserLimit: number
  validDays: number
  validFrom?: string
  validUntil?: string
  sponsorType: number
  status: number
}

export interface ICouponTemplateResp {
  id: string
  name: string
  type: number
  value: string
  minAmount: string
  scopeType: number
  scopeId?: string
  totalCount: number
  perUserLimit: number
  validDays: number
  validFrom?: string
  validUntil?: string
  sponsorType: number
  status: number
  claimedCount: number
  createdAt: string
}

export interface IActivityReq {
  name: string
  type: number
  banner?: string
  ruleJson?: string
  startTime: string
  endTime: string
  status: number
}

export interface IActivityResp {
  id: string
  name: string
  type: number
  banner?: string
  ruleJson?: string
  startTime: string
  endTime: string
  status: number
  createdAt: string
}

export function createCouponTemplate(data: ICouponTemplateReq) {
  return request.post<string>('/api/v1/admin/coupon/template/create', data)
}

export function updateCouponTemplate(id: string, data: ICouponTemplateReq) {
  return request.put<void>(`/api/v1/admin/coupon/template/${id}`, data)
}

export function getCouponTemplates(params: { status?: number; page?: number; pageSize?: number }) {
  return request.get<PageResult<ICouponTemplateResp>>('/api/v1/admin/coupon/templates', params)
}

export function createActivity(data: IActivityReq) {
  return request.post<string>('/api/v1/admin/activity/create', data)
}

export function updateActivity(id: string, data: IActivityReq) {
  return request.put<void>(`/api/v1/admin/activity/${id}`, data)
}

export function getActivityList(params: { status?: number; page?: number; pageSize?: number }) {
  return request.get<PageResult<IActivityResp>>('/api/v1/admin/activity/list', params)
}

export function onlineActivity(id: string, startTime?: string) {
  return request.put<void>(`/api/v1/admin/activity/${id}/online`, startTime ? { startTime } : {})
}

export function offlineActivity(id: string) {
  return request.put<void>(`/api/v1/admin/activity/${id}/offline`)
}

// ======================== 内容审核（08 §5.9） ========================

export interface IAdminReviewResp {
  id: string
  orderId: string
  userId: string
  therapistId: string
  overallRating: number
  skillRating: number
  serviceRating: number
  punctualRating: number
  content: string
  images: string
  tags: string
  isAnonymous: number
  reply: string
  isVisible: number
  createdAt: string
}

export interface IAdminComplaintResp {
  id: string
  orderId: string
  userId: string
  againstType: number
  againstId: string
  type: number
  description: string
  images: string
  status: number
  afterSaleSubStatus: string
  handlerId: string
  handleResult: string
  handledAt: string
  createdAt: string
}

export function getReviewList(params: { isVisible?: number; therapistId?: string; page?: number; pageSize?: number }) {
  return request.get<PageResult<IAdminReviewResp>>('/api/v1/admin/review/list', params)
}

export function auditReview(id: string, visible: boolean) {
  return request.post<void>(`/api/v1/admin/review/${id}/audit`, { visible })
}

export function getComplaintList(params: { status?: number; page?: number; pageSize?: number }) {
  return request.get<PageResult<IAdminComplaintResp>>('/api/v1/admin/complaint/list', params)
}

export function handleComplaint(id: string, status: number, handleResult: string) {
  return request.post<void>(`/api/v1/admin/complaint/${id}/handle`, { status, handleResult })
}

// ======================== 工单（08 §5.27） ========================

export interface ITicketListResp {
  ticketNo: string
  ticketType: number
  priority: number
  status: number
  statusLabel: string
  title: string
  createdAt: string
}

export interface ITicketDetailResp {
  ticketNo: string
  ticketType: number
  ticketTypeLabel: string
  priority: number
  priorityLabel: string
  status: number
  statusLabel: string
  orderNo: string
  title: string
  description: string
  assignedAgentId: string
  resolutionType: number
  resolutionNote: string
  createdAt: string
  closedAt: string
}

export interface ITicketJudgeReq {
  resolutionType: number
  resolutionNote?: string
}

export interface ITicketExecuteReq {
  refundAmount?: number
  compensationAmount?: number
  executeNote?: string
}

export function getTicketList(params: { status?: number; ticketType?: number }) {
  return request.get<ITicketListResp[]>('/api/v1/admin/cs/tickets', params)
}

export function getTicketDetail(ticketNo: string) {
  return request.get<ITicketDetailResp>(`/api/v1/admin/cs/tickets/${ticketNo}`)
}

export function acceptTicket(ticketNo: string) {
  return request.put<void>(`/api/v1/admin/cs/tickets/${ticketNo}/accept`)
}

export function evidenceTicket(ticketNo: string) {
  return request.put<void>(`/api/v1/admin/cs/tickets/${ticketNo}/evidence`)
}

export function judgeTicket(ticketNo: string, data: ITicketJudgeReq) {
  return request.put<void>(`/api/v1/admin/cs/tickets/${ticketNo}/judge`, data)
}

export function executeTicket(ticketNo: string, data: ITicketExecuteReq) {
  return request.put<void>(`/api/v1/admin/cs/tickets/${ticketNo}/execute`, data)
}

export function closeTicket(ticketNo: string) {
  return request.put<void>(`/api/v1/admin/cs/tickets/${ticketNo}/close`)
}

export function getTicketStats() {
  return request.get<Record<string, number>>('/api/v1/admin/cs/tickets/stats')
}

// ======================== 预警中心（08 §5.4） ========================

export interface IAlertItemResp {
  alertType: string
  priority: number
  targetId: string
  targetName: string
  metricValue: string
  threshold: string
  triggeredAt: string
}

export function getAlertList() {
  return request.get<IAlertItemResp[]>('/api/v1/admin/alerts')
}

// ======================== 用户管理（08 §5.3） ========================
export interface IAdminUserQuery {
  keyword?: string
  status?: number
  page?: number
  pageSize?: number
}

export interface IAdminUserListResp {
  id: string
  mobile: string
  nickname: string
  realName: string
  gender: number
  faceVerify: number
  status: number
  cancelStatus: number
  registerCityId: number
  lastLoginAt: string
  createdAt: string
}

export interface IAdminUserDetailResp {
  id: string
  mobile: string
  nickname: string
  avatar: string
  gender: number
  realName: string
  realNameVerified: number
  faceVerify: number
  status: number
  cancelStatus: number
  registerCityId: number
  firstLoginAt: string
  lastLoginAt: string
  createdAt: string
  orderCount: number
  totalSpent: string
}

export function getAdminUserList(params: IAdminUserQuery) {
  return request.get<PageResult<IAdminUserListResp>>('/api/v1/admin/user/list', params)
}

export function getAdminUserDetail(id: string) {
  return request.get<IAdminUserDetailResp>(`/api/v1/admin/user/${id}/detail`)
}

export function changeAdminUserStatus(id: string, status: number) {
  return request.post<void>(`/api/v1/admin/user/${id}/status`, undefined, { params: { status } })
}

export function getAdminUserOrders(id: string, page = 1, pageSize = 20) {
  return request.get<PageResult<Record<string, unknown>>>(`/api/v1/admin/user/${id}/orders`, { page, pageSize })
}

// ======================== 入驻审核（08 §5.2） ========================
export interface IAdminAuditQuery {
  page?: number
  pageSize?: number
}

export interface IAdminMerchantAuditResp {
  id: string
  merchantName: string
  merchantType: number
  mobile: string
  contactName: string
  cityId: number
  status: number
  pendingQualificationCount: number
  createdAt: string
}

export interface IAdminTherapistAuditResp {
  id: string
  name: string
  gender: number
  mobile: string
  level: number
  merchantId: number | null
  status: number
  pendingQualificationCount: number
  createdAt: string
}

export interface IAuditReq {
  approved: boolean
  auditRemark?: string
}

export function getMerchantAuditQueue(params: IAdminAuditQuery) {
  return request.get<PageResult<IAdminMerchantAuditResp>>('/api/v1/admin/audit/merchants', params)
}

export function auditMerchant(id: string, data: IAuditReq) {
  return request.post<void>(`/api/v1/admin/merchant/${id}/audit`, data)
}

export function getTherapistAuditQueue(params: IAdminAuditQuery) {
  return request.get<PageResult<IAdminTherapistAuditResp>>('/api/v1/admin/audit/therapists', params)
}

export function auditTherapist(id: string, data: IAuditReq) {
  return request.post<void>(`/api/v1/admin/therapist/${id}/audit`, data)
}