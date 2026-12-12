<script lang="ts" setup>
/**
 * 商户详情 · 简介 + 服务保障条（原型 c-merchant-detail.html `.bio` / `.guarantee`）。
 *
 * props: bio —— 简介文案；items —— 保障项文案（默认爽约包退/实名认证/资质证书）
 * 依赖：`.icon` 走共享层；保障图标 18px 为原型尺寸（实心圆底白勾 #i-43）。
 */
defineOptions({ name: 'MerchantIntro' })

withDefaults(defineProps<{ bio: string, items?: string[] }>(), {
  items: () => ['爽约包退', '实名认证', '资质证书'],
})
</script>

<template>
  <view>
    <!-- 简介 -->
    <text class="bio">{{ bio }}</text>

    <!-- 服务保障条 -->
    <section class="guarantee" aria-label="服务保障">
      <text class="guarantee__title">服务保障</text>
      <view class="guarantee__items">
        <template v-for="(it, i) in items" :key="it">
          <view v-if="i > 0" class="guarantee__div" />
          <view class="guarantee__item">
            <image class="icon" src="/static/proto/icons/i-43.svg" mode="aspectFit" />{{ it }}
          </view>
        </template>
      </view>
    </section>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchant-detail.html <style> */
.bio {
  display: block;
  margin: var(--space-md) var(--page-gutter) 0;
  font-size: var(--text-md);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

.guarantee {
  display: flex;
  gap: var(--space-sm);
  align-items: center;
  margin: var(--geo-guarantee-gap) var(--page-gutter) 0;
  padding: var(--space-sm) var(--geo-card-pad);
  background: var(--color-accent-soft-2);
  border-radius: var(--radius-card);
}

.guarantee__title {
  display: inline-flex;
  flex: none;
  gap: var(--space-2xs);
  align-items: center;
  font-size: var(--text-md);
  font-weight: 800;
  color: var(--color-ink);
}

.guarantee__items {
  display: flex;
  flex: 1;
  min-width: 0;
  gap: var(--space-sm);
  align-items: center;
  justify-content: flex-end;
}

.guarantee__item {
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-2);
  white-space: nowrap;
}

/* 原型 .guarantee__item svg（18×18，实心圆底白勾 #i-43） */
.guarantee__item :deep(uni-image) {
  width: 18px;
  height: 18px;
  color: var(--color-kk-top);
}

.guarantee__div {
  width: 1px;
  height: 16px;
  background: var(--color-rule-strong);
}

@media (max-width: 360px) {
  .guarantee {
    flex-wrap: wrap;
  }

  .guarantee__items {
    flex-basis: 100%;
    gap: var(--space-2xs);
    justify-content: space-between;
  }

  .guarantee__item {
    flex: 1;
    min-width: 0;
    white-space: normal;
    overflow-wrap: anywhere;
  }
}
</style>
