<!--
  TechAvatar —— 技师头像（pages/index / pages/me 复用，13 §19.1）
  用途：有头像显示 image，无头像回落姓名首字符占位块；外观沿用宿主页既有 .avatar / .avatar--fallback。
  props：src 头像地址（空则回落）；text 占位字符
-->
<script lang="ts" setup>
defineOptions({ name: 'TechAvatar' })

defineProps<{
  src?: string | null
  text: string
}>()
</script>

<template>
  <image v-if="src" :src="src" mode="aspectFill" class="avatar" />
  <view v-else class="avatar avatar--fallback">
    {{ text }}
  </view>
</template>
