<script lang="ts" setup>
/**
 * 工单 IM 会话流（占位）—— C 端唯一来源。
 *
 * 用途：投诉创建页的会话示意与工单详情页的真实会话位共用；
 *       M1 IM 通道为 STUB（35 #23 `im.phase1_scope=STUB`），发送置灰，仅展示历史消息。
 * props：messages 会话消息（dir=in/out）；empty 无消息时的占位文案（默认「暂无会话消息」）
 * emits：send —— 由页面提示未开放。
 * 依赖令牌：tokens.scss；形态口径 docs/prototypes/c-complaint.html `.im-card`。
 */
defineOptions({ name: 'TicketImCard' })

withDefaults(defineProps<{
  messages?: { dir: 'in' | 'out', text: string }[]
  empty?: string
}>(), {
  messages: () => [],
  empty: '暂无会话消息',
})

const emit = defineEmits<{ send: [] }>()
</script>

<template>
  <section class="im-card rise rise--d5" aria-label="IM 会话流">
    <view class="im-head">
      <view class="avatar" aria-hidden="true">
        <image src="/static/proto/avatars/avatar-w1.jpg" mode="aspectFill" />
      </view>
      <view>
        <text class="im-head__name">心飞客服 · 工单专员</text>
        <text class="im-head__meta">首响 SLA 内 · 在线</text>
      </view>
    </view>
    <view v-if="messages.length" class="im-flow">
      <view
        v-for="(msg, index) in messages"
        :key="index"
        class="im-bubble"
        :class="msg.dir === 'out' ? 'im-bubble--out' : 'im-bubble--in'"
      >
        <text>{{ msg.text }}</text>
      </view>
    </view>
    <text v-else class="im-empty">{{ empty }}</text>
    <view class="im-foot">
      <input class="input" type="text" placeholder="输入消息…" aria-label="会话输入">
      <view class="btn btn--primary" aria-disabled="true" hover-class="press-hover" :hover-stay-time="80" @tap="emit('send')">
        <text>发送</text>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
/* 形态口径：docs/prototypes/c-complaint.html `.im-card` / `.im-*` */
.im-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.im-head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);

  .avatar {
    width: 36px; /* 原型 IM 头像 36×36，1:1 保留 */
    height: 36px;
  }
}

.im-head__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.im-head__meta {
  /* 原型为行内 span：行盒高度取父级 strut（body 1.6×16=25.6），非 xs 行高 */
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.im-empty {
  display: block;
  margin-top: var(--space-md);
  padding: var(--space-lg) 0;
  font-size: var(--text-sm);
  color: var(--color-muted);
  text-align: center;
}

.im-flow {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  margin-top: var(--space-md);
}

.im-bubble {
  max-width: 78%;
  padding: var(--space-sm) var(--space-md);
  font-size: var(--text-sm);
  line-height: 1.5;
  border-radius: var(--radius-card);
}

.im-bubble--in {
  align-self: flex-start;
  color: var(--color-ink);
  background: var(--color-paper-2);
  border-bottom-left-radius: var(--radius-2xs);
}

.im-bubble--out {
  align-self: flex-end;
  color: var(--color-on-accent);
  background: var(--color-accent);
  border-bottom-right-radius: var(--radius-2xs);
}

.im-foot {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-md);

  .input {
    flex: 1;
  }

  .btn {
    flex: none;
  }
}
</style>
