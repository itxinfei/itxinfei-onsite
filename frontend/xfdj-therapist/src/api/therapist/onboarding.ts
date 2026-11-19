import type { IOnboardingStatus, IOnboardingSubmitReq, IOnboardingSubmitResp, IQualificationUploadReq, IQualificationUploadResp } from './types'
import { http } from '@/utils/request'

/** 入驻进度（08 §3.2 GET /api/v1/therapist/onboarding/status） */
export function getOnboardingStatus() {
  return http.get<IOnboardingStatus>('/api/v1/therapist/onboarding/status')
}

/** 资质上传（08 §3.2 POST /api/v1/therapist/onboarding/quality/{qualType}） */
export function uploadQualification(qualType: number, data: IQualificationUploadReq) {
  return http.post<IQualificationUploadResp>(`/api/v1/therapist/onboarding/quality/${qualType}`, data)
}

/** 入驻申请（08 §3.2 POST /api/v1/therapist/onboarding/submit） */
export function submitOnboarding(data: IOnboardingSubmitReq) {
  return http.post<IOnboardingSubmitResp>('/api/v1/therapist/onboarding/submit', data)
}
