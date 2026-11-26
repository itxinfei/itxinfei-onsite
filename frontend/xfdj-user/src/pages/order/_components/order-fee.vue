<script lang="ts" setup>
import { formatPrice } from '@/utils'

/**
 * 费用结算卡：服务项 / 出行费 / 优惠 / 下单实付 / 已预付标记。
 * props：金额字段一律传后端原始「分」字符串，展示时经 formatPrice 转元
 * emits：rule 点击出行费说明（由页面给提示）
 */
defineProps<{
  serviceName: string
  duration: number
  amount: string
  travelFee: string
  discountAmount: string
  payAmount: string
  payTime: string | null
}>()

const emit = defineEmits<{ rule: [] }>()
</script>

<template>
  <view class="fee-card rise rise--d4" aria-label="费用结算">
    <view class="fee-line">
      <text>{{ serviceName }} {{ duration }} 分钟</text><text class="b">{{ formatPrice(amount, true) }}</text>
    </view>
    <view class="fee-line">
      <text @tap="emit('rule')" hover-class="press-hover" :hover-stay-time="80">出行费（0.8km × 10 元/km）</text><text class="b">{{ formatPrice(travelFee, true) }}</text>
    </view>
    <view class="fee-line">
      <text>优惠</text><text class="b">−{{ formatPrice(discountAmount, true) }}</text>
    </view>
    <view class="fee-line is-total">
      <text>下单实付</text><text class="b">{{ formatPrice(payAmount, true) }}</text>
    </view>
    <view v-if="payTime" class="fee-paid">
      <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />下单已全额预付
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* .fee-line / .fee-line.is-total 由全局 app-shell.scss 承载，这里只补本页排版 */
.fee-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.fee-card .fee-line {
  display: flex;
  align-items: center;
}

.fee-card .fee-line > text:first-child {
  flex: 1;
  min-width: 0;
}

.fee-paid {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-success-text);
}

.fee-paid .icon {
  width: 14px;
  height: 14px;
}
</style>
