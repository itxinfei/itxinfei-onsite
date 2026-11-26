<script lang="ts" setup>
/**
 * 下单页步骤指示器（选人 → 选时 → 确认），确认订单固定为 Step 3。
 * 纯展示，无 props / emits；样式口径 docs/prototypes/c-booking.html 内联样式 21-108 行。
 */
defineOptions({ name: 'CreateStepper' })
</script>

<template>
  <view class="stepper">
    <view class="step is-done">
      <view class="step__dot">
        <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
      </view>
      <text class="step__label">选人</text>
    </view>
    <view class="step__line is-done" />
    <view class="step is-done">
      <view class="step__dot">
        <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
      </view>
      <text class="step__label">选时</text>
    </view>
    <view class="step__line is-done" />
    <view class="step is-current">
      <view class="step__dot">
        3
      </view>
      <text class="step__label">确认</text>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.stepper {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  padding: var(--space-md) var(--space-md) 0;
}

.step {
  display: flex;
  flex: 1;
  align-items: center;
  gap: var(--space-2xs);
}

.step__dot {
  display: grid;
  flex: none;
  place-items: center;
  width: var(--icon-lg);
  height: var(--icon-lg);
  font-size: var(--text-2xs);
  font-weight: 700;
  color: var(--color-muted);
  background: var(--color-paper);
  border: 2px solid var(--color-rule-strong);
  border-radius: 50%;
}

/* 圆点内勾选图标：原型 13px，刻度表无对应档，1:1 保留 */
.step__dot .icon {
  width: 13px;
  height: 13px;
}

.step.is-done .step__dot {
  color: var(--color-on-accent);
  background: var(--color-accent);
  border-color: var(--color-accent);
}

.step.is-current .step__dot {
  color: var(--color-accent-ink);
  border-color: var(--color-accent);
}

.step__label {
  font-size: var(--text-xs);
  font-weight: 500;
  color: var(--color-muted);
}

.step.is-current .step__label {
  font-weight: 700;
  color: var(--color-ink);
}

.step__line {
  flex: 1;
  height: 2px;
  margin: 0 var(--space-3xs);
  background: var(--color-rule-strong);
  border-radius: 2px;
}

.step__line.is-done {
  background: var(--color-accent);
}
</style>
