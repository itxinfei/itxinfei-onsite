<script lang="ts" setup>
/**
 * 费用明细行组（唯一来源）：把「若干条 label/value 费用行 + 末尾汇总行」的渲染收在一处。
 * 原型出处：docs/prototypes/app.css:388-392（`.fee-line`）；退款试算卡、场景费用卡、
 * 订单结算卡共用同一结构（13 §19.1 同一 UI 结构 ≥2 处必须抽公共组件）。
 *
 * props:
 *  - lines       费用行，按顺序渲染；默认最后一行按 `.is-total` 汇总样式
 *  - totalIndex   汇总行下标（默认末行；传 -1 表示没有汇总行）
 *  - styles      行级修饰（如 'is-minus'），下标与 lines 对齐
 *  - gap         行间距（传令牌值如 `var(--space-2xs)`）；不传时行距由各卡自行控制
 * emits:
 *  - line        点了某行标签（出行费说明等由页面给提示），携带下标
 */
defineOptions({ name: 'FeeLines' })

const props = withDefaults(defineProps<{
  lines: Array<{ label: string, value: string }>
  totalIndex?: number
  styles?: Array<string | undefined>
  gap?: string
}>(), { totalIndex: -2, styles: () => [], gap: '' })

const emit = defineEmits<{ line: [index: number] }>()

function isTotal(index: number) {
  const total = props.totalIndex === -2 ? props.lines.length - 1 : props.totalIndex
  return index === total
}
</script>

<template>
  <view class="fee-lines" :style="gap ? { gap } : undefined">
    <view
      v-for="(line, index) in lines"
      :key="`${index}-${line.label}`"
      class="fee-line"
      :class="[styles[index], { 'is-total': isTotal(index) }]"
    >
      <text
        class="fee-line__label"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="emit('line', index)"
      >{{ line.label }}</text>
      <text class="b">{{ line.value }}</text>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* .fee-line / .fee-line .b / .is-total 由全局 app-shell.scss 承载（app.css:388-392），
 * 这里只补「标签列占满、金额贴右」的父级契约（父级不声明，子级 flex:1 会失效）。 */
.fee-lines {
  display: flex;
  flex-direction: column;
}

.fee-line__label {
  flex: 1;
  min-width: 0;
}
</style>
