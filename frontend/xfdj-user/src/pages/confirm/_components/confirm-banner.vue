<script lang="ts" setup>
/**
 * 验收页状态横幅：绿点 + 标题 + 说明 + 24h 超时提示。
 * props：variant 语义态（默认 / is-doing 进行中 / is-done 已通过）；title 标题；desc 说明。
 * 依赖令牌：--color-accent-soft/--color-success-soft/--radius-card/--card-border。
 */
defineOptions({ name: 'ConfirmBanner' })

withDefaults(defineProps<{
  variant?: '' | 'is-doing' | 'is-done'
  title: string
  desc: string
}>(), { variant: '' })
</script>

<template>
  <section class="banner" :class="variant" aria-live="polite">
    <text class="banner__dot" aria-hidden="true" />
    <view class="banner__body">
      <text class="banner__title">{{ title }}</text>
      <text class="banner__desc">{{ desc }}</text>
      <view class="banner__timeout">
        <image class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
        24h 内未完成验收将自动视为通过
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.banner {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md);
  background: var(--color-accent-soft);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
}

/* 状态点 10px：原型 1:1，刻度表无 10 档（点类元素按原型字面值） */
.banner__dot {
  flex: none;
  width: 10px;
  height: 10px;
  margin-top: var(--space-2xs);
  background: var(--color-accent);
  border-radius: 50%;
  box-shadow: 0 0 0 4px color-mix(in oklab, var(--color-accent) 22%, transparent);
}

.banner.is-doing .banner__dot {
  background: var(--color-accent-mid);
  box-shadow: 0 0 0 4px color-mix(in oklab, var(--color-accent-mid) 55%, transparent);
}

.banner.is-done {
  background: var(--color-success-soft);
}

.banner.is-done .banner__dot {
  background: var(--color-accent);
}

/* 注：原型 .banner__body 无自定义规则，作为 flex 项按 max-content 收缩（宽 247），
 * 此处不补 flex:1，保持 1:1。 */
.banner__title {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.banner__desc {
  display: block;
  margin-top: var(--space-3xs);
  font-size: var(--text-sm);
  line-height: 1.5;
  color: var(--color-ink-2);
}

.banner__timeout {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-xs);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-warn-text);
}

/* 超时提示小图标 13px：原型 1:1，不上新档 */
.banner__timeout .icon {
  width: 13px;
  height: 13px;
}
</style>
