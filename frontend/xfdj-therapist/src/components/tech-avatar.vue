<!--
  TechAvatar —— 技师头像（pages/index / pages/me 复用，13 §19.1）
  用途：有头像显示 image，无头像回落姓名首字符占位块。
  外观单一来源：本组件自带 .avatar / .avatar--fallback 样式，宿主页不得再写同名规则。
  props：src 头像地址（空则回落）；text 占位字符；size 尺寸档（md 44 工作台身份区 / lg 56 我的页资料卡，默认 lg）
  依赖令牌：--avatar-md / --avatar-lg / --avatar-text-sm / --avatar-text-lg / --radius-pill / --color-accent-mid
-->
<script lang="ts" setup>
defineOptions({ name: 'TechAvatar' })

withDefaults(defineProps<{
  src?: string | null
  text: string
  size?: 'md' | 'lg'
}>(), {
  src: '',
  size: 'lg',
})
</script>

<template>
  <image v-if="src" :src="src" mode="aspectFill" class="avatar" :class="`avatar--${size}`" />
  <view v-else class="avatar avatar--fallback" :class="`avatar--${size}`">
    {{ text }}
  </view>
</template>

<style lang="scss" scoped>
.avatar {
  flex: none;
  border-radius: var(--radius-pill);
  background: var(--color-accent-mid);
}
.avatar--md {
  width: var(--avatar-md);
  height: var(--avatar-md);
}
.avatar--lg {
  width: var(--avatar-lg);
  height: var(--avatar-lg);
}
.avatar--fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-accent-ink);
  font-weight: 600;
}
.avatar--fallback.avatar--md {
  font-size: var(--avatar-text-sm);
}
.avatar--fallback.avatar--lg {
  font-size: var(--avatar-text-lg);
}
</style>
