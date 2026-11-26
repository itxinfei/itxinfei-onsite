<script lang="ts" setup>
import type { IActionBtn } from './types'

/**
 * 订单操作区：按钮清单由页面按状态机算出（含 handler），组件只负责网格排版与点击转发。
 * props：buttons 按钮清单（key/label/cls/handler）
 * emits：无（直接调 props 里的 handler，避免组件再维护一份 key→动作映射）
 */
defineProps<{ buttons: IActionBtn[] }>()
</script>

<template>
  <view class="action-card rise rise--d5" aria-label="订单操作">
    <view class="action-grid">
      <view
        v-for="btn in buttons"
        :key="btn.key"
        :class="btn.cls"
        @tap="btn.handler"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        {{ btn.label }}
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.action-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-sm);
}

.action-grid .btn {
  width: 100%;
}

/* .btn--block-primary / .btn--block-warn 由全局 controls.scss 唯一承载 */
</style>
