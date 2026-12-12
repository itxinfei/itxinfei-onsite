/**
 * 技师端接口类型（唯一来源：docs/08-接口设计(API).md §3）
 *
 * 约定（10 §1 / 08 §1）：
 * - 金额单位分，出参一律 String，禁止在类型层转 number；
 * - 雪花 ID 出参一律 String，避免 JS 精度丢失；
 * - 时间统一 yyyy-MM-dd HH:mm:ss（Asia/Shanghai）。
 */

/** 分页返回体（08 §1.5 PageResult） */
export interface IPageResult<T> {
  total: number
  pageNum: number
  pageSize: number
  list: T[]
}

// ==================== 认证（08 §3.1） ====================

/** 发送短信验证码入参 */
export interface ISmsSendReq {
  mobile: string
}

/** 手机号 + 验证码登录入参 */
export interface ITherapistLoginReq {
  mobile: string
  code: string
}

/** 小程序微信一键登录入参（M1 Mock） */
export interface IMiniLoginReq {
  code: string
  nickname?: string
  avatar?: string
}

/** 登录响应（login / mini-login 共用） */
export interface ITherapistLoginResp {
  token: string
  /** token 剩余有效秒数（O-38① 动态回填） */
  expiresIn: number
  isNew: boolean
  therapistId: string
}

/** 人脸核身入参 */
export interface IFaceVerifyReq {
  realName: string
  idCardNo: string
}

/** 人脸核身响应 */
export interface IFaceVerifyResp {
  isVerified: boolean
  /** 2 = 二要素通过 */
  verifyType: number
}

// ==================== 工作台（08 §3.3） ====================

export interface IWorkbench {
  todayOrders: number
  /** 今日收入（分，String） */
  todayIncome: string
  pendingOrders: number
  monthOrders: number
  /** 本月收入（分，String） */
  monthIncome: string
  rating: number | null
  notifications: string[]
}

// ==================== 订单（08 §3.4 / §3.5） ====================

/** 派单视角订单列表项 */
export interface IDispatchOrder {
  orderNo: string
  status: number
  statusLabel: string
  serviceName: string
  address: string
  appointTime: string
  /** 实付金额（分，String） */
  payAmount: string
  therapistId: string | null
  createdAt: string
}

/** 拒单入参 */
export interface IRejectReq {
  reason: string
}

/** 到达打卡入参 */
export interface IArriveReq {
  longitude: number
  latitude: number
  image?: string
}

/** 发起加钟入参（08 §3.5 extend） */
export interface IExtendReq {
  /** 追加时长（分钟，15 的整数倍，15–180） */
  addMinutes: number
}

/** 发起加钟出参 */
export interface IExtendResp {
  orderNo: string
  addMinutes: number
  /** 补差价金额（分，String） */
  amount: string
}

/**
 * 订单状态枚举（唯一权威 25 §1.1 / 07 §2，0-13；禁按旧前端口径改写）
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

// ==================== 排班（08 §3.6） ====================

/** 排班时段 */
export interface IScheduleSlot {
  /** HH:mm */
  start: string
  /** HH:mm */
  end: string
  /** 1 可约 / 0 占用 */
  available: number
}

/** 单日排班 */
export interface IScheduleDay {
  /** yyyy-MM-dd */
  date: string
  slots: IScheduleSlot[]
}

/** 批量设置排班入参（按日覆盖） */
export interface IScheduleBatchUpdateReq {
  /** yyyy-MM-dd */
  date: string
  slots: IScheduleSlot[]
}

/** 设置休息入参（批量清空指定日期排班） */
export interface IScheduleRestReq {
  /** yyyy-MM-dd[] */
  dates: string[]
}

// ==================== 收入（08 §3.7） ====================

export interface IIncomeSummary {
  /** 本月收入（分，String） */
  monthIncome: string
  /** 累计收入（分，String） */
  totalIncome: string
  /** 待结算金额（分，String） */
  pendingSettle: string
}

export interface IIncomeEntry {
  orderNo: string
  /** 金额（分，String） */
  amount: string
  /** M1 固定 ORDER_INCOME */
  type: string
  time: string
}

// ==================== 资料（08 §3.8） ====================

export interface ITherapistProfile {
  id: string
  name: string
  avatar: string | null
  /** 1 男 / 2 女 */
  gender: number | null
  birthYear: number | null
  /** 库内已脱敏 */
  mobile: string
  intro: string | null
  skill: string[]
  workYears: number | null
  /** 1 新人 / 2 资深 / 3 专家 / 4 金牌 */
  level: number
  cityId: number | null
  serviceRadius: number | null
  /** 0 未 / 1 已 */
  authFace: number
  authHealth: number
  authSkill: number
  /** 0 离线 / 1 空闲 / 2 服务中 / 3 忙碌 */
  onlineStatus: number
  /** 0 待审核 / 1 上岗 / 2 休息 / 3 下线 / 4 冻结 */
  status: number
  gradeScore: number | null
  ratingCount: number | null
  totalOrders: number | null
  monthOrders: number | null
}

/** 修改资料入参（仅可自维护字段） */
export interface IProfileUpdateReq {
  intro?: string
  serviceRadius?: number
  /** 专长标签，逗号分隔 */
  skill?: string
}

export interface ITherapistService {
  serviceId: string
  name: string
  /** 项目默认价格（分，String） */
  defaultPrice: string
  /** 技师自定义价格（分，String）；null=沿用默认价 */
  customPrice: string | null
  /** 生效价格（分，String） */
  effectivePrice: string
  durationMin: number
  /** 1 可见 / 0 隐藏 */
  isVisible: number
}

export interface IServiceBindReq {
  serviceIds: string[]
  /** 自定义价格（分）；不传沿用项目默认价 */
  customPrice?: number
}

export interface ITherapistReview {
  reviewId: string
  userName: string
  overallRating: number
  content: string | null
  images: string[]
  tags: string[]
  reply: string | null
  createdAt: string
}

// ==================== 入驻（08 §3.2） ====================

export interface IQualificationItem {
  id: string
  /** 1 健康证 / 2 技能证 / 3 身份证 / 4 培训合格 */
  qualType: number
  /** 0 待审核 / 1 通过 / 2 驳回 */
  auditStatus: number
  validUntil: string
}

export interface IOnboardingStatus {
  therapistId: string
  name: string | null
  mobile: string | null
  cityId: number | null
  merchantId: string | null
  /** 0 待审核 / 1 上岗 / 2 休息 / 3 下线 / 4 冻结 */
  status: number
  auditRemark: string | null
  createdAt: string | null
  qualifications: IQualificationItem[]
}

export interface IQualificationUploadReq {
  certNo: string
  certImage: string
  /** yyyy-MM-dd */
  validFrom: string
  /** yyyy-MM-dd */
  validUntil: string
}

export interface IQualificationUploadResp {
  qualificationId: string
  auditStatus: number
  therapistId: string
}

export interface IOnboardingSubmitReq {
  name: string
  gender: number
  mobile: string
  idCard: string
  cityId: number
  merchantId?: string
  serviceRadius?: number
  intro?: string
  skills?: string
  qualificationIds?: string[]
}

export interface IOnboardingSubmitResp {
  therapistId: string
  status: number
}

// ==================== 位置上报（08 §3.5） ====================

export interface ILocationReportReq {
  longitude: number
  latitude: number
  orderNo?: string
}
