/**
 * 「我的订单」列表的原型示例数据。
 *
 * 口径：56 计划 §5-Q2 甲「列表走真实接口，未登录/失败回落演示数据」（与 review/list 一致）。
 * 逐条对应 docs/prototypes/c-order-list.html 的 5 张卡。
 *
 * 字段缺口（不得自造接口，缺口登记 45 §8）：
 *   08 §2.5 OrderListResp 只有 orderNo/status/statusLabel/serviceName/payAmount/
 *   appointTime/createdAt，没有 technicianName / duration / 封面，
 *   所以真实数据下技师行降级为「下单时间」、封面按订单号散列取图。
 */
import { ORDER_STATUS } from '@/api/types/order'

export interface IDemoOrder {
  orderNo: string
  status: number
  statusLabel: string
  serviceName: string
  payAmount: string
  appointTime: string
  technicianName: string
  duration: number
  cover: string
  /** O-114：是否已评价（真实接口 08 v1.30 返回；演示数据缺省即未评价） */
  reviewed?: boolean
}

export const DEMO_ORDERS: IDemoOrder[] = [
  { orderNo: 'XF202610260001', status: ORDER_STATUS.PENDING_PAY, statusLabel: '待付款', serviceName: '中式全身推拿', payAmount: '22600', appointTime: '2026-10-27 14:30:00', technicianName: '张师傅', duration: 90, cover: 'deal-tuina.jpg' },
  { orderNo: 'XF202610250007', status: ORDER_STATUS.DEPARTED, statusLabel: '进行中', serviceName: '肩颈疏通', payAmount: '16600', appointTime: '2026-10-26 19:00:00', technicianName: '李师傅', duration: 60, cover: 'deal-shoulder.jpg' },
  { orderNo: 'XF202610240013', status: ORDER_STATUS.IN_SERVICE, statusLabel: '进行中', serviceName: '泰式 SPA', payAmount: '39800', appointTime: '2026-10-25 20:00:00', technicianName: '王师傅', duration: 120, cover: 'deal-thai.jpg' },
  { orderNo: 'XF202610230021', status: ORDER_STATUS.PENDING_CONFIRM, statusLabel: '待确认', serviceName: '沉浸式头部减压', payAmount: '29800', appointTime: '2026-10-24 21:00:00', technicianName: '陈师傅', duration: 80, cover: 'deal-head.jpg' },
  { orderNo: 'XF202610210032', status: ORDER_STATUS.REFUNDING, statusLabel: '退款中', serviceName: '脊柱舒压', payAmount: '18080', appointTime: '2026-10-22 18:30:00', technicianName: '赵师傅', duration: 60, cover: 'deal-spine.jpg' },
]

/** 真实数据无封面字段时的散列取图池 */
export const COVERS = ['deal-tuina.jpg', 'deal-shoulder.jpg', 'deal-thai.jpg', 'deal-head.jpg', 'deal-spine.jpg']
