import type { IAuthLoginRes, IUserInfoRes } from './types/login'
import { http } from '@/utils/request'

/**
 * 手机号+验证码登录表单（对齐后端 MobileLoginReq）
 */
export interface ILoginForm {
  mobile: string
  code: string
}

/**
 * 发送短信验证码（08 §2.1 POST /api/v1/user/auth/sms-send）
 * M1 Mock：验证码存 Redis、日志模拟发送
 */
export function smsSend(mobile: string) {
  return http.post<void>('/api/v1/user/auth/sms-send', { mobile })
}

/**
 * 手机号+验证码登录（08 §2.1 POST /api/v1/user/auth/mobile-login）
 */
export function login(loginForm: ILoginForm) {
  return http.post<IAuthLoginRes>('/api/v1/user/auth/mobile-login', loginForm)
}

/**
 * 退出登录（08 §2.1 POST /api/v1/user/auth/logout，需登录态）
 */
export function logout() {
  return http.post<void>('/api/v1/user/auth/logout')
}

/**
 * 获取个人资料（08 §2.9 GET /api/v1/user/profile，需登录态）
 */
export function getUserInfo() {
  return http.get<IUserInfoRes>('/api/v1/user/profile')
}

/**
 * 修改个人资料（08 §2.9 PUT /api/v1/user/profile，需登录态）
 * 仅昵称/头像/性别三个字段；手机号与实名信息不经此接口变更（走 PIPL 更正权）
 */
export function updateProfile(data: { nickname?: string, avatar?: string, gender?: number }) {
  return http.put<void>('/api/v1/user/profile', data)
}

/**
 * 刷新 token（M1 单 token 模式不支持，保留签名兼容 token store）
 */
export function refreshToken(_refreshToken: string) {
  return Promise.reject(new Error('单 token 模式不支持刷新 token'))
}

/**
 * 获取微信登录凭证
 */
export function getWxCode() {
  return new Promise<UniApp.LoginRes>((resolve, reject) => {
    uni.login({
      provider: 'weixin',
      success: res => resolve(res),
      fail: err => reject(new Error(err)),
    })
  })
}

/**
 * 微信小程序一键登录（08 §2.1 POST /api/v1/user/auth/mini-login）
 * M1 Mock：后端模拟微信登录
 */
export function wxLogin(data: { code: string }) {
  return http.post<IAuthLoginRes>('/api/v1/user/auth/mini-login', data)
}
