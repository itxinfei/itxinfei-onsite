<!--
  TechPageHead —— 技师端自绘页头（schedule / me / income / order 复用，13 §19.1 + AGENTS §10）
  用途：accent 渐变页头，左侧标题 + 右侧动作区；外观唯一定义在 style/app-shell.scss（.tt-header*）。
  props：
    title  标题文案
    bleed  是否反向抵消父级的「状态栏高度 + gutter」（父级用 .page--inset 时为 true）
  slots：default —— 右侧入口（筛选 / 搜索 / 评级等），自动被 .spacer 推到右边
  依赖令牌：--color-accent-gradient / --color-ink-inverse / --text-lg / --space-md / --page-gutter
-->
<script lang="ts" setup>
defineOptions({ name: 'TechPageHead' })

withDefaults(defineProps<{ title: string, bleed?: boolean }>(), {
  bleed: false,
})
</script>

<template>
  <view class="tt-header" :class="{ 'tt-header--bleed': bleed }">
    <text class="tt-header__title">
      {{ title }}
    </text>
    <view class="spacer" />
    <slot />
  </view>
</template>
