// 公共格式化工具：金额分制 ↔ 元、时间、通用字典映射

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

/** 订单状态 0-13（25 §2） */
export const ORDER_STATUS_MAP: Record<number, string> = {
  0: '待支付', 1: '待接单', 2: '待出发', 3: '待到达', 4: '待服务',
  5: '服务中', 6: '已完成', 7: '已取消', 8: '已退款', 9: '退款审核中',
  10: '退款通过', 11: '退款拒绝', 12: '已结算', 13: '已关闭',
}

/** 退款状态（07 review_complaint / refund 关联） */
export const REFUND_STATUS_MAP: Record<number, string> = {
  7: '已取消', 9: '退款审核中', 10: '退款通过', 11: '退款拒绝',
}

/** 支付状态 */
export const PAY_STATUS_MAP: Record<number, string> = {
  0: '待支付', 1: '已支付', 2: '已关闭', 3: '已退款',
}

/** 支付方式 */
export const PAY_TYPE_MAP: Record<number, string> = {
  1: '微信', 2: '支付宝', 3: '余额',
}

/** 工单状态 90-95（25 §8） */
export const TICKET_STATUS_MAP: Record<number, string> = {
  90: '待受理', 91: '处理中', 92: '举证中', 93: '已裁决', 94: '已执行', 95: '已关闭',
}

/** 工单裁决类型 1-7 */
export const RESOLUTION_TYPE_MAP: Record<number, string> = {
  1: '退款', 2: '赔付', 3: '道歉', 4: '解释', 5: '处罚', 6: '无需', 7: '撤诉',
}

/** 投诉状态 1-3 */
export const COMPLAINT_STATUS_MAP: Record<number, string> = {
  1: '处理中', 2: '已处理', 3: '已关闭',
}

/** 账号状态 */
export const USER_STATUS_MAP: Record<number, string> = {
  0: '禁用', 1: '正常',
}

/** 操作方类型 */
export const OPERATOR_TYPE_MAP: Record<number, string> = {
  1: '用户', 2: '商户', 3: '技师', 4: '运营', 5: '系统',
}