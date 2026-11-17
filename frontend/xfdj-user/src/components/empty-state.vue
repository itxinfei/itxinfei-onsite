<script lang="ts" setup>
/**
 * 通用空状态（列表 / 未登录 / 无数据）—— 全端唯一来源。
 *
 * 设计口径（P0 共享组件层，对标静态原型 app.css 的 .empty-state）：
 * - 图标：走 @wot-ui/ui 的 <wd-icon> 字体图标（双端兼容；uni-app 小程序 WXML
 *   不支持内联 <svg>，故不照搬原型 SVG sprite）。icon 传语义图标名，如
 *   no-result / no-message / no-content / lock / empty（wot-ui 内置 300+）。
 * - 尺寸/颜色：全部走设计令牌（tokens.scss），禁止硬编码色值与 emoji。
 * - 操作按钮：用 #action 具名插槽承载（去登录 / 去首页等），样式由本组件统一。
 *
 * 用法：
 *   <EmptyState icon="no-result" text="暂无订单" subtext="下单后可在此查看进度" />
 *   <EmptyState icon="lock" text="请先登录">
 *     <template #action><navigator url="/pages/login/index" class="empty-state__btn">去登录</navigator></template>
 *   </EmptyState>
 */
defineOptions({ name: 'EmptyState' })

withDefaults(
  defineProps<{
    /** wd-icon 语义图标名（非 emoji） */
    icon?: string
    text: string
    subtext?: string
    /** 紧凑型：用于内嵌区块（原型 .empty-state--compact） */
    compact?: boolean
  }>(),
  { icon: 'no-result', subtext: '', compact: false },
)
</script>

<template>
  <view class="empty-state" :class="{ 'empty-state--compact': compact }">
    <wd-icon :name="icon" class="empty-state__icon" />
    <text class="empty-state__text">{{ text }}</text>
    <text v-if="subtext" class="empty-state__subtext">{{ subtext }}</text>
    <slot name="action" />
  </view>
</template>

<style lang="scss" scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-2xl) var(--page-gutter);
  text-align: center;
  color: var(--color-muted);
}

.empty-state__icon {
  font-size: 72px;
  line-height: 1;
  color: var(--color-rule);
}

.empty-state__text {
  font-size: var(--text-md);
  color: var(--color-muted);
}

.empty-state__subtext {
  font-size: var(--text-sm);
  color: var(--color-muted);
}

.empty-state--compact {
  padding: var(--space-3xl) var(--page-gutter);

  .empty-state__icon {
    font-size: 48px;
    color: var(--color-rule-strong);
  }
}

/* 操作按钮：插槽内的 navigator / button 统一外观（原型 .empty-state .btn） */
:deep(.empty-state__btn) {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: var(--control-h);
  margin-top: var(--space-sm);
  padding: 0 var(--space-lg);
  font-size: var(--text-sm);
  color: var(--color-accent);
  background: transparent;
  border: 1px solid var(--color-accent);
  border-radius: 999px;
}
</style>
