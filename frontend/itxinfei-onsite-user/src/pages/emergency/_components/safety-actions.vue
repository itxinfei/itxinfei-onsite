<script lang="ts" setup>
import { handleControlKeydown, handleControlKeyup } from '@/composables/use-control-keyboard'
/**
 * 紧急联系人页 · 安全操作区（原型 c-emergency-contact.html `.safe-stack`：一键报警 + 行程分享）。
 *
 * props: enabled —— 是否有进行中行程（status∈[2,5]）；toast —— 透传给 SosButton 的提示函数
 *         sharePending —— 行程分享请求进行中
 * emits: share —— 点行程分享
 * 依赖：共享组件 SosButton（长按 3s + 后端冷却双防，08 §5.28）；`.safe-stack` / `.share-btn` 组件私有。
 */
defineOptions({ name: 'SafetyActions' })

withDefaults(defineProps<{
  enabled?: boolean
  sharePending?: boolean
  toast?: (msg: string) => void
}>(), { enabled: false, sharePending: false, toast: undefined })

const emit = defineEmits<{ share: [] }>()

function share() {
  emit('share')
}
</script>

<template>
  <view class="safe-stack">
    <SosButton class="sos-btn" :disabled="!enabled" :toast="toast">
      <image class="icon" src="/static/proto/icons/i-guarantee-insurance-muted.svg" mode="aspectFit" />
      一键报警
    </SosButton>
    <view
      class="share-btn"
      :class="{ 'is-disabled': !enabled || sharePending }"
      role="button"
      :tabindex="!enabled || sharePending ? -1 : 0"
      :aria-disabled="!enabled || sharePending"
      :aria-busy="sharePending"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="share"
      @keydown="handleControlKeydown($event, share)"
      @keyup="handleControlKeyup($event, share)"
    >
      <image class="icon" src="/static/proto/icons/i-share.svg" mode="aspectFit" />
      {{ sharePending ? '分享中…' : '行程分享' }}
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-emergency-contact.html <style>（组件私有；按钮 52/46 按原型） */
.safe-stack {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--page-gutter) var(--space-lg);
}

.sos-btn {
  display: flex;
  gap: var(--space-xs);
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 52px;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-inverse);
  background: var(--color-alert);
  border: 0;
  border-radius: var(--radius-card);
  box-shadow: 0 6px 18px -8px oklch(60% 0.18 33 / 0.55);

  .icon {
    width: var(--icon-md);
    height: var(--icon-md);
  }
}

.share-btn {
  display: flex;
  gap: var(--space-xs);
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 46px;
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-card);

  .icon {
    width: 18px;
    height: 18px;
  }
}

/* 无进行中行程（状态域外）置灰，口径同 SosButton */
.share-btn.is-disabled {
  opacity: 0.5;
  pointer-events: none;
}

.share-btn:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}
</style>
