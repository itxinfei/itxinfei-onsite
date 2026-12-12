<script lang="ts" setup>
/**
 * 场景页 · 费用明细（原型 c-scene.html `.fee-block`；行样式走共享 `.fee-line`）。
 *
 * props: lines（{label, value}，末行按 is-total 渲染）、tip（场景加价提示）
 * 依赖：共享 `.section--panel` / `.sec-label` / `.fee-line` / `.fee-line .b`。
 */
defineOptions({ name: 'SceneFee' })

import FeeLines from '@/components/FeeLines.vue'

withDefaults(defineProps<{
  lines: Array<{ label: string, value: string }>
  tip?: string
}>(), { tip: '场景加价影响出行费，确认后重算' })
</script>

<template>
  <section class="section section--panel" aria-label="费用明细">
    <view class="sec-label">
      费用明细
    </view>
    <view class="fee-block">
      <FeeLines v-if="lines.length" :lines="lines" />
      <text v-else class="fee-tip">费用以预约下单页核算为准</text>
      <view v-if="tip" class="fee-tip">
        <image class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
        <text>{{ tip }}</text>
      </view>
    </view>
  </section>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-scene.html <style>（组件私有） */
.fee-block {
  margin-top: var(--space-sm);
}

.fee-tip {
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-accent-deep);
}

.fee-tip .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}
</style>
