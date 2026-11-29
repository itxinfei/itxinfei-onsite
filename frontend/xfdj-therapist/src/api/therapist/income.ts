import type { IIncomeEntry, IIncomeSummary, IPageResult } from './types'
import type { CustomRequestOptions } from '@/utils/http/types'
import { http } from '@/utils/request'

/** 收入概览（08 §3.7 GET /api/v1/therapist/income/summary） */
export function getIncomeSummary(options?: Partial<CustomRequestOptions>) {
  return http.get<IIncomeSummary>('/api/v1/therapist/income/summary', undefined, undefined, options)
}

/** 收支明细流水（分页，08 §3.7 GET /api/v1/therapist/income/entries） */
export function getIncomeEntries(page = 1, pageSize = 20, options?: Partial<CustomRequestOptions>) {
  return http.get<IPageResult<IIncomeEntry>>('/api/v1/therapist/income/entries', { page, pageSize }, undefined, options)
}
