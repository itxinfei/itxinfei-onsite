<script lang="ts" setup>
import SosButton from '@/components/SosButton.vue'

/**
 * 安全保障卡（常驻）：平台担保说明 + 一键报警 + 客服工单。
 * props：sosDisabled 报警按钮是否置灰（08 §5.28：仅 status∈[2,5] 可报）
 * emits：ticket 客服工单（当前由页面给提示）
 */
defineProps<{ sosDisabled: boolean }>()

const emit = defineEmits<{ ticket: [] }>()
</script>

<template>
  <view class="safety-card rise rise--d6" aria-label="安全保障">
    <view class="safety-row">
      <view class="safety-icon">
        <svg viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M12 3l7 3v5c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6l7-3Z" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round" /><path d="m9 12 2 2 4-4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" /></svg>
      </view>
      <view class="safety-text">
        <text class="safety-title">平台担保 · 隐私保护 · 轨迹追踪</text>
        <text class="safety-sub">紧急情况可一键报警，全程留痕</text>
      </view>
    </view>
    <view class="safety-actions">
      <SosButton class="btn btn--sos" :disabled="sosDisabled">
        一键报警
      </SosButton>
      <view class="btn btn--quiet" @tap="emit('ticket')" hover-class="press-hover" :hover-stay-time="80">
        客服工单
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.safety-card {
  margin: var(--space-sm) var(--page-gutter) var(--space-xl);
  padding: var(--space-md);
  background: var(--color-card-green);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.safety-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.safety-icon {
  display: grid;
  flex: none;
  place-items: center;
  width: 40px;
  height: 40px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.safety-icon svg {
  width: var(--icon-md);
  height: var(--icon-md);
}

.safety-text {
  flex: 1;
  min-width: 0;
}

.safety-title {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

/* 原型为匿名 div 内的裸 <span>（inline，行盒随父级 16px/1.6 = 25.6），
 * 故此处保持 inline，不能 block，否则 safety-row 高度少 6.4px */
.safety-sub {
  display: inline;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.safety-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.btn--sos {
  font-weight: 700;
  color: var(--color-ink-inverse);
  background: var(--color-alert-strong);
  border-color: transparent;
}
</style>
