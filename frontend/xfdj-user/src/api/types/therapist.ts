/** 技师卡片内嵌服务摘要（TherapistListItemResp.ServiceBrief） */
export interface ITherapistServiceBrief {
  serviceId: string
  name: string
  duration: number
  price: string // 分，String
}

/** 技师列表卡片（TherapistListItemResp） */
export interface ITherapistListItem {
  id: string
  name: string
  avatar: string
  gender: number // 1男 2女
  rating: number
  level: number // 1新人 2资深 3专家 4金牌
  distance: number | null // km
  tags: string[]
  services: ITherapistServiceBrief[]
  isFavorite: boolean
}

/** 技师详情（TherapistDetailResp） */
export interface ITherapistDetail {
  id: string
  name: string
  avatar: string
  gender: number
  birthYear: number
  intro: string
  tags: string[]
  workYears: number
  level: number
  rating: number
  ratingCount: number
  totalOrders: number
  monthOrders: number
  onlineStatus: number // 0离线 1空闲 2服务中 3忙碌
  authFace: boolean
  authHealth: boolean
  authSkill: boolean
  isFavorite: boolean
}

/** 技师已绑定服务项目（TherapistServiceResp） */
export interface ITherapistService {
  serviceId: string
  name: string
  defaultPrice: string
  customPrice: string | null
  effectivePrice: string
  durationMin: number
  isVisible: number
}

/** 排班时段（ScheduleDayResp.SlotResp） */
export interface IScheduleSlot {
  start: string // HH:mm
  end: string // HH:mm
  available: number // 1可约 0占用
}

/** 排班查询响应（ScheduleDayResp） */
export interface IScheduleDay {
  date: string // yyyy-MM-dd
  slots: IScheduleSlot[]
}

/** 我的收藏技师（UserFavoriteResp，08 §2.9 GET /api/v1/user/favorite/list）
 *  仅收藏记录本体，技师详情由前端按需取技师域（后端不跨模块关联）。 */
export interface IUserFavorite {
  id: string
  therapistId: string
  createdAt: string
}

/** 技师列表查询参数 */
export interface ITherapistListQuery {
  cityId?: number
  lat?: number
  lng?: number
  level?: number
  gender?: number
  sort?: 'distance' | 'rating' | 'orders'
  pageNum?: number
  pageSize?: number
}
