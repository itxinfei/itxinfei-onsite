<script lang="ts" setup>
defineOptions({
  name: 'Home',
})
definePage({
  // 使用 type: "home" 属性设置首页，其他页面不需要设置，默认为page
  type: 'home',
  style: {
    // 'custom' 表示开启自定义导航栏，默认 'default'
    navigationStyle: 'custom',
    navigationBarTitleText: '首页',
  },
})
</script>

<template>
  <view class="bg-white px-4 pt-safe">
    <view class="mt-10">
      <image src="/static/logo-mark.svg" alt="心飞到家" class="mx-auto block h-28 w-28" />
    </view>
    <view class="mt-4 text-center text-4xl text-[var(--color-accent-ink)] font-semibold">
      心飞到家
    </view>
    <view class="mb-8 mt-2 text-center text-[15px] tracking-wide text-[var(--color-muted)]">
      上门推拿 · 康养调理 · 30 分钟到家
    </view>

    <view class="mt-2 text-center text-[13px] text-[var(--color-muted)]">
      专业技师 · 全程可追溯 · 就近派单
    </view>
  </view>
</template>
