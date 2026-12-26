<script lang="ts" setup>
/**
 * 退款页 · 关联订单摘要卡（原型 c-refund.html `.summary-*`）。
 *
 * props: cover/name/sub/price（订单封面、项目名、预约+单号、项目价）
 *        distance（距服务开始文案）、paid（下单实付文案）
 * 依赖：共享 `.section--panel` / `.sec-label` / `.summary-*` 为本组件私有。
 */
defineOptions({ name: 'RefundSummary' })

withDefaults(defineProps<{
  cover?: string
  name: string
  sub: string
  price: string
  distance: string
  paid: string
}>(), { cover: '/static/proto/deals/deal-tuina.jpg' })
</script>

<template>
  <section class="section section--panel" aria-label="关联订单">
    <view class="sec-label">
      关联订单
    </view>
    <view class="summary-top">
      <view class="summary-cover">
        <image class="summary-cover__img" :src="cover" mode="aspectFill" />
      </view>
      <view class="summary-body">
        <text class="summary-name">{{ name }}</text>
        <text class="summary-sub">{{ sub }}</text>
      </view>
      <text class="summary-price">{{ price }}</text>
    </view>
    <view class="summary-rows">
      <view class="summary-row">
        距服务开始<text class="summary-row__val">{{ distance }}</text>
      </view>
      <view class="summary-row">
        下单实付<text class="summary-row__val">{{ paid }}</text>
      </view>
    </view>
  </section>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-refund.html（组件私有；摘要图 52 等固定值按原型） */
.summary-top {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.summary-cover {
  position: relative;
  flex: none;
  width: 52px;
  height: 52px;
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.summary-cover__img {
  display: block;
  width: 100%;
  height: 100%;
}

.summary-body {
  flex: 1;
  min-width: 0;
}

/* 原型为 <p> 块级；vue <text> 默认 inline，需显式块级化 */
.summary-name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.summary-sub {
  display: block;
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.summary-price {
  flex: none;
  font-family: var(--font-num);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-alert);
}

.summary-rows {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-rule);
}

.summary-row {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.summary-row__val {
  margin-left: auto;
  font-weight: 600;
  color: var(--color-ink);
}
</style>
