<script lang="ts" setup>
/**
 * 订单状态筛选胶囊条（原型 c-order-list.html `.filter-tabs`）。
 *
 * props: active（当前 Tab）、counts（各 Tab 数量）、tabs（默认 TABS）
 * emits: hit(key) —— 选中某个 Tab
 * 依赖：共享类 `.filter-tabs` / `.filter-tab` / `.filter-tab__count`（style/app-shell.scss），
 *      按压反馈走全局 `.press-hover`（uni 三端通用，样式在 style/index.scss）。
 */
import { TABS, type TabKey, showCount } from './order-display'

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
</script>

<template>
  <view class="filter-tabs" aria-label="订单状态筛选">
    <view
      v-for="tab in tabs"
      :key="tab.key"
      class="filter-tab"
      :class="{ 'is-on': active === tab.key }"
      @tap="onHit(tab.key)"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      {{ tab.label }}<text v-if="showCount(tab.key)" class="filter-tab__count">{{ counts[tab.key] ?? 0 }}</text>
    </view>
  </view>
</template>
