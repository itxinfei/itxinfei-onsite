import { http } from '@/utils/request'

/**
 * C 端 PIPL 六项个人信息权利（08 §2.9 · 19 §7 / 30 §9.7.5）。
 * 入口在「设置 → 隐私与数据」；后端 itxinfei-onsite-user UserPrivacyController 6 接口全部实现。
 */

/** 授权类型（ConsentRevokeReq.consentTypes，07 v1.24） */
export const CONSENT_TYPE_MAP: Record<number, string> = {
  1: '营销推送',
  2: '画像分析',
  3: '位置采集',
}

/** 删除范围（DELETE /delete-data 的 scopes，08 §2.9） */
export const DELETE_SCOPE_MAP: Record<number, string> = {
  1: '浏览记录',
  2: '地址',
  3: 'IM 记录',
}

/** 更正类型（ProfileEditReq.requestType，07 v1.24） */
export const PROFILE_EDIT_TYPE_MAP: Record<number, string> = {
  1: '手机号',
  2: '姓名',
  3: '其他资料',
}

/** 撤回同意后各项授权状态（0=已撤回 1=生效） */
export interface IConsentStatusResp {
  marketing?: number
  profile?: number
  location?: number
}

/** 删除指定范围数据结果 */
export interface IDeleteDataResp {
  requestId: string
  deletedScopes: number[]
}

/** 资料更正请求（requestType=1/2 时 faceVerifyToken 必填；M1 Mock 忽略） */
export interface IProfileEditReq {
  requestType: number
  oldValue: string
  newValue: string
  faceVerifyToken?: string
}

/** 资料更正受理结果（写 audit_queue 人工审核，3 工作日） */
export interface IProfileEditResp {
  requestId: string
  slaDeadline: string
}

/** 个人信息查阅摘要（脱敏实名/手机 + 各类数据计数） */
export interface IDataSummaryResp {
  realName: string
  mobile: string
  addressCount: number
  orderCount: number
  footprintCount: number
  imSessionCount: number
}

/** 数据导出受理结果（ZIP 链接推送消息中心 · 24h 有效 · 限 7 天/次） */
export interface IDataExportResp {
  requestId: string
  status: number
}

/** 注销受理结果（14 天冷静期，期内登录即恢复） */
export interface IAccountDeactivateResp {
  cancelStatus: number
  deactivateAt: string
  coolingDeadline: string
}

/** 撤回同意权（PUT，即时生效；consentTypes 最多 3 项） */
export function consentRevoke(consentTypes: number[]) {
  return http.put<IConsentStatusResp>('/api/v1/user/privacy/consent-revoke', { consentTypes })
}

/** 删除权（DELETE，scopes 数组走逗号拼接，Spring 侧按 List<Integer> 绑定） */
export function deleteData(scopes: number[]) {
  return http.delete<IDeleteDataResp>('/api/v1/user/privacy/delete-data', { scopes: scopes.join(',') })
}

/** 更正权（POST，写 audit_queue 人工审核 3 工作日） */
export function profileEditRequest(data: IProfileEditReq) {
  return http.post<IProfileEditResp>('/api/v1/user/privacy/profile-edit-request', data)
}

/** 查阅权（GET，返回脱敏摘要与各类计数） */
export function getDataSummary() {
  return http.get<IDataSummaryResp>('/api/v1/user/privacy/data-summary')
}

/** 可携权（POST，异步导出 ZIP 链接推送消息中心） */
export function dataExport() {
  return http.post<IDataExportResp>('/api/v1/user/privacy/data-export')
}

/** 注销权（POST，校验无进行中订单/售后 → 进入 14 天冷静期） */
export function accountDeactivate() {
  return http.post<IAccountDeactivateResp>('/api/v1/user/privacy/account-deactivate')
}
