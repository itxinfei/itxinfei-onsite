/**
 * 订单列表共用工具（列表表格 / 详情抽屉 / 退款审批弹窗三处共用，避免各写一份映射）。
 *
 * - statusTagType / onlineTagType：25 状态机与 39 §3.3 的标签色口径；
 * - trackIconType / trackLabel：履约时间轴（08 §4.4 order/track）的事件图标与文案；
 * - parseAddressSnapshot：07 §2 order.address_snapshot（name/mobile/address/longitude/latitude）
 *   是 JSON 字符串，详情各处都要读，集中解析并对坏数据兜底返回 null。
 *
 * 返回类型全部由分支字面量推导（不写 string），el-tag 的 type 才能通过类型检查。
 */
import { enumLabel, TRACK_EVENT_MAP } from '@/utils/format'
import type { ITrackPointResp } from '@/api/merchant'

export interface OrderStatusTab {
  label: string
  value: number | undefined
}

/** 状态 Tab 列表（39 §3.3 → 25 态映射）：Tab 条与筛选下拉共用一份，别各写一遍。 */
export const ORDER_STATUS_TABS: OrderStatusTab[] = [
  { label: '全部', value: undefined },
  { label: '待接单', value: 1 },
  { label: '已派单', value: 2 },
  { label: '技师出发', value: 3 },
  { label: '已到达', value: 4 },
  { label: '服务中', value: 5 },
  { label: '待用户确认', value: 6 },
  { label: '已完成', value: 7 },
  { label: '待分账', value: 8 },
  { label: '售后中', value: 9 },
  { label: '已取消', value: 12 },
]

export function statusTagType(status: number) {  if (status === 7 || status === 13)
    return 'success'
  if (status === 12 || status === 11)
    return 'info'
  if (status === 9 || status === 10)
    return 'warning'
  if (status === 0)
    return 'danger'
  return 'primary'
}

export function onlineTagType(status: number) {
  if (status === 1)
    return 'success'
  if (status === 2)
    return 'warning'
  if (status === 3)
    return 'danger'
  return 'info'
}

export function trackIconType(eventType: number) {
  if (eventType === 9 || eventType === 5)
    return 'danger'
  if (eventType === 4)
    return 'success'
  return 'primary'
}

export function trackLabel(point: ITrackPointResp) {
  return point.eventTypeLabel || enumLabel(TRACK_EVENT_MAP, point.eventType)
}

/** 地址快照 JSON 展开；空值或坏数据一律 null，模板侧用可选链兜底。 */
export function parseAddressSnapshot(snapshot?: string | null): Record<string, unknown> | null {
  if (!snapshot)
    return null
  try {
    return JSON.parse(snapshot) as Record<string, unknown>
  }
  catch {
    return null
  }
}
