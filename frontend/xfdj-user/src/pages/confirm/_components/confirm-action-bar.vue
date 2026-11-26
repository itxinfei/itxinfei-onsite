<script lang="ts" setup>
/**
 * 验收页底部双签栏：主按钮（确认服务开始 / 确认服务结束 / 验收完成，置灰不触发）+ 投诉次按钮。
 * props：mainText 主按钮文案；disabled 是否置灰。
 * emits：main() 主操作；complaint() 去投诉。
 * 依赖令牌：全局 .btn / .btn--primary / .btn--ghost（controls.scss）。
 */
defineOptions({ name: 'ConfirmActionBar' })

defineProps<{
  mainText: string
  disabled: boolean
}>()

const emit = defineEmits<{
  (e: 'main'): void
  (e: 'complaint'): void
}>()
</script>

<template>
  <view class="action-bar">
    <view
      class="btn btn--primary"
      :aria-disabled="disabled"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="emit('main')"
    >
      {{ mainText }}
    </view>
    <view
      class="btn btn--ghost"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="emit('complaint')"
    >
      我不满意，我要投诉
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 交互口径（hover/active/focus/过渡）已上收 controls.scss，本组件只保留主按钮按压阴影 */
.btn--primary:active {
  box-shadow: var(--shadow-btn-press);
}
</style>
