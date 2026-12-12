<script lang="ts" setup>
/**
 * 下单页「服务承诺」卡：固定承诺行（常亮勾选）+ 可勾选协议行。
 * props：agreed 协议是否已勾选。
 * emits：toggle() —— 点协议行翻转勾选。
 * 依赖令牌：全局 .check-line / .promise-row（见 app-shell.scss），本卡不新增外观。
 */
defineOptions({ name: 'PromiseCard' })

defineProps<{ agreed: boolean }>()

const emit = defineEmits<{ (e: 'toggle'): void }>()
</script>

<template>
  <section class="section section--panel">
    <text class="section__title">服务承诺</text>
    <view class="promise-row check-line is-on">
      <view class="check-line__box">
        <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
      </view>
      <text>爽约包退 · 个人信息加密 · 出行轨迹追踪</text>
    </view>
    <view
      class="promise-row check-line"
      :class="{ 'is-on': agreed }"
      @tap="emit('toggle')"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      <view class="check-line__box">
        <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
      </view>
      <text>我已阅读并同意《用户服务协议》《隐私政策》</text>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.promise-row.check-line {
  transition:
    transform var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.97);
  }

  @media (hover: hover) {
    &:hover {
      background-color: var(--color-paper-2);
    }
  }
}
</style>
