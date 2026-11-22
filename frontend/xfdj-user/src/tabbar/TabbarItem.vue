<script setup lang="ts">
import type { CustomTabBarItem } from './types'
import { tabbarStore } from './store'

defineProps<{
  item: CustomTabBarItem
  index: number
  isBulge?: boolean
}>()

function getImageByIndex(index: number, item: CustomTabBarItem) {
  if (!item.iconActive) {
    console.warn('image 模式下，需要配置 iconActive (高亮时的图片），否则无法切换高亮图片')
    return item.icon
  }
  return tabbarStore.curIdx === index ? item.iconActive : item.icon
}
</script>

<template>
  <view class="flex flex-col items-center justify-center">
    <!-- 鼓包项：原型 docs/prototypes/c-home.html 的 .cta-disc（绿盘 + 白字「预约」），不渲染图标 -->
    <template v-if="isBulge">
      <text class="bulge-text">{{ item.text }}</text>
    </template>
    <template v-else>
      <template v-if="item.iconType === 'uiLib'">
        <!-- TODO: 以下内容请根据选择的UI库自行替换 -->
        <!-- 如：<wd-icon name="home" /> (https://wot-design-uni.cn/component/icon.html) -->
        <!-- 如：<uv-icon name="uv-icon" /> (https://www.uvui.cn/components/icon.html) -->
        <!-- 如：<sar-icon name="image" /> (https://sard.wzt.zone/sard-uniapp-docs/components/icon)(sar没有home图标^_^) -->
        <!-- <wd-icon :name="item.icon" size="20" /> -->
      </template>
      <template v-if="item.iconType === 'unocss' || item.iconType === 'iconfont'">
        <view class="text-20px" :class="[item.icon]" />
      </template>
      <template v-if="item.iconType === 'image'">
        <image :src="getImageByIndex(index, item)" mode="scaleToFill" class="h-24px w-24px" />
      </template>
      <view class="mt-2px text-12px">
        {{ item.text }}
      </view>
    </template>
    <!-- 角标显示 -->
    <view v-if="item.badge">
      <template v-if="item.badge === 'dot'">
        <view class="bg-var(--color-alert-text) absolute right-0 top-0 h-2 w-2 rounded-full" />
      </template>
      <template v-else>
        <view class="bg-var(--color-alert-text) absolute top-0 box-border h-5 min-w-5 center rounded-full px-1 text-center text-xs text-white -right-3">
          {{ item.badge > 99 ? '99+' : item.badge }}
        </view>
      </template>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/app.css .tab__cta .cta-disc（绿盘白字，font-size = --text-md 14px） */
.bulge-text {
  font-size: var(--text-md);
  font-weight: 700;
  line-height: 1;
  color: var(--color-on-accent);
}
</style>
