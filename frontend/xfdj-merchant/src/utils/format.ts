// 公共格式化工具：金额分制 ↔ 元、时间、通用字典映射

/**
 * 接口列表字段兜底：非数组（null / 空对象 / 字符串）一律按空数组处理
 *
 * 后端异常兜底或空响应时可能返回 {} 而不是 []，直接 `?? []` 拦不住，
 * 后续 .map / .filter 会整页崩。
 */
export function asArray<T>(v: unknown): T[] {
  return Array.isArray(v) ? (v as T[]) : []
}

/** 分 → 元（展示用），入参为后端 String 出参 */
export function fenToYuan(fen: string | number | null | undefined): string {
  if (fen === null || fen === undefined || fen === '')
    return '0.00'
  const n = Number(fen)
  if (Number.isNaN(n))
    return '0.00'
  return (n / 100).toFixed(2)
}

/** 元 → 分（提交用），表单收集的元转后端 Long 分 */
export function yuanToFen(yuan: string | number): number {
  const n = Number(yuan)
  if (Number.isNaN(n))
    return 0
  return Math.round(n * 100)
}

/** 时间格式化：后端已按 yyyy-MM-dd HH:mm:ss 序列化，仅兜底空值 */
export function formatTime(t: string | null | undefined): string {
  return t || '-'
}

/** 通用枚举映射：根据 value 找 label */
export function enumLabel(map: Record<number, string>, value: number | null | undefined): string {
  if (value === null || value === undefined)
    return '-'
  return map[value] ?? String(value)
}

// ======================== 业务枚举字典 ========================

/**
 * 订单状态 0-13（25 §2.1 权威）
 * 注意：6a/9d 为子态，不在此枚举；后端 statusLabel 已回填中文
 */
export const ORDER_STATUS_MAP: Record<number, string> = {
  0: '待支付',
  1: '待接单',
  2: '已派单',
  3: '技师出发',
  4: '已到达',
  5: '服务中',
  6: '待用户确认',
  7: '已完成',
  8: '待分账',
  9: '售后中',
  10: '退款中',
  11: '已退款',
  12: '已取消',
  13: '已分账',
}

/** 技师入驻状态（07 therapist.status） */
export const THERAPIST_STATUS_MAP: Record<number, string> = {
  0: '待审核',
  1: '上岗',
  2: '休息',
  3: '下线',
  4: '冻结',
}

/** 技师在线状态（Redis 运行态） */
export const ONLINE_STATUS_MAP: Record<number, string> = {
  0: '离线',
  1: '空闲',
  2: '服务中',
  3: '忙碌',
}

/** 技师等级（therapist.level） */
export const THERAPIST_LEVEL_MAP: Record<number, string> = {
  1: '初级',
  2: '中级',
  3: '高级',
  4: '专家',
}

/** 附近技师等级（NearbyTherapistResp.level，派单视角） */
export const NEARBY_LEVEL_MAP: Record<number, string> = {
  1: '新人',
  2: '资深',
  3: '专家',
  4: '金牌',
}

/** 子账号角色（merchant_staff.role） */
export const STAFF_ROLE_MAP: Record<number, string> = {
  1: '店长',
  2: '前台',
  3: '财务',
}

/** 账号状态 */
export const USER_STATUS_MAP: Record<number, string> = {
  0: '禁用',
  1: '正常',
}

/** 服务项目状态（catalog.status） */
export const SERVICE_STATUS_MAP: Record<number, string> = {
  0: '已删除',
  1: '上架',
  2: '下架',
}

/** 商户类型 */
export const MERCHANT_TYPE_MAP: Record<number, string> = {
  1: '个体商户',
  2: '企业商户',
}

/** 商户状态（merchant.status） */
export const MERCHANT_STATUS_MAP: Record<number, string> = {
  0: '待审核',
  1: '正常',
  2: '冻结',
}

/** 结算状态 */
export const SETTLE_STATUS_MAP: Record<number, string> = {
  0: '待结算',
  1: '已结算',
}

/** 收支流水类型 */
export const ENTRY_TYPE_MAP: Record<number, string> = {
  1: '订单收入',
  2: '抽佣',
  3: '退款',
  4: '调整',
}

/** 履约轨迹事件类型（TrackPointResp.eventType） */
export const TRACK_EVENT_MAP: Record<number, string> = {
  0: '已接单',
  1: '出发',
  2: '到达',
  3: '开始',
  4: '结束',
  5: '异常',
  9: '报警',
}

/** 出行费类型 */
export const TRAVEL_FEE_TYPE_MAP: Record<number, string> = {
  0: '免',
  1: '按距离',
  2: '固定',
}