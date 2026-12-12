import type { CustomRequestOptions } from '@/utils/http/types'
import { httpUpload } from '@/utils/request'

/**
 * 公共域接口（08 §6 common）
 *
 * 现有契约：§6.2 文件上传（image/video）、§6.3 字典公开、§6.4 逆地理编码。
 * 本文件只封装已消费方需要的接口，未接线的能力（video/dict/regeo）等页面有承载再加。
 */

/** 上传响应（08 §6.2；后端 `UploadResp.url`） */
export interface IUploadResp {
  /** 访问 URL（M1：`/files/{yyyyMM}/{uuid}.{ext}` 本地静态路径，M2 切 CDN/MinIO） */
  url: string
}

/**
 * 图片上传（08 §6.2 `POST /api/v1/common/upload/image`，需登录态）。
 *
 * 实现：后端 `itxinfei-onsite-catalog` `CommonUploadController#uploadImage` + `LocalFileStorage`
 * （M1 本地磁盘落盘，M2 换 MinIO/CDN，出参口径不变）。
 * 限制：jpg / jpeg / png / webp / gif，单张 ≤5MB（后端技术限制，见 Controller）；
 * 个人信息页按 30 §9.1.1 收紧到 ≤2MB 并走 `sizeType: ['compressed']`。
 */
export function uploadImage(filePath: string, options?: Partial<CustomRequestOptions>) {
  return httpUpload<IUploadResp>('/api/v1/common/upload/image', filePath, options)
}
