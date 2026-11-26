<script lang="ts" setup>
/**
 * 服务项目详情 · 服务说明区块（原型 c-service-detail.html `.section-block`）。
 *
 * props: desc（段落文案）、items（条目列表，可空）
 * 依赖令牌：间距（space 系列）、字号（text 系列）、radius-card / shadow-card / color-accent。
 */
defineOptions({ name: 'ServiceDesc' })

withDefaults(defineProps<{
  desc: string
  items?: string[]
}>(), { items: () => [] })
</script>

<template>
  <section class="section-block">
    <view class="section-block__title">
      服务说明
    </view>
    <view class="section-block__text">
      <text class="section-block__p">{{ desc }}</text>
      <view v-if="items.length" class="section-block__list">
        <text v-for="item in items" :key="item" class="section-block__item">{{ item }}</text>
      </view>
    </view>
  </section>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-service-detail.html <style>（组件私有，颜色/间距走令牌） */
.section-block {
  margin: var(--space-lg) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.section-block__title {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-bottom: var(--space-sm);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}

.section-block__title::before {
  content: '';
  display: block;
  width: 3px;
  height: 14px;
  background: var(--color-accent);
  border-radius: 2px;
}

.section-block__text {
  font-size: var(--text-sm);
  line-height: 1.7;
  color: var(--color-ink-2);
}

.section-block__p + .section-block__p {
  margin-top: var(--space-xs);
}

.section-block__list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin: var(--space-sm) 0 0;
  padding: 0;
  list-style: none;
}

.section-block__item {
  display: flex;
  align-items: flex-start;
  gap: var(--space-xs);
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

.section-block__item::before {
  content: '';
  flex: none;
  width: 5px;
  height: 5px;
  margin-top: 7px;
  background: var(--color-accent);
  border-radius: 50%;
}
</style>
