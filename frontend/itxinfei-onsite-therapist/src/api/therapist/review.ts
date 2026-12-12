import type { IPageResult, ITherapistReview } from './types'
import { http } from '@/utils/request'

/** 我的评价列表（分页，08 §3.8 GET /api/v1/therapist/reviews） */
export function getReviews(page = 1, pageSize = 20) {
  return http.get<IPageResult<ITherapistReview>>('/api/v1/therapist/reviews', { page, pageSize })
}
