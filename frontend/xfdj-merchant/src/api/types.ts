/** 统一响应体（08 §1.4 / 13 §6.3） */
export interface ApiResult<T> {
  code: number
  message: string
  data: T
  traceId?: string
  timestamp?: number
}

/** 分页入参（08 §1.5） */
export interface PageQuery {
  pageNum: number
  pageSize: number
}

/** 分页出参（08 §1.5） */
export interface PageResult<T> {
  total: number
  pageNum: number
  pageSize: number
  list: T[]
}
