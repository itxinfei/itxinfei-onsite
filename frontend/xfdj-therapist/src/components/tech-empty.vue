<!--
  TechEmpty —— 技师端空态（order / income 复用，13 §19.1 + AGENTS §10）
  用途：图标 + 主文案 + 副文案纵向居中；外观唯一定义在 style/app-shell.scss（.empty*）。
  props：
    icon   图标类名（UnoCSS 语义图标，如 i-carbon-wallet，禁止 emoji）
    text   主文案
    sub    副文案（空串则不渲染）
    tight  紧凑内边距（列表页用，卡片区用默认）
  依赖令牌：--icon-empty / --text-sm / --text-2xs / --color-ink-2 / --color-muted
-->
<script lang="ts" setup>
defineOptions({ name: 'TechEmpty' })

withDefaults(
  defineProps<{
    icon: string
    text: string
    sub?: string
    tight?: boolean
  }>(),
  { sub: '', tight: false },
)
</script>

<template>
  <view class="empty" :class="{ 'empty--tight': tight }">
    <view class="empty-icon" :class="icon" />
    <text class="empty-text">
      {{ text }}
    </text>
    <text v-if="sub" class="empty-sub">
      {{ sub }}
    </text>
  </view>
</template>
