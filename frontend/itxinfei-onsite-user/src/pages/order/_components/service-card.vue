<script lang="ts" setup>
/**
 * 下单页「服务信息」卡：封面 + 项目名 + 时长/重点 + 技师 + 数量与总时长。
 * props：cover 封面图地址；name 项目名；meta 时长副标题；tech 技师显示名；duration 分钟数。
 * 依赖令牌：--radius-sm/--text-md/--text-xs/--text-sm/--font-num/--color-accent-soft。
 */
defineOptions({ name: 'ServiceCard' })

defineProps<{
  cover: string
  name: string
  meta: string
  tech: string
  duration: number
}>()
</script>

<template>
  <section class="section section--panel">
    <text class="section__title">服务信息</text>
    <view class="service-info">
      <view class="service-info__cover">
        <image class="service-info__img" :src="cover" mode="aspectFill" />
      </view>
      <view class="service-info__body">
        <text class="service-info__name">{{ name }}</text>
        <text class="service-info__meta">{{ meta }}</text>
        <view class="service-info__tech">
          <image class="icon" src="/static/proto/icons/i-16-accent.svg" mode="aspectFit" />
          <text>技师：{{ tech }}</text>
        </view>
      </view>
      <view class="service-info__qty">
        <text class="b">×1</text>
        <text class="s">共 {{ duration }} 分钟</text>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.service-info {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

/* 封面 56px：原型 1:1，刻度表无 56 档 */
.service-info__cover {
  flex: none;
  width: 56px;
  height: 56px;
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.service-info__img {
  width: 100%;
  height: 100%;
}

.service-info__body {
  flex: 1;
  min-width: 0;
}

.service-info__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.service-info__meta {
  display: block;
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.service-info__tech {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-2xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

/* 技师行小图标 14px：原型 1:1，介于 --icon-sm/--icon-md 之间，不上新档 */
.service-info__tech .icon {
  flex: none;
  width: 14px;
  height: 14px;
  color: var(--color-accent-deep);
}

.service-info__qty {
  flex: none;
  text-align: center;
}

.service-info__qty .b {
  display: block;
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-alert-cta);
}

.service-info__qty .s {
  display: block;
  font-size: var(--text-xs);
  color: var(--color-muted);
}
</style>
