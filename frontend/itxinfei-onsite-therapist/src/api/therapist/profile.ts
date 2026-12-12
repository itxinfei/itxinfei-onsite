import type { IProfileUpdateReq, IServiceBindReq, ITherapistProfile, ITherapistService } from './types'
import type { CustomRequestOptions } from '@/utils/http/types'
import { http } from '@/utils/request'

/** 我的资料（08 §3.8 GET /api/v1/therapist/profile） */
export function getProfile(options?: Partial<CustomRequestOptions>) {
  return http.get<ITherapistProfile>('/api/v1/therapist/profile', undefined, undefined, options)
}

/** 修改资料（仅简介 / 服务半径 / 专长标签，08 §3.8 PUT /api/v1/therapist/profile） */
export function updateProfile(data: IProfileUpdateReq) {
  return http.put<void>('/api/v1/therapist/profile', data)
}

/** 我的服务项目（08 §3.8 GET /api/v1/therapist/services） */
export function getServices(options?: Partial<CustomRequestOptions>) {
  return http.get<ITherapistService[]>('/api/v1/therapist/services', undefined, undefined, options)
}

/** 绑定服务项目（08 §3.8 POST /api/v1/therapist/services/bind） */
export function bindServices(data: IServiceBindReq) {
  return http.post<void>('/api/v1/therapist/services/bind', data)
}
