<script lang="ts" setup>
/**
 * 商户列表 · 单张商户卡（原型 c-merchants.html `.merchant`）。
 *
 * props: item —— 商户卡数据（头像 / 优标 / 名称 / 标签 / 最早可约 / 评分 / 店名 / 单量 /
 *        可服务与免出行费 / 收藏与消息数）
 * emits: open（点卡片）、order（点「去下单」，由调用方在页面里给提示）
 * 依赖：共享 `.card-cta` / `.icon` / `.num`；`.merchant*` / `.mtag*` 为组件私有；
 *      类型 `IMerchant` 在 `_components/merchant-types.ts`（`<script setup>` 内不能 export）。
 */
import type { IMerchant } from './merchant-types'

defineOptions({ name: 'MerchantCard' })

defineProps<{ item: IMerchant }>()
const emit = defineEmits<{ open: [], order: [] }>()
</script>

<template>
  <article class="merchant" hover-class="press-hover" :hover-stay-time="80" @tap="emit('open')">
    <view class="merchant__avatar">
      <text class="merchant__badge">{{ item.badge }}</text>
      <image :src="item.avatar" lazy-load mode="aspectFill" />
    </view>

    <view class="merchant__body">
      <view class="merchant__row1">
        <text class="merchant__name">{{ item.name }}</text>
        <text
          v-for="t in item.tags"
          :key="t.label"
          class="mtag"
          :class="t.cls"
        >
          {{ t.label }}
        </text>
        <text class="merchant__eta">{{ item.eta }}</text>
      </view>

      <view class="merchant__row2">
        <text v-if="item.score" class="merchant__score num">{{ item.score }}</text>
        <text v-if="item.score" class="merchant__sep" />
        <text class="merchant__shop">{{ item.shop }}</text>
        <text class="merchant__orders">{{ item.orders }}</text>
      </view>

      <view class="merchant__row3">
        <view class="merchant__tags">
          <text class="merchant__serve">{{ item.serve }}</text>
          <text class="merchant__fee">{{ item.fee }}</text>
        </view>
        <view class="merchant__social">
          <view class="merchant__meta">
            <image class="icon" src="/static/proto/icons/i-heart-muted.svg" mode="aspectFit" />{{ item.fav }}
          </view>
          <view class="merchant__meta">
            <image class="icon" src="/static/proto/icons/i-im.svg" mode="aspectFit" />{{ item.msg }}
          </view>
        </view>
      </view>
    </view>

    <view class="merchant__action card-cta" @tap.stop="emit('order')">
      去下单
    </view>
  </article>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchants.html <style>（商户卡私有；头像 64 / 优标 20 按原型） */
.merchant {
  display: flex;
  gap: var(--space-sm);
  align-items: center;
  padding: var(--geo-merchant-card-pad);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.merchant__avatar {
  position: relative;
  flex: none;
  width: 64px;
  height: 64px;
}

/* 原型 .merchant__avatar img；uni-app H5 下 <image> 渲染为 uni-image */
.merchant__avatar :deep(uni-image) {
  width: 64px;
  height: 64px;
  border-radius: 50%;
}

.merchant__badge {
  position: absolute;
  top: -4px;
  left: -4px;
  display: grid;
  place-items: center;
  width: 20px;
  height: 20px;
  font-size: var(--text-2xs);
  font-weight: 700;
  color: var(--color-gold-ink);
  background: var(--color-gold);
  border-radius: var(--radius-2xs);
}

.merchant__body {
  flex: 1;
  min-width: 0;
}

.merchant__row1 {
  display: flex;
  gap: var(--space-2xs);
  align-items: center;
}

.merchant__name {
  flex: none;
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--color-ink);
  white-space: nowrap;
}

.mtag {
  display: inline-flex;
  flex: none;
  gap: var(--space-3xs);
  align-items: center;
  padding: 1px var(--space-2xs);
  font-size: var(--text-2xs);
  font-weight: 600;
  line-height: 1.5;
  white-space: nowrap;
  border-radius: var(--radius-xs);
}

.mtag--fast {
  color: var(--color-alert-strong);
  background: var(--color-soft-pink);
}

.mtag--new {
  color: var(--color-accent-ink);
  background: var(--color-accent-soft-2);
}

.merchant__eta {
  flex: none;
  margin-left: auto;
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-accent-deep);
  white-space: nowrap;
}

.merchant__row2 {
  display: flex;
  gap: var(--space-2xs);
  align-items: center;
  margin-top: var(--space-2xs);
  font-size: var(--text-sm);
  white-space: nowrap;
}

.merchant__score {
  font-weight: 700;
  color: var(--color-alert-strong);
}

.merchant__sep {
  width: 1px;
  height: 12px;
  background: var(--color-rule-strong);
}

.merchant__shop {
  color: var(--color-muted);
}

.merchant__orders {
  color: var(--color-muted);
}

.merchant__row3 {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-sm);
  align-items: center;
  margin-top: var(--space-sm);
}

.merchant__tags {
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
}

.merchant__social {
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
  margin-left: auto;
}

.merchant__serve {
  display: inline-flex;
  flex: none;
  align-items: center;
  padding: 3px var(--space-sm);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-on-accent);
  background: var(--color-kk-top);
  border-radius: var(--radius-pill);
}

.merchant__fee {
  display: inline-flex;
  align-items: center;
  padding: 3px var(--space-sm);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft-2);
  border-radius: var(--radius-pill);
}

.merchant__meta {
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.merchant__meta :deep(uni-image) {
  width: 15px;
  height: 15px;
}
</style>
