<script lang="ts" setup>
/**
 * 下单页「使用优惠券」行：M1 无券体系，本行是占位入口（点击由页面上抛说明）。
 * props：amount 展示金额（默认 -¥0）；title 主标题；desc 副标题。
 * emits：tap(tip) —— 点整行时上抛提示文案。
 * 依赖令牌：--radius-2xs/--icon-sm/--text-md/--font-num/--color-alert-*。
 */
defineOptions({ name: 'CouponCard' })

withDefaults(defineProps<{
  amount?: string
  title?: string
  desc?: string
}>(), {
  amount: '-¥0',
  title: '使用优惠券',
  desc: '暂无可用优惠券，将自动选择最优优惠',
})

const emit = defineEmits<{
  (e: 'hit', tip: string): void
}>()
</script>

<template>
  <section class="section section--panel">
    <view
      class="coupon-row"
      @tap="emit('hit', 'M1 无券体系，优惠券入口为占位，营销功能 M3 开放')"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      <view class="coupon-row__icon">
        <image class="icon" src="/static/proto/icons/i-coupon-alert.svg" mode="aspectFit" />
      </view>
      <view class="coupon-row__body">
        <text class="coupon-row__title">{{ title }}</text>
        <text class="coupon-row__desc">{{ desc }}</text>
      </view>
      <text class="coupon-row__amount">{{ amount }}</text>
      <view class="coupon-row__arrow">
        <image class="icon" src="/static/proto/icons/i-chevron-right-rule.svg" mode="aspectFit" />
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.coupon-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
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

/* 行首图标底块 28px：原型 1:1，刻度表无 28 档 */
.coupon-row__icon {
  display: grid;
  flex: none;
  place-items: center;
  width: 28px;
  height: 28px;
  color: var(--color-alert-text);
  background: var(--color-alert-soft);
  border-radius: var(--radius-2xs);
}

.coupon-row__icon .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}

.coupon-row__body {
  flex: 1;
  min-width: 0;
}

.coupon-row__title {
  display: block;
  font-size: var(--text-sm);
  font-weight: 500;
  color: var(--color-ink);
}

.coupon-row__desc {
  display: block;
  margin-top: 1px;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.coupon-row__amount {
  flex: none;
  font-family: var(--font-num);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-alert-strong);
}

.coupon-row__arrow {
  display: grid;
  flex: none;
  place-items: center;
  color: var(--color-rule-strong);
}

.coupon-row__arrow .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}
</style>
