<script lang="ts" setup>
/**
 * 我的 · 资料头：头像 + 昵称 + 等级 + 客服/设置。
 * props：nickname 昵称（未登录取原型占位）、avatar 头像（可为空）
 * emits：avatar（未登录时由页面跳登录）、service、settings
 */
defineProps<{ nickname: string, avatar?: string }>()
const emit = defineEmits<{ avatar: [], service: [], settings: [] }>()
</script>

<template>
  <header class="page-head page-head--fixed">
    <view class="head-top">
      <view class="head-avatar" aria-label="用户头像" hover-class="press-hover" :hover-stay-time="80" @tap="emit('avatar')">
        <image class="head-avatar__img" :src="avatar || '/static/images/default-avatar.png'" mode="aspectFill" />
      </view>
      <view class="head-id">
        <view class="head-name">
          {{ nickname }}
        </view>
        <view class="head-level">
          一星用户
        </view>
      </view>
      <view class="head-actions">
        <view class="head-icon-action" hover-class="press-hover" :hover-stay-time="80" @tap="emit('service')">
          <image class="icon" src="/static/proto/icons/i-service-ink2.svg" mode="aspectFit" />
          <text>客服</text>
        </view>
        <view class="head-icon-action" hover-class="press-hover" :hover-stay-time="80" @tap="emit('settings')">
          <image class="icon" src="/static/proto/icons/i-settings-ink2.svg" mode="aspectFit" />
          <text>设置</text>
        </view>
      </view>
    </view>
  </header>
</template>

<style lang="scss" scoped>
.head-top {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.head-avatar {
  flex: none;
  display: grid;
  place-items: center;
  width: 72px; /* 原型 .head-avatar 72×72（--geo-avatar-lg 为 80，按原型 1:1） */
  height: 72px;
  overflow: hidden;
  background: var(--color-accent-mid);
  border-radius: 50%;
  transition:
    transform var(--dur-micro) var(--ease-out),
    color var(--dur-micro) var(--ease-out);

  .head-avatar__img {
    width: 100%;
    height: 100%;
  }
}

.head-id {
  flex: 1;
  min-width: 0;
}

.head-name {
  overflow: hidden;
  font-size: var(--text-title-xl);
  font-weight: 800;
  letter-spacing: -0.01em;
  color: var(--color-ink);
  white-space: nowrap;
  text-overflow: ellipsis;
}

.head-level {
  display: inline-flex;
  align-items: center;
  margin-top: var(--space-2xs);
  padding: var(--space-3xs) var(--space-sm);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-accent-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-accent-mid);
  border-radius: var(--radius-pill);
}

.head-actions {
  flex: none;
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.head-icon-action {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
  padding: 1px 6px;
  font-size: var(--text-2xs);
  color: var(--color-ink-2);
  transition:
    transform var(--dur-micro) var(--ease-out),
    color var(--dur-micro) var(--ease-out);

  .icon {
    width: var(--icon-lg);
    height: var(--icon-lg);
  }

  &:active {
    transform: scale(0.94);
  }
}

@media (hover: hover) {
  .head-icon-action:hover {
    color: var(--color-accent-deep);
  }
}
</style>
