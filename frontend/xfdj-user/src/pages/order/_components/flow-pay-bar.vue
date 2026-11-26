<script lang="ts" setup>
/**
 * 下单页流内支付栏：左实付金额 + 右「立即支付」。
 * props：payAmount 实付文本；disabled 是否置灰（未勾协议 / 试算未齐 / 提交中）。
 * emits：submit() —— 点按钮上抛，由页面做校验与建单。
 * 依赖令牌：--radius-card/--radius-pill/--control-h-lg/--color-cta-grad/--shadow-btn*。
 */
defineOptions({ name: 'FlowPayBar' })

defineProps<{
  payAmount: string
  disabled: boolean
}>()

const emit = defineEmits<{ (e: 'pay'): void }>()
</script>

<template>
  <nav class="flow-pay-bar">
    <view class="pay-row">
      <view class="pay-sum">
        <text class="pay-sum__label">实付金额</text>
        <text class="pay-sum__val">{{ payAmount }}</text>
      </view>
      <view
        class="pay-btn"
        :class="{ 'is-disabled': disabled }"
        @tap="emit('pay')"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        立即支付
      </view>
    </view>
  </nav>
</template>

<style lang="scss" scoped>
.flow-pay-bar {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-sm);
  background: var(--color-paper);
  border: 1px solid var(--color-rule);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-pin);
}

.pay-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.pay-sum {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.pay-sum__label {
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.pay-sum__val {
  font-family: var(--font-num);
  font-size: var(--text-xl);
  font-weight: 800;
  line-height: 1;
  color: var(--color-alert-cta);
}

.pay-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: var(--control-h-lg);
  margin-left: auto;
  padding: 0 var(--space-xl);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-on-accent);
  background: var(--color-cta-grad);
  border: 0;
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-btn);
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  /* 原型 .pay-btn[aria-disabled="true"] opacity .45 */
  &.is-disabled {
    opacity: 0.45;
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  /* 悬停只抬 1 级阴影 + 微位移，不换底色（换底色会洗掉绿色主视觉） */
  @media (hover: hover) {
    &:hover {
      transform: translateY(calc(-1 * var(--space-3xs)));
    }
  }

  &:active {
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
