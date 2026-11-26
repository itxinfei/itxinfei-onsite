<script lang="ts" setup>
/**
 * 投诉 · 工单六态进度（提交 → 受理 → 举证 → 裁决 → 执行 → 关闭）。
 * props：no 工单号、status 当前状态文案、nodes 节点数组
 * emits：无（展示态；接入工单详情接口后由页面注入）
 */
defineProps<{
  no: string
  status: string
  nodes: { state: 'done' | 'now' | 'pending', label: string, time: string }[]
}>()
</script>

<template>
  <section class="progress-card rise rise--d4" aria-label="工单进度">
    <view class="progress-head">
      <text class="progress-head__title">工单 #{{ no }}</text>
      <text class="tag tag--warn">{{ status }}</text>
    </view>
    <view class="progress-track">
      <view
        v-for="(node, index) in nodes"
        :key="index"
        class="pg-node"
        :class="`is-${node.state}`"
      >
        <view v-if="index < nodes.length - 1" class="pg-node__rail" aria-hidden="true" />
        <view class="pg-dot">
          <image v-if="node.state === 'done'" class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
        </view>
        <view class="pg-body">
          <text class="pg-body__label">{{ node.label }}</text>
          <text class="pg-body__time">{{ node.time }}</text>
        </view>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.progress-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.progress-head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);

  .tag--warn {
    margin-left: auto;
  }
}

.progress-head__title {
  /* 原型为 h2，走 base.css 标题行高/字距；text 不继承，显式补齐 */
  font-size: var(--text-md);
  font-weight: 700;
  letter-spacing: var(--tracking-display);
  line-height: var(--leading-tight);
  color: var(--color-ink-deep);
}

.progress-track {
  display: flex;
  flex-direction: column;
  gap: 0;
  margin-top: var(--space-lg);
}

.pg-node {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: var(--space-sm);
}

.pg-node__rail {
  position: absolute;
  top: 24px;
  bottom: -20px;
  left: 11px;
  width: 2px;
  background: var(--color-rule);
}

.pg-dot {
  position: relative;
  z-index: 1;
  flex: none;
  display: grid;
  place-items: center;
  width: 24px;
  height: 24px;
  color: var(--color-muted);
  background: var(--color-paper-3);
  border: 2px solid var(--color-rule-strong);
  border-radius: 50%;

  .icon {
    width: 11px;
    height: 11px;
  }
}

.pg-node.is-done .pg-dot,
.pg-node.is-now .pg-dot {
  color: var(--color-on-accent);
  background: var(--color-accent);
  border-color: var(--color-accent);
}

.pg-node.is-now .pg-dot {
  box-shadow: 0 0 0 4px var(--color-accent-soft);
}

.pg-body {
  flex: 1;
  min-width: 0;
  padding-top: 1px;
}

.pg-body__label {
  display: block;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-deep);
}

.pg-node.is-pending .pg-body__label {
  font-weight: 500;
  color: var(--color-muted);
}

.pg-body__time {
  /* 原型为行内 span：行盒高度取父级 strut（body 1.6×16=25.6），非 2xs 行高 */
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
</style>
