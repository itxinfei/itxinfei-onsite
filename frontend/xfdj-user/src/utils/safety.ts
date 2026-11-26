import type { ISafetyGps } from '@/api/safety'

/**
 * 安全中心端侧工具（08 §5.28 C 端 sos-alert 族）。
 *
 * GPS 为可选入参：取不到定位时返回空对象，由后端回退最近轨迹点
 * （SafetyServiceImpl：longitude/latitude 缺省 → order_track 5min 窗口最后一点）。
 */
export async function getGps(): Promise<ISafetyGps> {
  try {
    const res = await uni.getLocation({ type: 'gcj02' })
    return { longitude: res.longitude, latitude: res.latitude }
  }
  catch {
    return {}
  }
}

/** 统一错误文案提取（http 层 HttpError / 业务拒绝均为 Error 子类） */
export function errorMessage(err: unknown, fallback: string): string {
  if (err && typeof err === 'object' && 'message' in err && typeof (err as any).message === 'string')
    return (err as any).message
  return fallback
}
