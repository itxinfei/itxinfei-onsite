<script lang="ts" setup>
/**
 * 投诉 · 关联订单卡（自动带入当前订单，可点右侧箭头更换）。
 * props：无（关联订单为 M1 占位，接 08 后由入参注入）
 * emits：change
 */
const emit = defineEmits<{ change: [] }>()
</script>

<template>
  <section class="section section--panel rise" aria-label="关联订单">
    <view class="sec-label">
      <text>关联订单</text>
      <text class="sec-hint">自动带入</text>
    </view>
    <view class="linked-order">
      <view class="linked-order__cover">
        <image class="linked-order__cover-img" src="/static/proto/deals/deal-spine.jpg" mode="aspectFill" />
      </view>
      <view class="linked-order__body">
        <text class="linked-order__name">脊柱舒压 · 60 分钟</text>
        <text class="linked-order__no">XF202610210032</text>
      </view>
      <view class="icon-btn linked-order__arrow" aria-label="更换关联订单" @tap="emit('change')" hover-class="press-hover" :hover-stay-time="80">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="m9 6 6 6-6 6" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
/* 共享层顺序缺陷：.section（app-shell.scss:1090）在 .section--panel（:210）之后，
 * 同优先级下 .section 的 padding-inline: --page-gutter(12) 覆盖 .section--panel 简写的 16；
 * 原型 app.css 中 .section--panel 定义在后，内容为 16。此处按原型口径补回。 */
.section--panel {
  padding-inline: var(--space-md);
}

.linked-order {
  margin-top: var(--space-sm);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.linked-order__cover {
  position: relative;
  flex: none;
  width: var(--geo-linked-order-cover);
  height: var(--geo-linked-order-cover);
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.linked-order__cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.linked-order__body {
  flex: 1;
  min-width: 0;
}

.linked-order__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.linked-order__no {
  display: block;
  margin-top: var(--space-3xs);
  font-family: var(--font-num);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.linked-order__arrow {
  color: var(--color-muted);
}
</style>
