<script lang="ts" setup>
/**
 * 订单状态筛选胶囊条（原型 c-order-list.html `.filter-tabs`）。
 *
 * props: active（当前 Tab）、counts（各 Tab 数量）、tabs（默认 TABS）
 * emits: hit(key) —— 选中某个 Tab
 * 依赖：共享类 `.filter-tabs` / `.filter-tab` / `.filter-tab__count`（style/app-shell.scss），
 *      按压反馈走全局 `.press-hover`（uni 三端通用，样式在 style/index.scss）。
 */
import { showCount, TABS } from './order-display'
import type { TabKey } from './order-display'

const props = withDefaults(defineProps<{
  active: TabKey
  counts: Record<TabKey, number>
}>(), {})

const emit = defineEmits<{ hit: [key: TabKey] }>()

const tabs = TABS

function onHit(key: TabKey) {
  if (key === props.active)
    return
  emit('hit', key)
}

function handleKeydown(event: KeyboardEvent, key: TabKey) {
  if (event.key === 'Enter' && !event.repeat) {
    event.preventDefault()
    onHit(key)
  }
  else if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
  }
}

function handleKeyup(event: KeyboardEvent, key: TabKey) {
  if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
    if (!event.repeat)
      onHit(key)
  }
}
</script>

<template>
  <view class="filter-tabs" role="group" aria-label="订单状态筛选">
    <view
      v-for="tab in tabs"
      :key="tab.key"
      class="filter-tab"
      :class="{ 'is-on': active === tab.key }"
      role="button"
      tabindex="0"
      :aria-pressed="active === tab.key"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="onHit(tab.key)"
      @keydown="handleKeydown($event, tab.key)"
      @keyup="handleKeyup($event, tab.key)"
    >
      {{ tab.label }}<text v-if="showCount(tab.key)" class="filter-tab__count">{{ counts[tab.key] ?? 0 }}</text>
    </view>
  </view>
</template>

<style scoped lang="scss">
.filter-tab:focus-visible {
  outline: 2px solid var(--color-focus);
  outline-offset: 2px;
}
</style>
