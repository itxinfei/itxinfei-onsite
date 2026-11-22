/** 通用分页返回体（08 §1.5 PageResult） */
export interface IPageResult<T> {
  total: number
  pageNum: number
  pageSize: number
  list: T[]
}

/** 通用分页请求参数 */
export interface IPageQuery {
  pageNum?: number
  pageSize?: number
}
