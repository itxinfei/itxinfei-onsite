<script lang="ts" setup>
/**
 * 消息中心 · 单条消息行（原型 c-message.html `.msg-card`：语义色圆底图标 + 标题/摘要/时间 + 未读点）。
 *
 * props: type —— 消息类型（决定图标与底色语义类）、title / summary / time / unread
 * emits: open —— 打开通知链接（是否存在链接由页面判断）
 * 依赖：共享 `.icon`；`.msg-card*` 为组件私有。
 */
defineOptions({ name: 'MsgCard' })

type MsgType = 'order' | 'activity' | 'system' | 'ticket' | 'refund'

const TYPE_ICON: Record<MsgType, string> = {
  order: '/static/proto/icons/msg-type-order.svg',
  activity: '/static/proto/icons/msg-type-activity.svg',
  system: '/static/proto/icons/msg-type-system.svg',
  ticket: '/static/proto/icons/msg-type-ticket.svg',
  refund: '/static/proto/icons/msg-type-refund.svg',
}

/** 图标底色语义类（原型 .msg-card__icon--*） */
const TYPE_COLOR: Record<MsgType, string> = {
  order: 'green',
  activity: 'orange',
  system: 'teal',
  ticket: 'blue',
  refund: 'alert',
}

defineProps<{
  type: MsgType
  title: string
  summary: string
  time: string
  unread: boolean
}>()
const emit = defineEmits<{ open: [] }>()
</script>

<template>
  <view
    class="msg-card"
    :class="{ 'is-read': !unread }"
    role="button"
    tabindex="0"
    :aria-label="`${title}，${unread ? '未读' : '已读'}`"
    hover-class="press-hover"
    :hover-stay-time="80"
    @tap="emit('open')"
    @keydown.enter="emit('open')"
    @keydown.space.prevent="emit('open')"
  >
    <view class="msg-card__icon" :class="`msg-card__icon--${TYPE_COLOR[type]}`">
      <image class="msg-card__icon-img" :src="TYPE_ICON[type]" mode="aspectFit" />
    </view>
    <view class="msg-card__body">
      <text class="msg-card__title">{{ title }}</text>
      <text class="msg-card__summary">{{ summary }}</text>
      <text class="msg-card__time">{{ time }}</text>
    </view>
    <view v-if="unread" class="msg-card__dot" />
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-message.html <style>（组件私有；图标圆 40 / 未读点 8 按原型） */
.msg-card {
  display: flex;
  gap: var(--space-sm);
  align-items: flex-start;
  width: 100%;
  padding: var(--space-md) var(--space-sm) var(--space-md) var(--space-xs);
  border-bottom: 1px solid var(--color-rule);
  transition: background-color var(--dur-micro) var(--ease-out);
}

.msg-card__icon {
  display: grid;
  flex: none;
  place-items: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.msg-card__icon-img {
  width: 21px;
  height: 21px;
}

/* 四类语义色统一浅绿底，退款单独走警示浅底（原型口径） */
.msg-card__icon--green,
.msg-card__icon--orange,
.msg-card__icon--teal,
.msg-card__icon--blue {
  background: var(--color-icon-green-bg);
}

.msg-card__icon--alert {
  background: var(--color-alert-soft);
}

.msg-card__body {
  flex: 1;
  min-width: 0;
}

.msg-card__title {
  display: block;
  overflow: hidden;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
  text-overflow: ellipsis;
  white-space: nowrap;
}

.msg-card.is-read .msg-card__title {
  font-weight: 600;
  color: var(--color-ink-2);
}

.msg-card__summary {
  display: -webkit-box;
  margin-top: var(--space-3xs);
  overflow: hidden;
  font-size: var(--text-sm);
  line-height: 1.45;
  color: var(--color-muted);
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.msg-card__time {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.msg-card__dot {
  flex: none;
  width: 8px;
  height: 8px;
  margin-top: var(--space-xs);
  background: var(--color-alert);
  border-radius: 50%;
}
</style>
