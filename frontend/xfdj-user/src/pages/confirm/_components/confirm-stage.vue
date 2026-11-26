<script lang="ts" setup>
/**
 * 验收页阶段面板：三块按 stage 显隐（0 待确认 / 1 验收中 / 2 已通过）。
 * props：stage -1|0|1|2；flowRow2Active 第二步是否高亮（stage>=1）。
 * 依赖令牌：--radius-card/--radius-pill/--icon-md/--color-accent-soft。
 */
defineOptions({ name: 'ConfirmStage' })

defineProps<{
  stage: -1 | 0 | 1 | 2
  flowRow2Active: boolean
}>()
</script>

<template>
  <!-- 阶段一：待发起验收（状态 6 · confirm_status=0） -->
  <section v-show="stage === 0" class="stage rise">
    <text class="stage__label">服务完成确认 · 双确认</text>
    <text class="stage__desc">服务流程：待确认 → 服务进行中 → 已完成</text>
    <view class="stage__flow">
      <view class="flow-row is-active">
        <text class="flow-step">1</text>
        <text>确认服务开始</text>
      </view>
      <view class="flow-row" :class="{ 'is-active': flowRow2Active }">
        <text class="flow-step">2</text>
        <text>确认服务结束</text>
        <text class="flow-arrow">›</text>
      </view>
    </view>
  </section>

  <!-- 阶段二：验收中（状态 6a · confirm_status=1） -->
  <section v-show="stage === 1" class="stage rise rise--d1">
    <text class="stage__label">您已发起验收，请完成服务验收</text>
    <text class="stage__desc">确认服务结束后订单进入完成状态，可再去评价</text>
  </section>

  <!-- 阶段三：验收完成（状态 7） -->
  <section v-show="stage === 2" class="stage stage--done rise rise--d2">
    <view class="tick" aria-hidden="true">
      <image class="icon" src="/static/proto/icons/i-48.svg" mode="aspectFit" />
    </view>
    <text class="stage-done__text">验收已通过，订单已完成</text>
    <text class="muted">用户确认 · 已完成</text>
  </section>
</template>

<style lang="scss" scoped>
.stage {
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.stage__label {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.stage__desc {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  line-height: 1.5;
  color: var(--color-muted);
}

.stage__flow {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
}

.flow-row {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.flow-row .flow-step {
  display: inline-grid;
  flex: none;
  place-items: center;
  width: var(--icon-md);
  height: var(--icon-md);
  background: var(--color-accent-soft);
  border-radius: var(--radius-pill);
  color: var(--color-accent-ink);
  font-size: var(--text-2xs);
  font-weight: 700;
}

.flow-row .flow-arrow {
  color: var(--color-muted);
}

.flow-row.is-active .flow-step {
  background: var(--color-accent);
  color: var(--color-on-accent);
}

.flow-row.is-active {
  font-weight: 600;
  color: var(--color-ink);
}

.stage--done {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-xs);
  text-align: center;
}

/* 完成勾圆底 56px、内图标 28px：原型 1:1，刻度表无对应档 */
.stage--done .tick {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  background: var(--color-accent-soft);
  border-radius: 50%;
  color: var(--color-accent-ink);
  animation: tick-pop 420ms cubic-bezier(0.16, 1, 0.3, 1);
}

.stage--done .tick .icon {
  width: 28px;
  height: 28px;
}

.stage-done__text {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

/* 原型 .stage--done p 为块级；vue <text> 默认 inline，需显式块级化 */
.stage--done .muted {
  display: block;
  font-size: var(--text-xs);
  font-weight: 400;
}

@keyframes tick-pop {
  0% {
    transform: scale(0.6);
    opacity: 0;
  }

  60% {
    transform: scale(1.06);
    opacity: 1;
  }

  100% {
    transform: scale(1);
  }
}

@media (prefers-reduced-motion: reduce) {
  .stage--done .tick {
    animation: none;
  }
}
</style>
