/**
 * 技师列表页共享类型（排序条 / chip 条 / 筛选面板的 props 契约）。
 * 独立 .ts：<script setup> 内不允许 export。
 */
export type { ITherapistListItem } from '@/api/therapist'

/** 排序条项 */
export interface ISortItem {
  key: string
  label: string
  arrow: boolean
}

/** 筛选 chip 项 */
export interface IChip {
  label: string
  on: boolean
}

/** 筛选面板草稿 / 生效条件 */
export interface IFilterDraft {
  distance: string
  rating: string
  level: string
  tag: string
}
