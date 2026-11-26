<script lang="ts" setup>
/**
 * 紧急联系人页 · 单个联系人卡（原型 c-emergency-contact.html `.contact-card`）。
 *
 * props: contact —— { id, name, rel, phone, isDefault, avatar }
 * emits: edit / makeDefault / remove —— 三个操作钮各自回给页面
 * 依赖：共享 `.btn` / `.btn--sm` / `.btn--quiet` / `.btn--danger`；`.contact-card*` 为组件私有。
 */
defineOptions({ name: 'ContactCard' })

interface IContactCard {
  id: string
  name: string
  rel: string
  phone: string
  isDefault: boolean
  avatar: string
}

defineProps<{ contact: IContactCard }>()
const emit = defineEmits<{
  edit: []
  makeDefault: []
  remove: []
}>()
</script>

<template>
  <view class="contact-card" :class="{ 'is-default': contact.isDefault }">
    <view class="contact-card__top">
      <view class="contact-card__avatar">
        <image class="contact-card__img" :src="contact.avatar" mode="aspectFill" />
      </view>
      <view>
        <view class="contact-card__name">
          {{ contact.name }} · {{ contact.rel }}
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
      <view class="btn btn--sm" hover-class="press-hover" :hover-stay-time="80" @tap="emit('edit')">
        <text>编辑</text>
      </view>
      <view
        class="btn btn--sm"
        :class="{ 'btn--quiet': contact.isDefault }"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="emit('makeDefault')"
      >
        <text>{{ contact.isDefault ? '已是默认' : '设为默认' }}</text>
      </view>
      <view class="btn btn--sm btn--danger" hover-class="press-hover" :hover-stay-time="80" @tap="emit('remove')">
        <text>删除</text>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-emergency-contact.html <style>（组件私有；头像 44、默认条 4px 等按原型） */
.contact-card {
  position: relative;
  overflow: hidden;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

/* 默认联系人左侧 4px 绿条 + 内边距补偿，保持内容不左移 */
.contact-card.is-default {
  padding-left: calc(var(--space-md) + 6px);
}

.contact-card.is-default::before {
  content: '';
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  width: 4px;
  background: var(--color-accent);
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

.contact-card__name {
  display: flex;
  gap: var(--space-2xs);
  align-items: center;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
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
    min-height: 34px;
    font-size: var(--text-sm);
  }
}
</style>
