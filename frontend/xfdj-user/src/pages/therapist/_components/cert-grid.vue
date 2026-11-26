<script lang="ts" setup>
import type { ICert } from './types'

/**
 * 资质认证三宫格：人脸识别 / 健康证 / 技能证。
 * props：certs 认证项（图标 + 是否已认证）
 * emits：cert 点某一项（页面提示「已认证/未认证」，M2 接证照详情）
 */
defineProps<{ certs: ICert[] }>()

const emit = defineEmits<{ cert: [cert: ICert] }>()
</script>

<template>
  <section class="cert-card rise rise--d2">
    <text class="cert-card__title">资质认证</text>
    <view class="cert-grid">
      <view v-for="c in certs" :key="c.name" class="cert-item" @tap="emit('cert', c)" hover-class="press-hover" :hover-stay-time="80">
        <view class="cert-item__icon">
          <image class="icon" :src="c.icon" mode="aspectFit" />
        </view>
        <text class="cert-item__name">{{ c.name }}</text>
        <text class="cert-item__state" :class="{ 'is-off': !c.on }">{{ c.on ? '已认证' : '未认证' }}</text>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.cert-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.cert-card__title {
  display: block;
  margin-bottom: var(--space-sm);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink);
}

/* 原型是 <button class="cert-item">，浏览器默认 padding 1px 6px 未被覆盖（实测生效），
 * vue 用 view 无默认 padding，显式补齐保持 1:1（宽 60 = 内容 48 + 左右 6，高 +2）。 */
.cert-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
  padding: 1px 6px;
  transition:
    transform var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.96);
  }
}

.cert-item__icon {
  display: grid;
  place-items: center;
  width: 36px; /* 原型 .cert-item__icon 36×36，图标刻度只有 16/20/24，容器尺寸按原型 1:1 保留 */
  height: 36px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.cert-item__icon .icon {
  width: var(--icon-md);
  height: var(--icon-md);
}

.cert-item__name {
  font-size: var(--text-xs);
  line-height: 1.3;
  color: var(--color-ink-2);
  text-align: center;
}

.cert-item__state {
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-success-text);
}

.cert-item__state.is-off {
  color: var(--color-muted);
}
</style>
