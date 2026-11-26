<script lang="ts" setup>
/**
 * 技师列表顶栏：返回 + 搜索入口 + 筛选（带红点）。
 * props：无
 * emits：back、search、filter
 * 样式：搜索框白胶囊外观归共享层 .search-entry，这里只做「撑满剩余宽度」与按压反馈。
 */
const emit = defineEmits<{ back: [], search: [], filter: [] }>()
</script>

<template>
  <header class="page-head page-head--bar">
    <view class="head-back" @tap="emit('back')" hover-class="press-hover" :hover-stay-time="80">
      <image class="icon" src="/static/proto/icons/i-chevron-left.svg" mode="aspectFit" />
    </view>
    <view class="search-entry" @tap="emit('search')" hover-class="press-hover" :hover-stay-time="80">
      <image class="icon" src="/static/proto/icons/i-search-muted.svg" mode="aspectFit" />
      <text class="search-entry__text">搜索技师或商圈</text>
      <view class="search-entry__near">
        <image class="icon" src="/static/proto/icons/i-65-accent.svg" mode="aspectFit" />
        附近
      </view>
    </view>
    <view class="filter-btn" @tap="emit('filter')" hover-class="press-hover" :hover-stay-time="80">
      <image class="icon" src="/static/proto/icons/i-filter-ink2.svg" mode="aspectFit" />
      筛选
      <view class="filter-btn__dot" />
    </view>
  </header>
</template>

<style lang="scss" scoped>
/* 搜索框撑满剩余宽度（原型第 19-23 行无选择器声明块系笔误，2026-11-20 第 160 批修复为下面这条） */
.page-head--bar .search-entry {
  flex: 1;
  min-width: 0;
}

.search-entry,
.filter-btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.94);
  }
}
</style>
