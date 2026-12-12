import { http } from '@/utils/request'

/**
 * 技师端安全中心（08 §5.28 · 后端 itxinfei-onsite-safety TherapistSafetyController 3 接口
 * ＋ itxinfei-onsite-therapist TherapistSafetyContactController 5 接口，O-115 第 210 批落地）。
 * 与 C 端 `user/safety/*` 同构，区别仅在前缀与主体（技师本人）。
 */

/** 紧急联系人项（EmergencyContactResp，出参姓名+关系+尾号脱敏） */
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

/** 关系字典（07 §2 therapist_emergency_contact.relationship 注释） */
export const RELATIONSHIP_MAP: Record<number, string> = {
  0: '其他',
  1: '父母',
  2: '配偶',
  3: '子女',
  4: '兄弟姐妹',
  5: '朋友',
}

/** GPS 坐标（缺省由后端回退最近轨迹点，SafetyServiceImpl） */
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

/* ── 紧急联系人 CRUD（08 §5.28 therapist/safety/emergency-contacts）───────── */

/** 联系人列表（上限 3 条、每技师最多 1 条默认） */
export function getEmergencyContacts() {
  return http.get<IEmergencyContact[]>('/api/v1/therapist/safety/emergency-contacts')
}

/** 新增联系人（超 3 条返回 400） */
export function createEmergencyContact(data: IEmergencyContactCreateReq) {
  return http.post<string>('/api/v1/therapist/safety/emergency-contacts', data)
}

/** 修改联系人 */
export function updateEmergencyContact(id: string, data: Partial<IEmergencyContactCreateReq>) {
  return http.put<void>(`/api/v1/therapist/safety/emergency-contacts/${id}`, data)
}

/** 删除联系人（删默认联系人需前端二次确认） */
export function deleteEmergencyContact(id: string) {
  return http.delete<void>(`/api/v1/therapist/safety/emergency-contacts/${id}`)
}

/** 设为默认联系人（互斥） */
export function setDefaultEmergencyContact(id: string) {
  return http.post<void>(`/api/v1/therapist/safety/emergency-contacts/${id}/set-default`)
}

/* ── sos-alert 族（08 §5.28，状态域 status∈[2,5] 唯一口径 05 ⑰）─────────── */

/** 一键报警（长按 3s + 后端冷却 120s 双防；创建 P0 工单 + 短信通知默认联系人） */
export function sosAlert(data?: ISafetyGps) {
  return http.post<ISosAlertResp>('/api/v1/therapist/safety/sos-alert', data ?? {})
}

/** 行程分享（间隔 300s，推默认联系人：技师姓名+ETA+实时位置） */
export function shareTrip(data?: ISafetyGps) {
  return http.post<IShareTripResp>('/api/v1/therapist/safety/share-trip', data ?? {})
}

/** 获取当前进行中行程（行程分享面板用） */
export function getCurrentTrip() {
  return http.get<ICurrentTrip | null>('/api/v1/therapist/safety/current-trip')
}
