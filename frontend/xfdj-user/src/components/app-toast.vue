<script lang="ts" setup>
/**
 * 轻提示 toast —— 全端唯一来源（原型各页共用的一套）。
 *
 * 样式来自全局 style/app-shell.scss 的 .toast / .toast.is-on（不写页面私有样式）。
 * 用法：
 *   <app-toast ref="toastRef" />
 *   const toastRef = ref<{ show: (text: string) => void } | null>(null)
 *   toastRef.value?.show('提示文案')
 */
import { ref } from 'vue'

defineOptions({ name: 'AppToast' })

const visible = ref(false)
const text = ref('')
let timer: ReturnType<typeof setTimeout> | undefined

function show(msg: string) {
  text.value = msg
  visible.value = true
  if (timer)
    clearTimeout(timer)
  timer = setTimeout(() => {
    visible.value = false
  }, 1900)
}

defineExpose({ show })
</script>

<template>
  <view class="toast" :class="{ 'is-on': visible }" role="alert" aria-live="assertive">
    {{ text }}
  </view>
</template>
