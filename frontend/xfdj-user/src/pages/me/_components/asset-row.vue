<script lang="ts" setup>
/**
 * 我的 · 资产双卡（优惠券卡 + 心飞卡余额卡）。
 * props：无（券包/储值一期占位，数字沿用原型）
 * emits：couponMore（更多）、couponUse（去使用）、toggleBalance（隐藏余额）、topup（去充值）
 * 说明：.btn 基础样式来自共享层 controls.scss，这里只覆盖本区块的配色与尺寸修饰。
 */
const emit = defineEmits<{ couponMore: [], couponUse: [], toggleBalance: [], topup: [] }>()
</script>

<template>
  <section class="asset-row rise rise--d1" aria-label="资产概览">
    <view class="asset-card asset-card--coupon">
      <view class="asset-line">
        优惠券
        <b class="num">4</b>
        张
        <view class="asset-more" hover-class="press-hover" :hover-stay-time="80" @tap="emit('couponMore')">
          更多 ›
        </view>
      </view>
      <view class="coupon-strip">
        <view class="coupon-tag">
          <small>¥</small>40
        </view>
        <text class="coupon-text">40元优惠券待使用</text>
        <view class="btn btn--coupon btn--sm coupon-strip__cta" hover-class="press-hover" :hover-stay-time="80" @tap="emit('couponUse')">
          去使用
        </view>
      </view>
    </view>
    <view class="asset-card asset-card--card">
      <view class="asset-line">
        心飞卡余额
        <view class="asset-more" aria-label="隐藏余额" hover-class="press-hover" :hover-stay-time="80" @tap="emit('toggleBalance')">
          <image class="icon" src="/static/proto/icons/i-eye-muted.svg" mode="aspectFit" />
        </view>
      </view>
      <view class="asset-balance num">
        ****
      </view>
      <view class="btn btn--topup btn--sm asset-cta" hover-class="press-hover" :hover-stay-time="80" @tap="emit('topup')">
        去充值
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.asset-row {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: var(--space-sm);
  margin: 0 var(--page-gutter) 0;
}

.asset-card {
  display: flex;
  flex-direction: column;
  height: var(--geo-asset-card-h);
  padding: var(--geo-card-pad);
  overflow: hidden;
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &--coupon {
    justify-content: flex-start;
    background: var(--color-coupon-card);
  }

  &--card {
    justify-content: center;
    background: var(--color-card-green);
  }

  &:active {
    transform: scale(0.985);
    box-shadow: var(--shadow-lift);
  }
}

@media (hover: hover) {
  .asset-card:hover {
    transform: translateY(calc(-1 * var(--space-3xs)));
    box-shadow: var(--shadow-lift);
  }
}

.asset-line {
  display: flex;
  align-items: center;
  font-size: var(--text-md);
  color: var(--color-ink);

  b {
    margin-left: var(--space-3xs);
    font-weight: 700;
  }
}

.asset-card--card .asset-line {
  font-size: var(--text-sm);
  white-space: nowrap;
}

.asset-more {
  flex: none;
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  min-width: max-content;
  margin-left: auto;
  font-size: var(--text-sm);
  color: var(--color-muted);

  .icon {
    width: 18px; /* 原型眼睛图标 18×18（图标刻度 16/20/24 无此项），1:1 保留 */
    height: 18px;
  }
}

.coupon-strip {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-xs);
  padding: var(--space-3xs);
  background: var(--color-coupon-strip);
  border-radius: var(--radius-sm);
}

.coupon-tag {
  flex: none;
  display: inline-flex;
  align-items: baseline;
  gap: 1px;
  min-width: 40px;
  height: 30px; /* 原型券面额标签 30 高（--control-h-sm 34 无对应），1:1 保留 */
  padding: 0 var(--space-2xs);
  font-size: var(--text-md);
  font-weight: 800;
  color: var(--color-ink-inverse);
  background: var(--color-orange-deep);
  border-radius: var(--radius-sm);

  small {
    font-size: var(--text-2xs);
    font-weight: 600;
  }
}

.coupon-text {
  min-width: 0;
  overflow: hidden;
  font-size: var(--text-2xs);
  font-weight: 600;
  color: var(--color-alert-text);
  white-space: nowrap;
  text-overflow: ellipsis;
}

.asset-balance {
  margin-top: var(--space-xs);
  font-size: var(--text-lg);
  font-weight: 700;
  letter-spacing: 0.04em;
  color: var(--color-ink);
}

.asset-cta {
  margin-top: var(--space-xs);
}

/* 本区块按钮配色（基础 .btn / .btn--sm 走共享层，不重复定义） */
.btn--coupon {
  font-weight: 600;
  color: var(--color-ink-inverse);
  background: var(--color-orange-deep);
  border-color: transparent;
}

.btn--topup {
  font-weight: 600;
  color: var(--color-on-accent);
  white-space: nowrap;
  background: var(--color-accent);
  border-color: transparent;
}

/* 原型 c-mine.html 内联 .coupon-strip__cta 在 app.css 之后加载，padding 覆盖 .btn--sm；
 * 这里同样放到 .btn--sm 之后保持同优先级覆盖关系。
 * font-size 必须显式给 2xs（11px）：缺这条会继承 .btn--sm 的 13px，
 * 按钮宽 49（原型 43）并挤占 coupon-text。 */
.coupon-strip__cta {
  flex: none;
  min-height: 28px;
  padding: 0 var(--space-2xs);
  font-size: var(--text-2xs);
}
</style>
