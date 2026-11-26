<script lang="ts" setup>
/**
 * 验收页「安全与服务」卡：说明文案 + 安全工单 / 行程分享两个次级按钮。
 * emits：safeOrder() 转安全工单；share() 行程分享（服务中可用）。
 * 依赖令牌：全局 .btn（controls.scss），本卡只加图标尺寸与等分。
 */
defineOptions({ name: 'ConfirmSafeCard' })

const emit = defineEmits<{
  (e: 'safeOrder'): void
  (e: 'share'): void
}>()
</script>

<template>
  <section class="safe-card">
    <view class="safe-card__title">
      <image class="icon" src="/static/proto/icons/i-guarantee-insurance-muted.svg" mode="aspectFit" />
      安全与服务
    </view>
    <text class="safe-card__desc">如遇紧急情况将转客服/安全工单处理，并短信通知紧急联系人</text>
    <view class="safe-actions">
      <view class="btn" hover-class="press-hover" :hover-stay-time="80" @tap="emit('safeOrder')">
        安全工单
      </view>
      <view class="btn" hover-class="press-hover" :hover-stay-time="80" @tap="emit('share')">
        行程分享
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.safe-card {
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.safe-card__title {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

/* 标题图标 17px：原型 1:1，介于 --icon-sm/--icon-md 之间，不上新档 */
.safe-card__title .icon {
  width: 17px;
  height: 17px;
  color: var(--color-accent-ink);
}

.safe-card__desc {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  line-height: 1.5;
  color: var(--color-muted);
}

.safe-actions {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.safe-actions .btn {
  flex: 1;
  min-width: 0;
}
</style>
