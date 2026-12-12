// 全端唯一底层请求实例（13 §16.2 红线）：api/* 只准从这里 import，禁止在 api/ 内新建实例或写拦截器
import type { AxiosRequestConfig } from 'axios'
import type { ApiResult } from '@/api/types'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const TOKEN_KEY = 'itxinfei-onsite_token'
const TOKEN_EXPIRE_KEY = 'itxinfei-onsite_token_expire'
// 修改点：localStorage 存 token 必须带过期时间（个人强制规范 §二/§六），兜底 TTL 24h；
// 服务端 Sa-Token 仍有自身有效期，客户端过期仅为兜底，请求 401 触发 toLogin 仍有效。
const TOKEN_TTL_MS = 24 * 60 * 60 * 1000
// 24：用户未登录或 token 已失效（HTTP 401 与业务码并存，08 §1.4）
const UNAUTHORIZED_CODES = [20001]

export function getToken() {
  const token = localStorage.getItem(TOKEN_KEY)
  if (!token)
    return null
  const expireAt = Number(localStorage.getItem(TOKEN_EXPIRE_KEY))
  if (!expireAt || Date.now() >= expireAt) {
    clearToken()
    return null
  }
  return token
}

export function setToken(token: string) {
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(TOKEN_EXPIRE_KEY, String(Date.now() + TOKEN_TTL_MS))
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(TOKEN_EXPIRE_KEY)
}

function toLogin() {
  clearToken()
  const current = router.currentRoute.value
  if (current.path !== '/login')
    router.replace({ path: '/login', query: { redirect: current.fullPath } })
}

export interface AdminRequestConfig extends AxiosRequestConfig {
  hideErrorToast?: boolean
}

const instance = axios.create({
  // 接口路径统一自带 /api/v1 前缀（src/api/*.ts），baseURL 置空避免拼出 /api/api/v1（O-102）
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 60000,
})

instance.interceptors.request.use((config) => {
  const token = getToken()
  if (token)
    config.headers.Authorization = `Bearer ${token}`
  return config
})

instance.interceptors.response.use(
  (response) => {
    const body = response.data as ApiResult<unknown>
    if (body.code !== 0) {
      if (UNAUTHORIZED_CODES.includes(body.code))
        toLogin()
      if (!(response.config as AdminRequestConfig).hideErrorToast)
        ElMessage.error(body.message || '请求失败')
      return Promise.reject(body)
    }
    // 展示文案一律取 message，不用 HTTP 状态码做业务判断（08 §1.4）
    return body.data as unknown as typeof response
  },
  (error) => {
    if (error.response?.status === 401)
      toLogin()
    if (!(error.config as AdminRequestConfig | undefined)?.hideErrorToast)
      ElMessage.error(error.response?.data?.message || error.message || '网络异常')
    return Promise.reject(error)
  },
)

// money 分制、Long ID 均为 String 出参，原样透传（10 §1）
const request = {
  get: <T>(url: string, params?: object, config?: AdminRequestConfig) =>
    instance.get(url, { params, ...config }) as Promise<T>,
  post: <T>(url: string, data?: object, config?: AdminRequestConfig) =>
    instance.post(url, data, config) as Promise<T>,
  put: <T>(url: string, data?: object, config?: AdminRequestConfig) =>
    instance.put(url, data, config) as Promise<T>,
  delete: <T>(url: string, params?: object, config?: AdminRequestConfig) =>
    instance.delete(url, { params, ...config }) as Promise<T>,
}

export default request
