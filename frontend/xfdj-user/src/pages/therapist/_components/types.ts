/** 技师详情页子组件共享类型 */
import type { ITherapistDetail } from '@/api/types/therapist'

/** Tab 键（服务项目 / 用户评价 / TA 的排班） */
export type TabKey = 'services' | 'reviews' | 'schedule'

/** 认证徽章（详情头部的 tag 行） */
export interface IBadge {
  label: string
  type: 'brand' | 'ok'
}

/** 资质认证项（cert-card 三宫格） */
export interface ICert {
  name: string
  icon: string
  on: boolean
}

/** 详情本体（可直接取接口类型，避免两处定义漂移） */
export type IHeadDetail = ITherapistDetail | null
