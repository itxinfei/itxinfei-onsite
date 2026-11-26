<script lang="ts" setup>
import { ref, watch } from 'vue'

/**
 * 退款申请弹窗：原因必填（≤500 字），提交动作由页面接 API。
 * props：visible 是否展示
 * emits：close 关闭、submit 提交（带去空白后的原因文本）
 */
const props = defineProps<{ visible: boolean }>()

const emit = defineEmits<{ close: [], submit: [reason: string] }>()

const reason = ref('')

// 每次打开都清空上次输入，避免二次申请残留旧原因
watch(() => props.visible, (v) => {
  if (v)
    reason.value = ''
})

function onClose() {
  emit('close')
}

function onSubmit() {
  emit('submit', reason.value.trim())
}
</script>

<template>
  <view v-if="visible" class="modal-mask" @tap="onClose">
    <view class="modal-content" @tap.stop>
      <text class="modal-title">申请退款</text>
      <textarea
        v-model="reason"
        class="modal-textarea"
        placeholder="请输入退款原因（必填）"
        :maxlength="500"
      />
      <view class="modal-actions">
        <view class="btn btn--quiet" @tap="onClose" hover-class="press-hover" :hover-stay-time="80">
          取消
        </view>
        <view class="btn btn--block-primary" @tap="onSubmit" hover-class="press-hover" :hover-stay-time="80">
          提交申请
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.modal-mask {
  position: fixed;
  inset: 0;
  z-index: var(--z-modal);
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.5);
}

.modal-content {
  /* fixed 视口弹窗不用 rpx（宽窗口会随视口放大失真），300px 上限并留出两侧 lg 间距 */
  width: min(300px, calc(100vw - var(--space-lg) * 2));
  padding: var(--space-lg);
  background: var(--color-paper);
  border-radius: var(--radius-card);
}

.modal-title {
  font-size: var(--text-base);
  font-weight: 600;
  color: var(--color-ink);
  text-align: center;
}

.modal-textarea {
  width: 100%;
  height: 100px;
  margin-top: var(--space-sm);
  padding: var(--space-snug);
  font-size: var(--text-sm);
  background: var(--color-page-bg);
  border-radius: var(--radius-2xs);
}

.modal-actions {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-md);
}

.modal-actions .btn {
  flex: 1;
  padding: var(--space-snug) 0;
  font-size: var(--text-md);
  text-align: center;
  border-radius: var(--radius-pill);
}
</style>
