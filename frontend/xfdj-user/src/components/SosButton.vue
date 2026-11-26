<script lang="ts" setup>
/**
 * 一键报警按钮（长按 3s 环形进度填充触发）—— 08 §5.28 C 端 sos-alert。
 *
 * 用途：pages/emergency（安全中心）与 pages/order/detail（订单详情常驻安全卡）共用，
 *       消除两页同构交互重复（13 §19.1/§19.2、AGENTS §10）；样式由父级既有类承载
 *       （紧急联系人页 .sos-btn / 订单详情 .btn--sos），组件只补长按进度层。
 * props：disabled 状态域外置灰（status∉[2,5]，口径 05 ⑰ / 09 §6.2.6）；
 *       holdMs 长按时长，默认 3000（01 §4.6 / 38 §2.2「长按 3s」）；
 *       toast 提示函数（默认 uni.showToast）。
 * emits：success（SosAlertResp，含 eventId/ticketNo/message）；fail（错误文案）。
 * 依赖令牌：tokens.css；无硬编码尺寸/色值。
 */
import { onBeforeUnmount, ref } from 'vue'
import { sosAlert } from '@/api/safety'
import type { ISosAlertResp } from '@/api/safety'
import { getGps } from '@/utils/safety'

defineOptions({ name: 'SosButton' })

const props = withDefaults(defineProps<{
  disabled?: boolean
  holdMs?: number
  toast?: (msg: string) => void
}>(), {
  disabled: false,
  holdMs: 3000,
  toast: undefined,
})

const emit = defineEmits<{
  (e: 'success', payload: ISosAlertResp): void
  (e: 'fail', message: string): void
}>()

const pressing = ref(false)
/** 0..1 长按进度，驱动 conic-gradient 环形填充 */
const progress = ref(0)

let ticker: ReturnType<typeof setInterval> | null = null
let startedAt = 0

function notify(msg: string) {
  if (props.toast)
    props.toast(msg)
  else
    uni.showToast({ title: msg, icon: 'none' })
}

function clearTicker() {
  if (ticker !== null) {
    clearInterval(ticker)
    ticker = null
  }
}

function cancelPress() {
  clearTicker()
  pressing.value = false
  progress.value = 0
}

function startPress() {
  if (props.disabled || pressing.value)
    return
  pressing.value = true
  progress.value = 0
  startedAt = Date.now()
  ticker = setInterval(() => {
    const p = (Date.now() - startedAt) / props.holdMs
    if (p >= 1) {
      cancelPress()
      void fire()
      return
    }
    progress.value = p
  }, 50)
}

async function fire() {
  try {
    // 证据包 GPS 可缺省：定位失败由后端回退最近轨迹点（08 §5.28 流程①）
    const resp = await sosAlert(await getGps())
    notify(resp.message)
    emit('success', resp)
  }
  catch (err: any) {
    const msg = err?.message || '一键报警失败，请稍后重试'
    notify(msg)
    emit('fail', msg)
  }
}

onBeforeUnmount(cancelPress)
</script>

<template>
  <view
    class="sos-btn"
    :class="{ 'is-disabled': disabled, 'is-pressing': pressing }"
    :style="{ '--press': progress }"
    aria-label="一键报警（长按 3 秒触发）"
    @touchstart="startPress"
    @touchend="cancelPress"
    @touchcancel="cancelPress"
    @mousedown="startPress"
    @mouseup="cancelPress"
    @mouseleave="cancelPress"
  >
    <view class="sos-btn__ring" aria-hidden="true" />
    <slot />
  </view>
</template>

<style lang="scss" scoped>
.sos-btn {
  position: relative;
  overflow: hidden;
}

.sos-btn.is-disabled {
  opacity: 0.5;
}

/* 长按环形进度：白色（--color-ink-inverse）填充层，避免新增色值 */
.sos-btn__ring {
  position: absolute;
  inset: 0;
  border-radius: inherit;
  background: conic-gradient(var(--color-ink-inverse) calc(var(--press) * 1turn), transparent 0);
  opacity: 0;
  pointer-events: none;
}

.sos-btn.is-pressing .sos-btn__ring {
  opacity: 0.35;
}
</style>
