import type { CustomRequestOptions } from '@/utils/http/types'
import { http } from '@/utils/request'

/** 提交评价请求（ReviewSubmitReq，08 §2.8） */
export interface IReviewSubmitReq {
  orderId: string // 雪花ID，String 传输避免 JS 精度丢失（后端 Long）
  overallRating: number // 1-5
  skillRating?: number
  serviceRating?: number
  punctualRating?: number
  content?: string
  images?: string[]
  tags?: string[]
  isAnonymous?: boolean
}

/**
 * 追评请求（ReviewReplyReq，08 §2.8 POST /user/review/{id}/reply）。
 * 字段名 `content` 与后端 DTO 一致（原签名误写为 reply，会导致后端 @NotBlank 校验失败）。
 */
export interface IReviewReplyReq {
  /** 补充说明内容（30 §8.4.2 ≤200 字；后端 @NotBlank @Size(max=1024)） */
  content: string
}

/** 我的评价列表项（ReviewListResp，08 §2.8） */
export interface IReviewListItem {
  reviewId: string
  orderId: string
  therapistId: string
  therapistName: string
  overallRating: number
  skillRating: number | null
  serviceRating: number | null
  punctualRating: number | null
  content: string | null
  images: string[] | null
  tags: string[] | null
  isAnonymous: boolean
  reply: string | null
  createdAt: string
}

/** 提交评价（08 §2.8 POST /api/v1/user/review/submit） */
export function submitReview(data: IReviewSubmitReq) {
  return http.post<string>('/api/v1/user/review/submit', data)
}

/** 我的评价列表（08 §2.8 GET /api/v1/user/review/list） */
export function getMyReviews(options?: Partial<CustomRequestOptions>) {
  return http.get<IReviewListItem[]>('/api/v1/user/review/list', undefined, undefined, options)
}

/** 追评（08 §2.8 POST /api/v1/user/review/{id}/reply） */
export function replyReview(id: string, data: IReviewReplyReq) {
  return http.post<string>(`/api/v1/user/review/${id}/reply`, data)
}
