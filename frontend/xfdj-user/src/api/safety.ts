import { http } from '@/utils/request'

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

/** 联系人列表（08 §5.28 GET /api/v1/user/safety/emergency-contacts） */
export function getEmergencyContacts() {
  return http.get<IEmergencyContact[]>('/api/v1/user/safety/emergency-contacts')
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
