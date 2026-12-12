import type { IFaceVerifyReq, IFaceVerifyResp, IMiniLoginReq, ITherapistLoginReq, ITherapistLoginResp } from './types'
import { http } from '@/utils/request'

/** 发送短信验证码（08 §3.1 POST /api/v1/therapist/auth/sms-send） */
export function sendSms(mobile: string) {
  return http.post<void>('/api/v1/therapist/auth/sms-send', { mobile })
}

/** 手机号 + 验证码登录（08 §3.1 POST /api/v1/therapist/auth/login） */
export function therapistLogin(data: ITherapistLoginReq) {
  return http.post<ITherapistLoginResp>('/api/v1/therapist/auth/login', data)
}

/** 小程序微信一键登录（08 §3.1 POST /api/v1/therapist/auth/mini-login，M1 Mock） */
export function therapistMiniLogin(data: IMiniLoginReq) {
  return http.post<ITherapistLoginResp>('/api/v1/therapist/auth/mini-login', data)
}

/** 人脸核身（08 §3.1 POST /api/v1/therapist/auth/face-verify，M1 Mock 二要素） */
export function faceVerify(data: IFaceVerifyReq) {
  return http.post<IFaceVerifyResp>('/api/v1/therapist/auth/face-verify', data)
}
