<script lang="ts" setup>
/**
 * 服务项目详情 · 费用试算卡 + 提交订单（原型 c-service-detail.html `.flow-cost-bar` / `.cost-card`）。
 *
 * props: rows（明细行 label/value/discount）、total（实付文本）、hint（实付行右侧小字）
 * emits: submit —— 点提交订单；travel —— 点「出行费」标签（规则说明）
 * 依赖令牌：间距（space 系列）、font-num / text-lg / control-h-lg / color-cta-grad / shadow-btn。
 */
defineOptions({ name: 'ServiceCostBar' })

withDefaults(defineProps<{
  rows: Array<{ label: string, value: string, discount?: boolean, action?: 'travel' }>
  total: string
  hint?: string
}>(), { hint: '' })

const emit = defineEmits<{
  submit: []
  travel: []
}>()
</script>

<template>
  <view class="flow-cost-bar" aria-label="预约操作">
    <view class="cost-card">
      <view v-for="row in rows" :key="row.label" class="cost-row">
        <text
          class="cost-row__label"
          @tap="row.action === 'travel' && emit('travel')"
          :hover-class="row.action ? 'press-hover' : 'none'"
          :hover-stay-time="80"
        >
          {{ row.label }}
        </text>
        <text :class="{ 'cost-row__val--discount': row.discount }">{{ row.value }}</text>
      </view>
      <view class="cost-row cost-row--total">
        <text class="cost-row__label">实付</text>
        <text class="cost-row__total-val">{{ total }}</text>
        <text v-if="hint" class="cost-row__total-hint">{{ hint }}</text>
      </view>
      <view class="cost-btn" @tap="emit('submit')" hover-class="press-hover" :hover-stay-time="80">
        提交订单
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-service-detail.html <style>（组件私有，颜色/间距走令牌） */
.flow-cost-bar {
  margin: var(--space-sm) var(--page-gutter) 0;
}

.cost-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.cost-row {
  display: flex;
  align-items: center;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.cost-row__label {
  flex: 1;
}

.cost-row--total {
  padding-top: var(--space-xs);
  border-top: 1px solid var(--color-rule);
}

.cost-row__total-val {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-alert-cta);
}

.cost-row__total-hint {
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.cost-row__val--discount {
  font-weight: 600;
  color: var(--color-alert-strong);
}

.cost-btn {
  width: 100%;
  min-height: var(--control-h-lg);
  margin-top: var(--space-xs);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-on-accent);
  background: var(--color-cta-grad);
  border: 0;
  border-radius: var(--radius-pill);
  box-shadow: var(--shadow-btn);
}
</style>
