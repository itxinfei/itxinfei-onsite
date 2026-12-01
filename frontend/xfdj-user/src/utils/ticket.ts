/**
 * C 端工单六态（25 §8.1）展示口径。
 *
 * 用途：①状态值 → 中文标签；②由工单状态与可得时间构造六态进度节点
 *       （90 投诉提交 / 91 客服受理 / 92 双方举证 / 93 运营裁决 / 94 执行中 / 95 已关闭）。
 * 边界：M1 后端无 ticket_log（时间线），中间节点时间不可得——只做「已完成/当前」状态推导，
 *       时间仅取 `createdAt`（90）与 `closedAt`（95），其余留空，不编造处理时间（M2 补表后回填）。
 * 依赖：25 §8.1 为标签唯一权威；原型 c-complaint.html `.progress-track` 为形态来源。
 */

/** 工单六态（25 §8.1） */
export const TICKET_STATUS_LABEL: Record<number, string> = {
  90: '投诉提交',
  91: '客服受理',
  92: '双方举证',
  93: '运营裁决',
  94: '执行中',
  95: '已关闭',
}

/** 六态顺序（进度条节点顺序固定 90→95） */
export const TICKET_STATUS_ORDER = [90, 91, 92, 93, 94, 95] as const

/**
 * 裁决结果类型字典（07 ticket.resolution_type / TicketJudgeReq 口径）：
 * 1=退款 2=赔付 3=道歉 4=解释 5=处罚 6=无需 7=撤诉。
 */
export const TICKET_RESOLUTION_MAP: Record<number, string> = {
  1: '退款',
  2: '赔付',
  3: '道歉',
  4: '解释',
  5: '处罚',
  6: '无需',
  7: '撤诉',
}

/** 进度节点状态 */
export type TicketStepState = 'done' | 'now' | 'pending'

export interface TicketStep {
  state: TicketStepState
  label: string
  /** 节点时间文案；不可得时为空串（不编造） */
  time: string
}

/** 统一两位月-日 时:分 展示（与原型 progress 节点一致） */
function fmt(value?: string | null): string {
  if (!value)
    return ''
  // 后端序列化为 yyyy-MM-dd HH:mm:ss，取 MM-DD HH:mm
  const m = value.match(/^\d{4}-(\d{2}-\d{2}) (\d{2}:\d{2})/)
  return m ? `${m[1]} ${m[2]}` : ''
}

/**
 * 构造六态进度节点。
 * @param status   当前状态值（90-95）
 * @param createdAt 工单创建时间（90 节点时间）
 * @param closedAt  关闭时间（95 节点时间；未关闭为空）
 */
export function buildTicketSteps(
  status: number,
  createdAt?: string | null,
  closedAt?: string | null,
): TicketStep[] {
  const current = TICKET_STATUS_ORDER.includes(status as typeof TICKET_STATUS_ORDER[number])
    ? status
    : 90
  /** 95 为终态（25 §8.1）：已关闭时六个节点全部视为完成，不留「进行中」节点 */
  const isClosed = current === 95
  return TICKET_STATUS_ORDER.map((code) => {
    let state: TicketStepState = 'pending'
    if (code < current || (code === current && isClosed))
      state = 'done'
    else if (code === current)
      state = 'now'
    let time = ''
    if (code === 90 && state !== 'pending')
      time = fmt(createdAt)
    if (code === 95 && state === 'done')
      time = fmt(closedAt)
    return { state, label: TICKET_STATUS_LABEL[code], time }
  })
}
