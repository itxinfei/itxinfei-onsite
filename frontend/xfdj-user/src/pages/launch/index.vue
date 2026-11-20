<script lang="ts" setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useTokenStore } from '@/stores/token'

defineOptions({ name: 'LaunchPage' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '心飞到家',
  },
})

/* ============================================================
 * 心飞到家 · 启动页
 * 1:1 复刻 docs/prototypes/c-launch.html（结构 / 文案 / 素材）
 * 交互：1.5s 后按 token 自动跳转（无 token → 登录页 / 有 token → 首页）
 * 注：自测时可用 ?preview=1 暂停自动跳转，便于静态比对。
 * ============================================================ */

const tokenStore = useTokenStore()

let jumpTimer: ReturnType<typeof setTimeout> | undefined

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

onLoad((options) => {
  // 原型脚注：启动页展示 1.5s 后自动跳转
  if (options?.preview === '1')
    return
  jumpTimer = setTimeout(() => {
    const url = tokenStore.hasLogin ? '/pages/index/index' : '/pages/login/index'
    uni.reLaunch({ url })
  }, 1500)
})
</script>

<template>
  <view class="app app--launch">
    <text class="visually-hidden">心飞到家</text>

    <view class="launch">
      <view class="launch__logo" aria-hidden="true">
        <svg class="icon" viewBox="0 0 24 24" fill="none">
          <path d="M12 3.5 19 7.5v9l-7 4-7-4v-9l7-4Z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" />
          <path d="M9 12.5 11 15l4-5" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
      </view>
      <text class="launch__name">心飞到家</text>
      <view class="launch__loading">
        <view class="launch__spinner" aria-hidden="true" />
        <text class="launch__tip">正在进入心飞到家…</text>
      </view>
      <text class="launch__foot">启动页展示 1.5s 后自动跳转（无 token → 登录页 / 有 token → 首页）</text>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · 启动页 · 口径来源 docs/prototypes/c-launch.html <style> 17-59 行 */

.launch {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--space-lg);
  padding: var(--space-xl) var(--space-md);
  min-height: 100dvh;
}

.launch__logo {
  display: grid;
  place-items: center;
  width: 96px;
  height: 96px;
  border-radius: var(--radius-lg);
  background: var(--color-accent-gradient);
  box-shadow: 0 12px 32px -10px oklch(55% 0.16 155 / 0.45);
}

.launch__logo .icon {
  width: 52px;
  height: 52px;
  color: var(--color-ink-inverse);
}

.launch__name {
  display: block;
  font-family: var(--font-display);
  font-size: var(--text-2xl);
  font-weight: 800;
  letter-spacing: 0.04em;
  color: var(--color-accent-ink);
}

.launch__loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-xs);
}

.launch__spinner {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: 2.5px solid var(--color-accent-mid);
  border-top-color: var(--color-accent);
  animation: launch-spin 800ms linear infinite;
}

@keyframes launch-spin {
  to {
    transform: rotate(360deg);
  }
}

.launch__tip {
  display: block;
  font-size: var(--text-xs);
  color: var(--color-muted);
  letter-spacing: 0.05em;
}

.launch__foot {
  display: block;
  margin-top: auto;
  font-size: var(--text-2xs);
  color: var(--color-muted);
  opacity: 0.7;
}

@media (prefers-reduced-motion: reduce) {
  .launch__spinner {
    animation-duration: 2s !important;
  }
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：品牌标识与名称加载即错峰浮现（仅一次，启动页的 hero 入场）。 */
@keyframes launch-in {
  from {
    opacity: 0;
    transform: translateY(var(--space-md)) scale(0.96);
  }

  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.launch__logo {
  animation: launch-in var(--dur-long) var(--ease-out) both;
}

.launch__name {
  animation: launch-in var(--dur-long) var(--ease-out) 90ms both;
}

@media (prefers-reduced-motion: reduce) {
  .launch__logo,
  .launch__name {
    animation: none;
  }
}
</style>
