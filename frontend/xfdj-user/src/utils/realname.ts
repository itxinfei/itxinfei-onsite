/**
 * 实名认证判定口径（O-121，2026-11-27 第 222 批裁决）。
 *
 * M1 已实名 = `realName` 非空：
 * - 后端二要素接口（08 §2.1 `POST /user/auth/real-name`）只落 `user.real_name` / `id_card_no`，
 *   不写 `face_verify`；
 * - `user.face_verify` 语义为「人脸核身:0未/1已」（07），保留给 M2 真实通道补强，
 *   C 端判定不得依赖它（否则二要素通过后页面仍显示未认证）。
 */

/** 资料出参中的实名字段（对齐 08 §2.9 `GET /user/profile`） */
export interface IRealNameSource {
  realName?: string | null
}

/** 是否已完成实名认证（M1 二要素口径） */
export function isRealNameVerified(info: IRealNameSource | undefined | null): boolean {
  return !!info?.realName
}
