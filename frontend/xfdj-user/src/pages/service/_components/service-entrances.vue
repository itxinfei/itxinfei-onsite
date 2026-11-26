<script lang="ts" setup>
/**
 * 服务项目详情 · 三入口行（选技师 / 选时间 / 选地址）。
 *
 * props: entries（每行的 icon/title/desc/value，value 为空时按「未选择」弱化显示）
 * emits: pick(kind) —— kind 为 'therapist' | 'time' | 'address'
 * 依赖令牌：间距（space 系列）、radius-card / shadow-card / color-accent-soft。
 */
import type { ServiceEntry } from './types'

defineOptions({ name: 'ServiceEntrances' })

defineProps<{ entries: ServiceEntry[] }>()

const emit = defineEmits<{ pick: [kind: ServiceEntry['kind']] }>()
</script>

<template>
  <view class="entry-list">
    <view
      v-for="row in entries"
      :key="row.kind"
      class="entry-row"
      @tap="emit('pick', row.kind)"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      <view class="entry-row__icon">
        <image class="icon" :src="row.icon" mode="aspectFit" />
      </view>
      <view class="entry-row__body">
        <text class="entry-row__title">{{ row.title }}</text>
        <text class="entry-row__desc">{{ row.desc }}</text>
      </view>
      <text class="entry-row__value" :class="{ 'entry-row__value--empty': !row.value }">{{ row.value || '未选择' }}</text>
      <view class="entry-row__arrow">
        <image class="icon" src="/static/proto/icons/i-chevron-right-rule.svg" mode="aspectFit" />
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-service-detail.html <style>（组件私有，颜色/间距走令牌） */
.entry-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
  margin-top: var(--space-lg);
  padding: 0 var(--page-gutter);
}

.entry-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.entry-row__icon {
  display: grid;
  flex: none;
  place-items: center;
  width: 36px;
  height: 36px;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
  color: var(--color-accent-ink);
}

.entry-row__icon .icon {
  width: 20px;
  height: 20px;
}

.entry-row__body {
  flex: 1;
  min-width: 0;
}

/* 原型为 <p> 块级；vue <text> 默认 inline，需显式块级化 */
.entry-row__title {
  display: block;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}

.entry-row__desc {
  display: block;
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.entry-row__value {
  max-width: 40%;
  overflow: hidden;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-accent-deep);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.entry-row__arrow {
  flex: none;
  color: var(--color-rule-strong);
}

/* base.css:12 `svg { display: block }`：原型图标是块级，行盒不撑高；
 * vue 的 <image> 是 inline，需显式 block，否则 .entry-row__arrow 被行高撑成 25.6。 */
.entry-row__arrow .icon {
  display: block;
  width: 16px;
  height: 16px;
}

.entry-row__value--empty {
  font-weight: 400;
  color: var(--color-muted);
}
</style>
