/** 费用试算请求（OrderCalcReq） */
export interface IOrderCalcReq {
  serviceId: string // 雪花ID，String 传输避免 JS 精度丢失
  therapistId?: string
  appointTime: string // yyyy-MM-dd HH:mm:ss
  addressId: string
  couponId?: string
  durationMinutes?: number
  sceneType?: number // 1家庭 2酒店 3写字楼 4医院 5其他
}

/** 费用试算响应（OrderCalcResp） */
export interface IOrderCalcResp {
  amount: string // 分
  travelFee: string
  discountAmount: string
  payAmount: string
}

/** 创建订单请求（OrderCreateReq） */
export interface IOrderCreateReq {
  serviceId: string // 雪花ID，String 传输避免 JS 精度丢失
  therapistId?: string
  appointTime: string
  addressId: string
  userRemark?: string
  couponId?: string
  durationMinutes?: number
  sceneType?: number
  hotelName?: string
  roomNo?: string
}

/** 创建订单响应（OrderCreateResp） */
export interface IOrderCreateResp {
  orderNo: string
  amount: string
  travelFee: string
  discountAmount: string
  payAmount: string
  status: number
  payDeadline: string
}

/** 订单详情响应（OrderDetailResp） */
export interface IOrderDetail {
  orderId: string // 订单主键 ID（评价提交需要）
  orderNo: string
  status: number
  statusLabel: string
  /** G9 验收子态（08 v1.31 / 07 order.confirm_status）：0未确认 1用户确认中 2用户已确认 3超时默认通过；null 视为 0 */
  confirmStatus: number | null
  serviceId: string
  serviceName: string
  duration: number
  amount: string
  travelFee: string
  discountAmount: string
  payAmount: string
  appointTime: string
  therapistId: string | null
  merchantId: string
  addressSnapshot: string
  userRemark: string | null
  cancelReason: string | null
  payTime: string | null
  /** G9 用户发起验收时间（confirm-start 写入，未发起为 null） */
  confirmStartTime: string | null
  /** G9 用户确认通过时间（confirm-end / 超时默认通过写入，未完成为 null） */
  confirmEndTime: string | null
  createdAt: string
}

/** 订单列表项（OrderListResp） */
export interface IOrderListItem {
  orderNo: string
  status: number
  statusLabel: string
  serviceName: string
  /** 实付金额（分，String） */
  payAmount: string
  appointTime: string
  createdAt: string
  /** 是否已提交评价（08 v1.30 / O-114）：已完成单据此渲染「已评价/去评价」 */
  reviewed?: boolean
}

/** Mock 支付响应（MockPayResp） */
export interface IMockPayResp {
  payUrl: string
  payNo: string
}

/** 支付状态查询响应（PayStatusResp） */
export interface IPayStatusResp {
  orderNo: string
  payStatus: 'UNPAID' | 'PAID'
  payTime: string | null
}

/** Mock 支付回调请求（PayCallbackMockReq，08 §6.1 M1 Mock 通道） */
export interface IPayCallbackMockReq {
  orderNo: string
  payNo: string
  amount: number // 分，Long
}

/** 催单响应（UrgeResp） */
export interface IUrgeResp {
  urgeCount: number
  nextUrgeAfterSec: number
}

/** 履约轨迹技师摘要（OrderTrackResp.TherapistBrief） */
export interface ITrackTherapist {
  id: string
  name: string
  avatar: string
  mobileMask: string
}

/** 地理坐标（OrderTrackResp.Location） */
export interface ITrackLocation {
  longitude: number
  latitude: number
}

/** 轨迹点（TrackPointResp） */
export interface ITrackPoint {
  eventType: number // 0已接单 1出发 2到达 3开始 4结束 5异常 9报警
  eventTypeLabel: string
  longitude: number | null
  latitude: number | null
  snapshotImage: string | null
  createdAt: string
}

/** 履约轨迹响应（OrderTrackResp） */
export interface IOrderTrack {
  orderNo: string
  status: number
  therapist: ITrackTherapist | null
  tracks: ITrackPoint[]
  currentLocation: ITrackLocation | null
}

/**
 * 订单状态枚举（唯一权威 25 v1.13 §1.1 / 07 §2 枚举表，0-13；禁按旧前端口径改写）
 * 注：6a「用户确认中」为 status=6 + confirm_status=1 的子态，不单独占状态值。
 */
export const ORDER_STATUS = {
  PENDING_PAY: 0, // 待支付
  PENDING_ACCEPT: 1, // 待接单
  DISPATCHED: 2, // 已派单
  DEPARTED: 3, // 技师出发
  ARRIVED: 4, // 已到达
  IN_SERVICE: 5, // 服务中
  PENDING_CONFIRM: 6, // 待用户确认（G9；confirm_status=1 即 6a 用户确认中）
  COMPLETED: 7, // 已完成
  SETTLEMENT_PENDING: 8, // 待分账
  AFTER_SALE: 9, // 售后中
  REFUNDING: 10, // 退款中
  REFUNDED: 11, // 已退款
  CANCELLED: 12, // 已取消
  SETTLED: 13, // 已分账
} as const

/** 退款申请请求（RefundApplyReq） */
export interface IRefundApplyReq {
  reason: string // 退款原因（必填，≤512）
}

/** 退款申请响应（RefundApplyResp） */
export interface IRefundApplyResp {
  refundNo: string
  refundAmount: string // 分，String 出参
  status: number // 退款单状态（0=申请）
}

/**
 * 虚拟号拨打响应（PrivacyCallResp，08 §2.5）。
 * M1 Mock 通道：axbNo 由订单 ID 确定性生成（同单同号），expireAt 为 24h 后。
 */
export interface IPrivacyCallResp {
  /** 临时中转号（X 号码；M1 Mock 生成，M2 运营商 AXB） */
  axbNo: string
  /** 失效时间（订单完成 + N 小时自动解绑；M1 Mock 24h） */
  expireAt: string
}
