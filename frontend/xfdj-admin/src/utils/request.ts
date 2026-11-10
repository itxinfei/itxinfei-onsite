// 全端唯一底层请求实例（13 §16.2 红线）：api/* 只准从这里 import，禁止在 api/ 内新建实例或写拦截器
import type { AxiosRequestConfig } from 'axios'
import type { ApiResult } from '@/api/types'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const TOKEN_KEY = 'xfdj_token'
// 24：用户未登录或 token 已失效（HTTP 401 与业务码并存，08 §1.4）
const UNAUTHORIZED_CODES = [20001]

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY)
}

function toLogin() {
  clearToken()
  const current = router.currentRoute.value
  if (current.path !== '/login')
    router.replace({ path: '/login', query: { redirect: current.fullPath } })
}

const instance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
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
      ElMessage.error(body.message || '请求失败')
      return Promise.reject(body)
    }
    // 展示文案一律取 message，不用 HTTP 状态码做业务判断（08 §1.4）
    return body.data as unknown as typeof response
  },
  (error) => {
    if (error.response?.status === 401)
      toLogin()
    ElMessage.error(error.response?.data?.message || error.message || '网络异常')
    return Promise.reject(error)
  },
)

// money 分制、Long ID 均为 String 出参，原样透传（10 §1）
const request = {
  get: <T>(url: string, params?: object, config?: AxiosRequestConfig) =>
    instance.get(url, { params, ...config }) as Promise<T>,
  post: <T>(url: string, data?: object, config?: AxiosRequestConfig) =>
    instance.post(url, data, config) as Promise<T>,
  put: <T>(url: string, data?: object, config?: AxiosRequestConfig) =>
    instance.put(url, data, config) as Promise<T>,
  delete: <T>(url: string, params?: object, config?: AxiosRequestConfig) =>
    instance.delete(url, { params, ...config }) as Promise<T>,
}

export default request
