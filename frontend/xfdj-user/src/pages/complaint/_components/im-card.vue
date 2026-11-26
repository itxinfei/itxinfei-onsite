<script lang="ts" setup>
/**
 * 投诉 · IM 会话流占位（客服头像 + 三条演示会话 + 输入框）。
 * props：messages 会话消息（dir=in/out）
 * emits：send —— M1 置灰，由页面提示未开放
 */
defineProps<{ messages: { dir: 'in' | 'out', text: string }[] }>()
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
    <view class="im-flow">
      <view
        v-for="(msg, index) in messages"
        :key="index"
        class="im-bubble"
        :class="msg.dir === 'out' ? 'im-bubble--out' : 'im-bubble--in'"
      >
        <text>{{ msg.text }}</text>
      </view>
    </view>
    <view class="im-foot">
      <input class="input" type="text" placeholder="输入消息…" aria-label="会话输入">
      <view class="btn btn--primary" aria-disabled="true" @tap="emit('send')" hover-class="press-hover" :hover-stay-time="80">
        <text>发送</text>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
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
