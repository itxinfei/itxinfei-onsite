/**
 * 「我的订单」列表的展示映射：状态分组、封面/头像字/技师行/时间/金额文案。
 *
 * 所有函数均为纯函数，页面与卡片组件共用，避免同一套映射写两遍（13 §19.1）。
 * 口径：状态 14 态归 5 组（25 §1.1）；进行中 1..6（含 6a 子态）；退款 9..11。
 */
import type { IOrderListItem } from '@/api/types/order'
import { ORDER_STATUS } from '@/api/types/order'
import { COVERS, type IDemoOrder } from './demo-orders'

export type OrderItem = IOrderListItem | IDemoOrder
export type TabKey = 'all' | 'pay' | 'doing' | 'confirm' | 'refund'

export const TABS: { key: TabKey, label: string }[] = [
  { key: 'all', label: '全部' },
  { key: 'pay', label: '待付款' },
  { key: 'doing', label: '进行中' },
  { key: 'confirm', label: '待确认' },
  { key: 'refund', label: '退款' },
]

export function inGroup(item: OrderItem, key: TabKey): boolean {
  const s = item.status
  switch (key) {
    case 'pay': return s === ORDER_STATUS.PENDING_PAY
    case 'doing': return s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.IN_SERVICE
    case 'confirm': return s === ORDER_STATUS.PENDING_CONFIRM
    case 'refund': return s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.REFUNDED
    default: return true
  }
}

/** 原型仅「待付款 / 进行中」带数量角标 */
export function showCount(key: TabKey): boolean {
  return key === 'pay' || key === 'doing'
}

/** 演示数据自带封面；真实数据无封面字段（45 §8 缺口），按订单号散列取图 */
export function coverOf(o: OrderItem): string {
  const demo = o as Partial<IDemoOrder>
  if (demo.cover)
    return `/static/proto/deals/${demo.cover}`
  let h = 0
  for (let i = 0; i < o.orderNo.length; i++) h = (h * 31 + o.orderNo.charCodeAt(i)) % 9973
  return `/static/proto/deals/${COVERS[h % COVERS.length]}`
}

/** 头像字：取项目名首字 */
export function avatarTextOf(o: OrderItem): string {
  return (o.serviceName || '服').slice(0, 1)
}

/** "2026-10-27 14:30:00.000" -> "10-27 14:30"；空值回落 "-" */
export function mdTime(s: string): string {
  if (!s)
    return '-'
  const m = s.match(/(\d{4})-(\d{2})-(\d{2})[ T](\d{2}):(\d{2})/)
  return m ? `${m[2]}-${m[3]} ${m[4]}:${m[5]}` : s
}

/** 演示数据用「张师傅 · 90 分钟」；真实接口无 technicianName/duration（45 §8 缺口），降级为下单时间 */
export function techTextOf(o: OrderItem): string {
  const demo = o as Partial<IDemoOrder>
  if (demo.technicianName)
    return `${demo.technicianName} · ${demo.duration} 分钟`
  const real = o as Partial<IOrderListItem>
  return `${mdTime(real.createdAt || '')} 下单`
}

/** 状态标签文案（tag 语义色 09 §2.9） */
export function tagClass(s: number): string {
  if (s === ORDER_STATUS.PENDING_PAY)
    return 'tag--pay'
  if (s >= ORDER_STATUS.PENDING_ACCEPT && s <= ORDER_STATUS.IN_SERVICE)
    return 'tag--doing'
  if (s === ORDER_STATUS.PENDING_CONFIRM)
    return 'tag--confirm'
  if (s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.REFUNDED)
    return 'tag--refund'
  if (s === ORDER_STATUS.COMPLETED || s === ORDER_STATUS.SETTLEMENT_PENDING || s === ORDER_STATUS.SETTLED)
    return 'tag--done'
  return ''
}

/** 金额行标签随状态（原型：应付/实付/退款金额） */
export function amountLabel(s: number): string {
  if (s === ORDER_STATUS.PENDING_PAY)
    return '应付金额'
  if (s >= ORDER_STATUS.AFTER_SALE && s <= ORDER_STATUS.REFUNDED)
    return '退款金额'
  return '实付金额'
}

export interface FootAction {
  /** 动作标识，页面据此分发（避免把函数塞进模板） */
  key: ActionKey
  text: string
  variant: 'primary' | 'quiet'
}

export type ActionKey
  = | 'detail'
    | 'contact'
    | 'pay'
    | 'refund'
    | 'confirm'
    | 'review'
    | 'reviewed'
    | 'service'
    | 'extend'
    | 'cancel'

