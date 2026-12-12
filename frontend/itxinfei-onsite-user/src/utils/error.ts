/**
 * 统一错误文案提取。
 *
 * http 层（utils/request）抛出的 HttpError / 业务拒绝均为 Error 子类，
 * 直接取 message 展示；非 Error 或缺失时回落调用方兜底文案。
 */
export function errorMessage(err: unknown, fallback: string): string {
  if (err && typeof err === 'object' && 'message' in err && typeof (err as any).message === 'string')
    return (err as any).message
  return fallback
}
