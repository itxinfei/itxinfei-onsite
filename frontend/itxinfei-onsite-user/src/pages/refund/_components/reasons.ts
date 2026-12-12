/**
 * 退款原因 9 条（07/14 `sys_dict.refund_reason` id90-98；原型 `docs/prototypes/c-refund.html` `.reason-grid`）。
 *
 * 单一来源：`refund-reasons.vue` 渲染 chip、`pages/refund/index.vue` 拼提交用的 reason 文本，
 * 两处都从这里取，避免文案/顺序漂移。
 */
export interface IRefundReason {
  /** chip 文案（同时作为提交 reason 的主体） */
  label: string
  /** 选中后的轻提示文案（含字典编号，便于对账） */
  tip: string
  /** 「其他」需要用户补充文字说明 */
  needText?: boolean
}

export const REFUND_REASONS: IRefundReason[] = [
  { label: '服务时长不足', tip: '退款原因单选：服务时长不足（14 sys_dict.refund_reason id90）' },
  { label: '技师未按约定时间到达', tip: '退款原因单选：技师未按约定时间到达（id91）' },
  { label: '技师服务态度差', tip: '退款原因单选：技师服务态度差（id92）' },
  { label: '服务效果不满意', tip: '退款原因单选：服务效果不满意（id93）' },
  { label: '技师推销/过度营销', tip: '退款原因单选：技师推销/过度营销（id94）' },
  { label: '技师多收费', tip: '退款原因单选：技师多收费（id95）' },
  { label: '技师人身/财产安全隐患', tip: '退款原因单选：技师人身/财产安全隐患（id96）' },
  { label: '更换技师', tip: '退款原因单选：更换技师（id97）' },
  { label: '其他（文字说明）', tip: '退款原因单选：其他（文字说明，id98）', needText: true },
]
