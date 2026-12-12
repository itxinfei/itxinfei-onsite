import type { Ref } from 'vue'
import { computed, ref } from 'vue'
import { onHide, onUnload } from '@dcloudio/uni-app'
import { reportLocation } from '@/api/therapist/location'

function getLocation(): Promise<{ longitude: number, latitude: number }> {
  return new Promise((resolve, reject) => {
    uni.getLocation({
      type: 'gcj02',
      success: res => resolve({ longitude: res.longitude, latitude: res.latitude }),
      fail: err => reject(err),
    })
  })
}

export function useLocationReport(online: Ref<boolean>) {
  const active = ref(false)
  const lastLocAt = ref<number | null>(null)
  const locationReporting = ref(false)
  const locationError = ref<string | null>(null)
  let timer: ReturnType<typeof setInterval> | null = null
  let generation = 0
  let reportId = 0

  const locText = computed(() => {
    if (!online.value)
      return '上线后自动上报位置'
    if (locationError.value)
      return locationError.value
    if (locationReporting.value && !lastLocAt.value)
      return '位置上报中…'
    return lastLocAt.value ? '位置已上报 · 每 30s 更新' : '等待位置上报'
  })

  async function reportOnce() {
    if (!active.value || !online.value || locationReporting.value)
      return
    const currentGeneration = generation
    const currentReportId = ++reportId
    locationReporting.value = true
    try {
      const loc = await getLocation()
      if (currentGeneration !== generation || !active.value || !online.value)
        return
      await reportLocation({ longitude: loc.longitude, latitude: loc.latitude })
      if (currentGeneration !== generation || !active.value || !online.value)
        return
      lastLocAt.value = Date.now()
      locationError.value = null
    }
    catch (error) {
      if (currentGeneration !== generation || !active.value || !online.value)
        return
      const message = (error as { errMsg?: string })?.errMsg || ''
      if (/auth|permission|deny|geolocation/i.test(message)) {
        locationError.value = '定位权限未开启，请重试或前往设置'
      }
      else if (/map provider|coordinate system|not configured|not supported/i.test(message)) {
        locationError.value = '定位服务暂不可用，请稍后重试'
      }
      else {
        locationError.value = '位置上报失败，请检查网络后重试'
      }
    }
    finally {
      if (currentReportId === reportId)
        locationReporting.value = false
    }
  }

  function stop() {
    generation += 1
    locationReporting.value = false
    locationError.value = null
    lastLocAt.value = null
    if (timer) {
      clearInterval(timer)
      timer = null
    }
  }

  function start() {
    if (timer)
      return
    void reportOnce()
    timer = setInterval(reportOnce, 30_000)
  }

  function sync() {
    if (active.value && online.value)
      start()
    else
      stop()
  }

  function activate() {
    active.value = true
  }

  function deactivate() {
    active.value = false
    stop()
  }

  function openLocationSettings() {
    uni.openSetting({
      success: () => {
        locationError.value = null
        void reportOnce()
      },
      fail: () => {
        uni.showToast({ icon: 'none', title: '请在系统设置中开启定位权限' })
      },
    })
  }

  onHide(deactivate)
  onUnload(deactivate)

  return { locText, locationError, reportOnce, openLocationSettings, activate, sync }
}
