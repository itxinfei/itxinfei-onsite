<script lang="ts" setup>
/**
 * 首页预约弹层 · 提交成功态（原型 c-home.html `.sheet__done`）。
 *
 * props: time —— 上门时间、dealName —— 项目名、dur —— 分钟数、sum —— 合计金额
 * emits: close —— 点「完成」（由 booking-sheet 统一走关闭出口）
 * 依赖：共享 `.btn` / `.btn--primary` / `.h3`；`.sheet__done*` 为组件私有。
 */
defineOptions({ name: 'BookingDone' })

defineProps<{
  time: string
  dealName: string
  dur: number
  sum: number
}>()
const emit = defineEmits<{ close: [] }>()
</script>

<template>
  <view class="sheet__done">
    <view class="sheet__tick">
      <image src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" class="tick-icon" />
    </view>
    <text class="h3">预约已提交</text>
    <view class="p">
      <text>技师 </text>
      <text class="b">张小芳</text>
      <text> 已接单，{{ time }} 上门提供 </text>
      <text class="b">{{ dealName }} {{ dur }} 分钟</text>
      <text> 合计 ¥{{ sum }}，下单预付</text>
    </view>
    <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="emit('close')">
      完成
    </view>
  </view>
</template>

<style lang="scss" scoped>
.sheet__done {
  display: flex;
  flex-direction: column;
  gap: var(--space-snug);
  align-items: center;
  padding: 18px var(--space-lg) 26px;
  text-align: center;
}

.sheet__tick {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: 50%;

  .tick-icon {
    width: 26px;
    height: 26px;
  }
}

.sheet__done .h3 {
  font-family: var(--font-display);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink);
}

.sheet__done .p {
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

.sheet__done .btn {
  min-height: 42px;
  padding: 0 28px;
  margin-top: 6px;
}
</style>
