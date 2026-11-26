<script lang="ts" setup>
/**
 * 下单页「费用明细」卡：逐行项目费/出行费/优惠券 + 实付汇总行。
 * props：items 明细行（label / value / discount 是否按优惠色渲染）；payAmount 实付金额文本。
 * 依赖令牌：--space-xs/--font-num/--text-xl/--color-alert-cta。
 */
defineOptions({ name: 'CostCard' })

defineProps<{
  items: Array<{ label: string, value: string, discount: boolean }>
  payAmount: string
}>()
</script>

<template>
  <section class="section section--panel">
    <text class="section__title">费用明细</text>
    <view class="cost-list">
      <view v-for="item in items" :key="item.label" class="cost-item">
        <text class="cost-item__label">{{ item.label }}</text>
        <text class="cost-item__val" :class="{ 'cost-item__val--discount': item.discount }">{{ item.value }}</text>
      </view>
      <view class="cost-item cost-item--total">
        <text class="cost-item__label">实付</text>
        <text class="cost-item__val">{{ payAmount }}</text>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.cost-list {
  display: flex;
  flex-direction: column;
}

.cost-item {
  display: flex;
  align-items: center;
  padding: var(--space-xs) 0;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.cost-item + .cost-item {
  border-top: 1px solid var(--color-rule);
}

.cost-item__label {
  flex: 1;
  min-width: 0;
}

.cost-item__val {
  flex: none;
  font-family: var(--font-num);
  font-weight: 600;
}

.cost-item__val--discount {
  color: var(--color-alert-strong);
}

.cost-item--total {
  margin-top: var(--space-2xs);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-rule-strong);
}

.cost-item--total .cost-item__label {
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}

.cost-item--total .cost-item__val {
  font-size: var(--text-xl);
  font-weight: 800;
  color: var(--color-alert-cta);
}
</style>
