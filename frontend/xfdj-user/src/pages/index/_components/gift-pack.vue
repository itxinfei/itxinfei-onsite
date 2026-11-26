<script lang="ts" setup>
/* 首页新人礼包券条（自 pages/index/index.vue 拆出，2026-11-26 第 200 批）
 * emits: coupon —— 标题「更多优惠券」与每张券的「去使用」都走同一出口
 */
defineOptions({ name: 'GiftPack' })

const emit = defineEmits<{ coupon: [] }>()

const coupons = ['40', '30', '20', '10']
</script>

<template>
    <view class="gift">
      <view class="gift__head">
        <image class="gift__icon" src="/static/proto/icons/gift-icon.svg" mode="aspectFit" />
        <view class="gift__title">
          <text>新人专享 </text>
          <text class="b">· 大礼包</text>
        </view>
        <text class="gift__more link-more link-more--warm" hover-class="press-hover" :hover-stay-time="80" @tap="emit('coupon')">更多优惠券 ›</text>
      </view>
      <view class="gift__coupons">
        <view v-for="amount in coupons" :key="amount" class="coupon">
          <view class="coupon__amount">
            <text class="small">¥</text>
            <text>{{ amount }}</text>
          </view>
          <text class="coupon__name">现金券</text>
          <view class="coupon__use" hover-class="press-hover" :hover-stay-time="80" @tap="emit('coupon')">
            去使用
          </view>
        </view>
      </view>
    </view>
</template>

<style lang="scss" scoped>
/* ============ 新人专享大礼包券条 ============ */
.gift {
  position: relative;
  height: var(--geo-gift-h);
  padding: 7px 10px;
  margin: var(--geo-section-gap) var(--page-gutter) 0;
  overflow: hidden;
  background: var(--color-coupon-bg);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.gift__head {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-bottom: var(--space-tight);
}

.gift__icon {
  width: var(--icon-md);
  height: var(--icon-md);
}

.gift__title {
  font-family: var(--font-display);
  font-size: var(--text-base);
  font-weight: 800;
  color: var(--color-ink);

  .b {
    font-weight: 800;
    color: var(--color-alert-strong);
  }
}

/* .gift__more 无独立规则：原型也没有 margin-left:auto，紧跟标题（x=193.3）右侧留空 */

.gift__coupons {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-xs);
}

.coupon {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  justify-self: start;
  width: 70px;
  padding: var(--space-2xs);
  background: var(--color-coupon-inner);
  border-radius: var(--radius-xs);
  /* 券内白描边：与票面底色一致，走令牌不写裸 #fff */
  box-shadow: 0 0 0 1px var(--color-paper);

  &::before,
  &::after {
    content: '';
    position: absolute;
    top: 50%;
    width: var(--space-snug);
    height: var(--space-snug);
    background: var(--color-coupon-bg);
    border-radius: 50%;
    transform: translateY(-50%);
  }

  &::before {
    left: -5px;
  }

  &::after {
    right: -5px;
  }
}

.coupon__amount {
  display: flex;
  align-items: baseline;
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 800;
  line-height: 1;
  color: var(--color-alert-cta);

  .small {
    margin-right: 1px;
    font-size: var(--text-xs);
    font-weight: 700;
  }
}

.coupon__name {
  font-size: var(--text-xs);
  color: var(--color-coupon-name);
}

.coupon__use {
  align-self: flex-start;
  width: 65px;
  height: 21px;
  margin: 3px 0 0;
  font-size: var(--text-xs);
  font-weight: 700;
  line-height: 21px;
  color: var(--color-paper);
  text-align: center;
  background: var(--color-coupon-cta);
  border-radius: var(--radius-xs);
}

/* 第三块错峰 100ms（idx-rise 定义在全局 style/app-shell.scss） */
.gift {
  animation: idx-rise var(--dur-long) var(--ease-out) both;
  animation-delay: 100ms;
}

@media (prefers-reduced-motion: reduce) {
  .gift {
    animation: none;
  }
}
</style>
