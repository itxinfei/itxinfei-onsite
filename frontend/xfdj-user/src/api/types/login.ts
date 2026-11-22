// 认证模式类型
export type AuthMode = 'single' | 'double'

// 单Token响应类型（对齐后端 LoginResp：Sa-Token 单 token）
export interface ISingleTokenRes {
  token: string
  expiresIn: number // 有效期(秒)
  isNewUser?: boolean // 是否新注册用户
  userId?: string // 用户 ID（雪花，出参 String）
}

// 双Token响应类型（M1 不启用，保留类型兼容脚手架）
export interface IDoubleTokenRes {
  accessToken: string
  refreshToken: string
  accessExpiresIn: number
  refreshExpiresIn: number
}

/** 登录返回的信息，其实就是 token 信息 */
export type IAuthLoginRes = ISingleTokenRes | IDoubleTokenRes

/**
 * 用户信息（对齐后端 UserProfileResp：08 §2.9 GET /api/v1/user/profile）
 */
export type UserRole = string

export interface IUserInfoRes {
  id: string // 雪花 ID，后端出参 String
  mobile: string // 脱敏手机号
  nickname: string
  avatar?: string
  gender?: number // 0未知 1男 2女
  realName?: string
  faceVerify?: number // 0未认证 1已认证
  registerCityId?: number
  firstLoginAt?: string
  lastLoginAt?: string
  [key: string]: any // 允许其他扩展字段
}

// 认证存储数据结构
export interface AuthStorage {
  mode: AuthMode
  tokens: ISingleTokenRes | IDoubleTokenRes
  userInfo?: IUserInfoRes
  loginTime: number
}

/**
 * 上传成功的信息
 */
export interface IUploadSuccessInfo {
  fileId: number
  originalName: string
  fileName: string
  storagePath: string
  fileHash: string
  fileType: string
  fileBusinessType: string
  fileSize: number
}

/**
 * 判断是否为单Token响应
 */
export function isSingleTokenRes(tokenRes: IAuthLoginRes): tokenRes is ISingleTokenRes {
  return 'token' in tokenRes && !('refreshToken' in tokenRes)
}

/**
 * 判断是否为双Token响应
 */
export function isDoubleTokenRes(tokenRes: IAuthLoginRes): tokenRes is IDoubleTokenRes {
  return 'accessToken' in tokenRes && 'refreshToken' in tokenRes
}
