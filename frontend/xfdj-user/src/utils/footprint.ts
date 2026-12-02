/**
 * 浏览足迹工具（G4 · 08 §2.9 · 30 §10）。
 *
 * 口径来源：
 * - 存储与字段以 05 第 62 批 O-61 裁决为准（数据库持久化，非 30 §10 早期 Redis ZSET 表述）；
 * - 来源枚举 1=搜索 / 2=运营位 / 3=分享 / 4=复购（07 user_footprint.source / 08 §2.9 FootprintReportReq）。
 */

/** 足迹来源标签（展示口径，30 §10「来源标识」） */
export const FOOTPRINT_SOURCE_LABEL: Record<number, string> = {
  1: '搜索',
  2: '运营位',
  3: '分享',
  4: '复购',
}

/**
 * 归一化路由透传的足迹来源。
 *
 * 只接受枚举内的整数（1-4）；缺失或越界一律返回 null——调用方据此不上报，
 * 不替未知入口编造来源（无法归入 4 类枚举的入口宁可不记，也不失真）。
 */
export function normalizeFootprintSource(value?: string | number | null): 1 | 2 | 3 | 4 | null {
  if (value == null || value === '')
    return null
  const n = typeof value === 'number' ? value : Number(value)
  if (!Number.isInteger(n) || n < 1 || n > 4)
    return null
  return n as 1 | 2 | 3 | 4
}
