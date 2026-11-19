import type { IIncomeEntry, IIncomeSummary, IPageResult } from './types'
import { http } from '@/utils/request'

/** 收入概览（08 §3.7 GET /api/v1/therapist/income/summary） */
export function getIncomeSummary() {
  return http.get<IIncomeSummary>('/api/v1/therapist/income/summary')
}

/** 收支明细流水（分页，08 §3.7 GET /api/v1/therapist/income/entries） */
export function getIncomeEntries(page = 1, pageSize = 20) {
  return http.get<IPageResult<IIncomeEntry>>('/api/v1/therapist/income/entries', { page, pageSize })
}
