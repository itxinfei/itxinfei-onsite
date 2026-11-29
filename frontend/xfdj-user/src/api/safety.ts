import { http } from '@/utils/request'
import type { CustomRequestOptions } from '@/utils/http/types'

/**
 * 紧急联系人（08 §5.28 / 07 §2 emergency_contact）
 * 上限 3 条、每用户最多 1 条默认；列表仅返回姓名 + 关系 + 脱敏手机号。
 */

/** 紧急联系人项（EmergencyContactResp） */
export interface IEmergencyContact {
  id: string
  contactName: string
  /** 0其他/1父母/2配偶/3子女/4兄弟姐妹/5朋友（07 §2 DDL 注释） */
  relationship: number
  /** 已脱敏，如 138****1234（后端不下发明文） */
  mobileMasked: string
  /** 0否 1默认 */
  isDefault: number
  createdAt: string
}

export interface IEmergencyContactCreateReq {
  contactName: string
  relationship: number
  contactMobile: string
}

/** 关系字典（07 §2 emergency_contact.relationship 注释） */
export const RELATIONSHIP_MAP: Record<number, string> = {
  0: '其他',
  1: '父母',
  2: '配偶',
  3: '子女',
  4: '兄弟姐妹',
  5: '朋友',
}

/**
 * 联系人表单提交载荷（页内表单子组件 → 父页接口调用）。
 * 新增必填手机号；编辑态 contactMobile 留空表示不改（后端 UpdateReq 非空字段才更新）。
 */
export type EmergencyContactFormPayload = {
  mode: 'create'
  data: IEmergencyContactCreateReq
} | {
  mode: 'update'
  id: string
  data: Partial<IEmergencyContactCreateReq>
}

/** 联系人列表（08 §5.28 GET /api/v1/user/safety/emergency-contacts） */
export function getEmergencyContacts(options?: Partial<CustomRequestOptions>) {
  return http.get<IEmergencyContact[]>('/api/v1/user/safety/emergency-contacts', undefined, undefined, options)
}

/** 新增联系人（08 §5.28 POST，超 3 条返回 400） */
export function createEmergencyContact(data: IEmergencyContactCreateReq) {
  return http.post<string>('/api/v1/user/safety/emergency-contacts', data)
}

/** 修改联系人（08 §5.28 PUT /{id}） */
export function updateEmergencyContact(id: string, data: Partial<IEmergencyContactCreateReq>) {
  return http.put<void>(`/api/v1/user/safety/emergency-contacts/${id}`, data)
}

/** 删除联系人（08 §5.28 DELETE /{id}；默认联系人需前端二次确认） */
export function deleteEmergencyContact(id: string) {
  return http.delete<void>(`/api/v1/user/safety/emergency-contacts/${id}`)
}

/** 设为默认（08 §5.28 POST /{id}/set-default，互斥） */
export function setDefaultEmergencyContact(id: string) {
  return http.post<void>(`/api/v1/user/safety/emergency-contacts/${id}/set-default`)
}

/**
 * sos-alert 族（08 §5.28 C 端同构）
 * 状态域 status∈[2,5]（05 ⑰ 唯一口径）；坐标可选，缺省由后端回退最近轨迹点。
 */

/** GPS 坐标（WGS84/GCJ02 由端侧定位决定，BigDecimal 出/入参） */
export interface ISafetyGps {
  longitude?: number
  latitude?: number
}

/** 一键报警响应（SosAlertResp） */
export interface ISosAlertResp {
  eventId: string
  ticketNo: string
  message: string
}

/** 行程分享响应（ShareTripResp） */
export interface IShareTripResp {
  shared: boolean
  message: string
  intervalSeconds: number
}

/** 当前进行中行程（CurrentTripResp，无进行中订单 data=null） */
export interface ICurrentTrip {
  orderNo: string
  status: number
  statusLabel: string
  appointTime: string
  serviceName: string
  therapistName: string
  addressSnapshot: string
}

/** 一键报警（08 §5.28 POST；长按 3s + 后端冷却 120s 双防） */
export function sosAlert(data?: ISafetyGps) {
  return http.post<ISosAlertResp>('/api/v1/user/safety/sos-alert', data ?? {})
}

/** 行程分享（08 §5.28 POST；间隔 300s，推默认联系人） */
export function shareTrip(data?: ISafetyGps) {
  return http.post<IShareTripResp>('/api/v1/user/safety/share-trip', data ?? {})
}

/** 获取当前进行中行程（08 §5.28 GET，行程分享面板用） */
export function getCurrentTrip(options?: Partial<CustomRequestOptions>) {
  return http.get<ICurrentTrip | null>('/api/v1/user/safety/current-trip', undefined, undefined, options)
}
