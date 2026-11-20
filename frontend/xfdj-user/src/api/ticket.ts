import { http } from '@/utils/request'

/**
 * C 端客服工单（08 §5.27 / 14 sys_dict ticket_type·ticket_priority）
 * 投诉自动关联当前订单号；IM 会话自动创建（IM 通道 M1 为 STUB）。
 */

/** 工单列表项（TicketListResp） */
export interface ITicketListItem {
  ticketNo: string
  /** 1投诉 2退款 3紧急 4咨询 5建议（14 ticket_type） */
  ticketType: number
  /** 0 P0紧急 1 P1严重 2 P2一般 3 P3轻微（14 ticket_priority） */
  priority: number
  status: number
  statusLabel: string
  title: string
  createdAt: string
}

/** 工单详情（TicketDetailResp） */
export interface ITicketDetailResp {
  ticketNo: string
  ticketType: number
  ticketTypeLabel: string
  priority: number
  priorityLabel: string
  status: number
  statusLabel: string
  orderNo: string | null
  title: string
  description: string
  assignedAgentId: number | null
  resolutionType: number | null
  resolutionNote: string | null
  createdAt: string
  closedAt: string | null
}

export interface ITicketCreateReq {
  ticketType: number
  title: string
  description: string
  orderNo?: string
  priority?: number
}

/** 工单类型字典（14 ticket_type） */
export const TICKET_TYPE_MAP: Record<number, string> = {
  1: '投诉工单',
  2: '退款工单',
  3: '紧急工单',
  4: '咨询工单',
  5: '建议工单',
}

/** 工单优先级字典（14 ticket_priority） */
export const TICKET_PRIORITY_MAP: Record<number, string> = {
  0: 'P0 紧急',
  1: 'P1 严重',
  2: 'P2 一般',
  3: 'P3 轻微',
}

/** 我的工单（08 §5.27 GET /api/v1/customer/cs/tickets） */
export function getMyTickets(params?: { status?: number }) {
  return http.get<ITicketListItem[]>('/api/v1/customer/cs/tickets', params)
}

/** 创建工单（08 §5.27 POST /api/v1/customer/cs/tickets） */
export function createTicket(data: ITicketCreateReq) {
  return http.post<string>('/api/v1/customer/cs/tickets', data)
}

/** 工单详情（08 §5.27 GET /api/v1/customer/cs/tickets/{ticketNo}） */
export function getTicketDetail(ticketNo: string) {
  return http.get<ITicketDetailResp>(`/api/v1/customer/cs/tickets/${ticketNo}`)
}
