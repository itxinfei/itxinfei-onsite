<script lang="ts" setup>
/**
 * 紧急联系人页 · 单个联系人卡（原型 c-emergency-contact.html `.contact-card`）。
 *
 * props: contact —— { id, name, rel, phone, isDefault, avatar }
 * emits: edit / makeDefault / remove —— 三个操作钮各自回给页面
 * 依赖：共享 `.btn` / `.btn--sm` / `.btn--quiet` / `.btn--danger`；`.contact-card*` 为组件私有。
 */
import { handleControlKeydown, handleControlKeyup } from '@/composables/use-control-keyboard'

defineOptions({ name: 'ContactCard' })

defineProps<{ contact: IContactCard }>()

const emit = defineEmits<{
  edit: []
  makeDefault: []
  remove: []
}>()

interface IContactCard {
  id: string
  name: string
  rel: string
  phone: string
  isDefault: boolean
  avatar: string
}
</script>

<template>
  <view class="contact-card">
    <view class="contact-card__top">
      <view class="contact-card__avatar">
        <image class="contact-card__img" :src="contact.avatar" mode="aspectFill" />
      </view>
      <view class="contact-card__identity">
        <view class="contact-card__name">
          <text class="contact-card__name-text">{{ contact.name }} · {{ contact.rel }}</text>
          <view v-if="contact.isDefault" class="contact-card__default">
            <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
            <text>默认</text>
          </view>
        </view>
        <view class="contact-card__rel">
          {{ contact.isDefault ? '默认联系人' : '紧急联系人' }}
        </view>
      </view>
    </view>
    <view class="contact-card__phone">
      {{ contact.phone }}
    </view>
    <view class="contact-card__actions">
      <view
        class="btn btn--sm"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="emit('edit')"
        @keydown="handleControlKeydown($event, () => emit('edit'))"
        @keyup="handleControlKeyup($event, () => emit('edit'))"
      >
        <text>编辑</text>
      </view>
      <view
        class="btn btn--sm"
        :class="{ 'btn--quiet': contact.isDefault }"
        role="button"
        :tabindex="contact.isDefault ? -1 : 0"
        :aria-disabled="contact.isDefault"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="emit('makeDefault')"
        @keydown="handleControlKeydown($event, () => emit('makeDefault'))"
        @keyup="handleControlKeyup($event, () => emit('makeDefault'))"
      >
        <text>{{ contact.isDefault ? '已是默认' : '设为默认' }}</text>
      </view>
      <view
        class="btn btn--sm btn--danger"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="emit('remove')"
        @keydown="handleControlKeydown($event, () => emit('remove'))"
        @keyup="handleControlKeyup($event, () => emit('remove'))"
      >
        <text>删除</text>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-emergency-contact.html <style>（组件私有；头像 44 按原型） */
.contact-card {
  position: relative;
  overflow: hidden;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.contact-card__top {
  display: flex;
  gap: var(--space-sm);
  align-items: center;
}

.contact-card__avatar {
  flex: none;
  width: 44px;
  height: 44px;
  overflow: hidden;
  background: var(--color-accent-mid);
  border-radius: 50%;
}

.contact-card__img {
  display: block;
  width: 100%;
  height: 100%;
}

.contact-card__identity {
  flex: 1;
  min-width: 0;
}

.contact-card__name {
  display: flex;
  gap: var(--space-2xs);
  align-items: center;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.contact-card__name-text {
  min-width: 0;
  overflow-wrap: anywhere;
}

.contact-card__rel {
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.contact-card__default {
  display: inline-flex;
  flex: none;
  gap: var(--space-2xs);
  align-items: center;
  margin-left: auto;
  height: 24px;
  padding: 0 var(--space-xs);
  font-size: var(--text-2xs);
  font-weight: 700;
  color: var(--color-on-accent);
  background: var(--color-accent);
  border-radius: var(--radius-pill);

  .icon {
    width: 12px;
    height: 12px;
  }
}

.contact-card__phone {
  margin-top: var(--space-sm);
  font-family: var(--font-num);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
  letter-spacing: 0.02em;
}

.contact-card__actions {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-sm);

  .btn {
    flex: 1;
    min-width: 0;
    min-height: var(--control-h-touch);
    font-size: var(--text-sm);
  }

  .btn[aria-disabled='true'] {
    opacity: 0.6;
    pointer-events: none;
  }

  .btn:focus-visible {
    outline: var(--space-3xs) solid var(--color-focus);
    outline-offset: var(--space-3xs);
  }
}
</style>
