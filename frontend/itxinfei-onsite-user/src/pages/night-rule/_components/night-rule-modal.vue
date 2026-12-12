<script lang="ts" setup>
/**
 * 夜间规则页 · 夜间服务提示模态（原型 c-night-rule.html `.modal-scrim` / `.modal`）。
 *
 * emits: close —— 右上关闭；daytime —— 改约白天；continue —— 继续预约；note —— 点安全提示行
 * 依赖：共享 `.btn` / `.btn--primary` / `.head-icon`；本组件的 `.modal*` 为组件私有。
 * 注：uni-app `<view>` 不可聚焦，原型 <button> 的焦点圈定未复刻（交付说明已记录）。
 */
defineOptions({ name: 'NightRuleModal' })

const emit = defineEmits<{
  close: []
  daytime: []
  continue: []
  note: []
}>()
</script>

<template>
  <view class="modal-scrim" aria-hidden="true" />
  <view
    class="modal"
    role="dialog"
    aria-modal="true"
    aria-labelledby="nightRuleTitle"
  >
    <view class="modal__head">
      <text class="modal__moon" aria-hidden="true">
        <svg viewBox="0 0 24 24" fill="none">
          <path d="M20.5 14.3A8.5 8.5 0 0 1 9.7 3.5a8.5 8.5 0 1 0 10.8 10.8Z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" />
        </svg>
      </text>
      <text id="nightRuleTitle" class="modal__title">夜间服务提示</text>
      <view
        class="modal__close head-icon head-icon--chip"
        aria-label="关闭弹窗"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="emit('close')"
      >
        <image class="icon" src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" />
      </view>
    </view>

    <view class="modal__body">
      <view class="modal__row">
        <text class="modal__ic" aria-hidden="true">
          <svg viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="1.6" />
            <path d="M12 7.5V12l3 2" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" />
          </svg>
        </text>
        <view>
          <text class="modal__text">订单时间 <text class="modal__em">22:30-00:30</text>，处于<text class="modal__em">夜间服务时段</text>（22:00-09:00）。</text>
        </view>
      </view>

      <text class="modal__text">夜间服务需额外加收<text class="modal__em">夜间服务费</text>，按平台夜间规则收取，用于夜间安全运营与报警响应。</text>

      <text class="modal__fee">夜间加收：<text class="modal__fee-em">按平台夜间规则加收</text>，金额以下单试算为准</text>

      <view class="modal__div" aria-hidden="true" />

      <view
        class="modal__note"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="emit('note')"
      >
        <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M12 3 4 6v6c0 4.2 3.1 7.3 8 9 4.9-1.7 8-4.8 8-9V6l-8-3Z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" />
          <path d="m9.2 11.8 2 2 3.6-4" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <text class="modal__note-text">夜间一键报警服务期间全程可用 · 平台夜间值班就位</text>
      </view>
    </view>

    <view class="modal__foot">
      <view class="btn" hover-class="press-hover" :hover-stay-time="80" @tap="emit('daytime')">
        <text>改约白天</text>
      </view>
      <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="emit('continue')">
        <text>继续预约</text>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-night-rule.html <style> 16-65 行（组件私有；弹窗宽 340 等按原型） */
.modal-scrim {
  position: fixed;
  inset: 0;
  z-index: var(--z-modal);
  background: oklch(22% 0.02 260 / 0.58);
  backdrop-filter: blur(1px);
}

.modal {
  position: fixed;
  top: 50%;
  left: 50%;
  z-index: calc(var(--z-modal) + 1);
  width: min(340px, calc(100vw - 40px));
  padding: 0;
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lift);
  transform: translate(-50%, -50%);
  animation: modal-in var(--dur-long) var(--ease-out) both;
}

@keyframes modal-in {
  from {
    opacity: 0;
    transform: translate(-50%, -46%) scale(0.96);
  }

  to {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1);
  }
}

@media (prefers-reduced-motion: reduce) {
  .modal {
    animation: none;
  }
}

.modal__head {
  display: flex;
  gap: var(--space-sm);
  align-items: center;
  padding: var(--space-md) var(--space-md) var(--space-xs);
}

.modal__moon {
  display: grid;
  flex: none;
  place-items: center;
  width: 34px;
  height: 34px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft-2);
  border-radius: var(--radius-sm);
}

.modal__moon svg {
  width: var(--icon-md);
  height: var(--icon-md);
}

.modal__title {
  /* 原型为 h2，走 base.css 标题行高/字距；text 不继承，显式补齐 */
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink-deep);
  letter-spacing: var(--tracking-display);
  line-height: var(--leading-tight);
}

/* 原型 .modal__close 为 .head-icon 的 chip 变体（page-head 之外，局部声明） */
.head-icon--chip {
  margin-left: auto;
  background: var(--color-paper-3);
}

.modal__close .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}

.modal__body {
  padding: var(--space-xs) var(--space-md) var(--space-md);
}

.modal__text {
  display: block;
  font-size: var(--text-md);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

.modal__em {
  font-weight: 700;
  color: var(--color-ink-deep);
}

.modal__row {
  display: flex;
  gap: var(--space-xs);
  align-items: center;
  margin-top: var(--space-sm);
}

.modal__row .modal__ic {
  flex: none;
  margin-top: var(--space-3xs);
  color: var(--color-warn);
}

.modal__row .modal__ic svg {
  width: var(--icon-sm);
  height: var(--icon-sm);
}

.modal__fee {
  display: block;
  margin-top: var(--space-sm);
  padding: var(--space-sm) var(--space-md);
  /* 原型 .modal__body p（0,1,1）覆盖 .modal__fee（0,1,0）：字号/行高/颜色取 14·1.6·ink-2 */
  font-size: var(--text-md);
  font-weight: 600;
  line-height: var(--leading-body);
  color: var(--color-ink-2);
  background: var(--color-accent-soft-2);
  border-radius: var(--radius-sm);
}

.modal__fee-em {
  color: var(--color-alert);
}

.modal__div {
  height: 1px;
  margin: var(--space-sm) 0;
  background: var(--color-rule);
  border: 0;
}

.modal__note {
  display: flex;
  gap: var(--space-2xs);
  align-items: flex-start;
  padding: var(--space-xs) var(--space-sm);
  font-size: var(--text-xs);
  line-height: 1.5;
  color: var(--color-ink-2);
  background: var(--color-paper-2);
  border-radius: var(--radius-xs);
}

.modal__note svg {
  flex: none;
  width: var(--icon-sm);
  height: var(--icon-sm);
  margin-top: var(--space-3xs);
  color: var(--color-accent-deep);
}

.modal__foot {
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
  padding: 0 var(--space-md) var(--space-md);
}

.modal__foot .btn {
  width: 100%;
  min-height: 44px;
  font-size: var(--text-md);
}
</style>
