<script lang="ts" setup>
/**
 * 消息中心 · 四分类入口宫格（原型 c-message.html `.msg-cat-panel` / `.quick-grid` / `.cat`）。
 *
 * props: modelValue —— 当前选中分类（null = 未选）；active —— 内部用；
 *       badges —— 分类未读数（key=CatKey，值>0 时右上角显示数字角标，口径 30 §9.9）
 * emits: update:modelValue、pick(key) —— 点某一格（在线客服由页面给「后续版本」提示）
 * 依赖：共享 `.icon`；`.msg-cat-panel` / `.cat*` 为组件私有。
 */
import { handleControlKeydown, handleControlKeyup } from '@/composables/use-control-keyboard'

defineOptions({ name: 'MsgCatGrid' })

withDefaults(defineProps<{ active?: string | null, badges?: Record<string, number> }>(), {
  active: null,
  badges: () => ({}),
})

const emit = defineEmits<{
  'update:modelValue': [key: string | null]
  'pick': [key: ICat['key']]
}>()

interface ICat {
  key: 'order' | 'activity' | 'system' | 'service'
  label: string
  icon: string
}

/** 四分类入口（真机 message.png：订单服务/活动通知/系统通知/在线客服） */
const CATS: ICat[] = [
  { key: 'order', label: '订单服务', icon: '/static/proto/icons/msg-cat-order-accent.svg' },
  { key: 'activity', label: '活动通知', icon: '/static/proto/icons/msg-cat-activity-accent.svg' },
  { key: 'system', label: '系统通知', icon: '/static/proto/icons/msg-cat-system-accent.svg' },
  { key: 'service', label: '在线客服', icon: '/static/proto/icons/msg-cat-service-accent.svg' },
]

function tap(key: ICat['key']) {
  emit('pick', key)
}

function activate(event: KeyboardEvent, key: ICat['key']) {
  handleControlKeydown(event, () => tap(key))
}

function activateOnKeyup(event: KeyboardEvent, key: ICat['key']) {
  handleControlKeyup(event, () => tap(key))
}
</script>

<template>
  <view class="msg-cat-panel">
    <view class="quick-grid">
      <view
        v-for="c in CATS"
        :key="c.key"
        class="cat"
        :class="[`cat--${c.key}`, { 'cat--on': active === c.key }]"
        role="button"
        tabindex="0"
        :aria-pressed="active === c.key"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="tap(c.key)"
        @keydown="activate($event, c.key)"
        @keyup="activateOnKeyup($event, c.key)"
      >
        <view class="cat__disc">
          <image class="cat__icon" :src="c.icon" mode="aspectFit" />
          <text v-if="(badges[c.key] || 0) > 0" class="cat__badge">{{ badges[c.key] }}</text>
        </view>
        <text class="cat__label">{{ c.label }}</text>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-message.html <style>（组件私有；圆盘 54 按原型） */
.msg-cat-panel {
  margin: 0 var(--page-gutter);
  padding: var(--space-md) var(--space-sm);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.cat {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  align-items: center;
  padding: 0;
  font-size: var(--text-md);
  font-weight: 500;
  color: var(--color-ink);
}

.cat:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}

.cat__disc {
  position: relative;
  display: grid;
  place-items: center;
  width: 54px;
  height: 54px;
  color: var(--color-accent);
  /* 四宫格统一翠绿体系（§1.4.7）；2026-11-21 取消渐变：圆底浅绿纯色 */
  background: var(--color-icon-green-bg);
  border-radius: 50%;
}

/* 分类未读角标（30 §9.9）：颜色与 tabbar badge 同源 --color-alert-text */
.cat__badge {
  position: absolute;
  top: calc(-1 * var(--space-3xs));
  right: calc(-1 * var(--space-3xs));
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: var(--icon-sm);
  height: var(--icon-sm);
  padding: 0 var(--space-3xs);
  font-size: var(--text-2xs);
  line-height: 1;
  color: var(--color-paper);
  background: var(--color-alert-text);
  border-radius: var(--radius-pill);
}

.cat--on .cat__disc {
  box-shadow: 0 0 0 2px var(--color-accent);
}

.cat__icon {
  width: 26px;
  height: 26px;
}
</style>
