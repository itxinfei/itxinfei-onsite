import { ORDER_STATUS } from '@/api/types/order'
import type { IOrderDetail, IOrderTrack } from '@/api/types/order'

/**
 * 原型示例订单（对齐 docs/prototypes/c-order-detail.html 的「服务中」态）。
 * 字段限 OrderDetailResp / OrderTrackResp 契约；时间基于当前时间动态生成
 * （服务开始 = 现在 - 20min），避免演示态计时出现巨大差值。
 * 调用方：未登录或接口不可用时回落本数据（56 §5-Q3 甲）。
 */
export function buildDemoOrder(): { detail: IOrderDetail, track: IOrderTrack } {
  const fmt = (d: Date) =>
    `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:00`
  const now = new Date()
  const start = new Date(now.getTime() - 20 * 60000)
  const arrive = new Date(start.getTime() - 15 * 60000)
  const depart = new Date(arrive.getTime() - 15 * 60000)
  const accept = new Date(depart.getTime() - 5 * 60000)
  const appoint = new Date(start.getTime() - 30 * 60000)
  const pt = (d: Date) => fmt(d)
  return {
    detail: {
      orderId: 'O202610250007',
      orderNo: 'XF202610250007',
      status: ORDER_STATUS.IN_SERVICE,
      statusLabel: '服务中',
      serviceId: 'S20260007',
      serviceName: '肩颈疏通',
      duration: 60,
      amount: '15800',
      travelFee: '800',
      discountAmount: '0',
      payAmount: '16600',
      appointTime: pt(appoint),
      therapistId: 'T20260001',
      merchantId: 'M20260001',
      addressSnapshot: '{"city":"武汉市","district":"洪山区","detail":"珞喻路 18 号 3 栋"}',
      userRemark: null,
      cancelReason: null,
      payTime: pt(accept),
      confirmStatus: 0,
      confirmStartTime: null,
      confirmEndTime: null,
      createdAt: pt(accept),
    },
    track: {
      orderNo: 'XF202610250007',
      status: ORDER_STATUS.IN_SERVICE,
      therapist: {
        id: 'T20260001',
        name: '李师傅',
        avatar: '/static/proto/avatars/tech-senior.jpg',
        mobileMask: '138****0000',
      },
      tracks: [
        { eventType: 0, eventTypeLabel: '已接单', longitude: null, latitude: null, snapshotImage: null, createdAt: pt(accept) },
        { eventType: 1, eventTypeLabel: '技师出发', longitude: null, latitude: null, snapshotImage: null, createdAt: pt(depart) },
        { eventType: 2, eventTypeLabel: '已到达', longitude: null, latitude: null, snapshotImage: null, createdAt: pt(arrive) },
        { eventType: 3, eventTypeLabel: '服务开始', longitude: null, latitude: null, snapshotImage: null, createdAt: pt(start) },
      ],
      currentLocation: null,
    },
  }
}
