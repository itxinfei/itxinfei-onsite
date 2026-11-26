<script lang="ts" setup>
/**
 * 我的 · 我的订单卡（四态入口 + 无订单空态）。
 * props：无
 * emits：more（更多）、state(tab)（待付款 pay / 进行中 doing / 待评价 / 已取消 refund）、home（去下单）
 * M1 口径：订单接口未接，空态固定展示原型文案（接入后由订单列表接口驱动）。
 */
const emit = defineEmits<{ more: [], state: [tab?: string], home: [] }>()
</script>

<template>
  <section class="order-entry rise rise--d2" aria-label="我的订单">
    <view class="order-head">
      <text class="order-head__title">我的订单</text>
      <view class="order-head__more" hover-class="press-hover" :hover-stay-time="80" @tap="emit('more')">
        更多 ›
      </view>
    </view>
    <view class="order-states">
      <view class="order-state" hover-class="press-hover" :hover-stay-time="80" @tap="emit('state', 'pay')">
        <image class="icon" src="/static/proto/icons/i-order-pay-ink.svg" mode="aspectFit" />
        待付款
      </view>
      <view class="order-state" hover-class="press-hover" :hover-stay-time="80" @tap="emit('state', 'doing')">
        <image class="icon" src="/static/proto/icons/i-order-doing-ink.svg" mode="aspectFit" />
        进行中
      </view>
      <view class="order-state" hover-class="press-hover" :hover-stay-time="80" @tap="emit('state')">
        <image class="icon" src="/static/proto/icons/i-order-review-ink.svg" mode="aspectFit" />
        待评价
      </view>
      <view class="order-state" hover-class="press-hover" :hover-stay-time="80" @tap="emit('state', 'refund')">
        <image class="icon" src="/static/proto/icons/i-order-cancel-ink.svg" mode="aspectFit" />
        已取消
      </view>
    </view>
    <view class="order-empty">
      <view class="order-empty__art" aria-hidden="true">
        <image class="icon" src="/static/proto/icons/i-order-empty.svg" mode="aspectFit" />
      </view>
      <view class="order-empty__body">
        <text class="order-empty__title">暂无服务中订单哦~</text>
        <text class="order-empty__sub">快去首页下单吧</text>
      </view>
      <view class="btn btn--primary btn--sm order-empty__cta" hover-class="press-hover" :hover-stay-time="80" @tap="emit('home')">
        去下单 ›
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.order-entry {
  margin: var(--space-xs) var(--page-gutter) 0;
  padding: var(--space-sm);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.order-head {
  display: flex;
  align-items: center;
}

.order-head__title {
  flex: 1;
  font-size: var(--text-lg);
  font-weight: 700;
  /* 原型是 h2，走 base.css 的 --leading-tight（1.18）；vue 用 text 需显式对齐 */
  line-height: var(--leading-tight);
}

.order-head__more {
  flex: none;
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  min-width: max-content;
  font-size: var(--text-sm);
  color: var(--color-muted);
}

.order-states {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-xs);
  margin-top: var(--space-sm);
}

.order-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
  padding: 1px 6px;
  font-size: var(--text-sm);
  color: var(--color-ink);
  transition:
    transform var(--dur-micro) var(--ease-out),
    color var(--dur-micro) var(--ease-out);

  .icon {
    width: 30px; /* 原型状态图标 30×30，1:1 保留（图标刻度只有 16/20/24） */
    height: 30px;
  }

  &:active {
    transform: scale(0.94);
  }
}

@media (hover: hover) {
  .order-state:hover {
    color: var(--color-accent-deep);
  }
}

.order-empty {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
  padding: var(--space-sm);
  background: var(--color-accent-soft-2);
  border-radius: var(--radius-sm);
}

.order-empty__art {
  flex: none;
  display: grid;
  place-items: center;
  width: 52px;
  height: 52px;

  .icon {
    width: 52px;
    height: 52px;
  }
}

.order-empty__body {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: var(--space-2xs);
  min-width: 0;
}

.order-empty__title {
  font-weight: 700;
  color: var(--color-ink);
}

.order-empty__sub {
  align-self: flex-start;
  padding: var(--space-3xs) var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-ink-2);
  background: var(--color-paper);
  border-radius: var(--radius-pill);
}

.order-empty__cta {
  flex: none;
}
</style>
