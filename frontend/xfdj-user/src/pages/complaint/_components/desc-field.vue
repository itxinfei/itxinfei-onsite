<script lang="ts" setup>
/**
 * 投诉 · 问题描述（字数提示 + 空态告警色）。
 * props：modelValue 描述文本
 * emits：update:modelValue
 */
import { computed } from 'vue'

const props = defineProps<{ modelValue: string }>()
const emit = defineEmits<{ 'update:modelValue': [text: string] }>()

const count = computed(() => `${props.modelValue.length} 字`)
const warn = computed(() => props.modelValue.trim().length === 0)

function onInput(e: any) {
  emit('update:modelValue', e.detail?.value ?? '')
}
</script>

<template>
  <section class="section section--panel rise rise--d2" aria-label="问题描述">
    <view class="sec-label">
      <text>问题描述</text>
      <text class="req">*</text>
    </view>
    <view class="desc-area">
      <textarea class="input" placeholder="请描述具体情况，便于我们更快定位并处理您的问题…" :value="modelValue" @input="onInput" />
      <view class="desc-count">
        <text :class="{ 'is-warn': warn }">{{ count }}</text>
        <text>请如实描述，勿包含个人隐私信息</text>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.section--panel {
  padding-inline: var(--space-md);
}

.desc-area {
  margin-top: var(--space-sm);
}

.desc-area .input {
  /* uni-textarea 框架默认 height:150px，按原型 min-height:96px 显式收敛 */
  height: 96px;
  min-height: 96px;
  padding: var(--space-sm);
  resize: none;
}

/* 原型 textarea 为浏览器默认 inline-block：与下方 .desc-count 之间多出 strut 基线间隙（约 6px），
 * uni-textarea 框架的 display:block 会吃掉这段间隙，此处还原 inline-block 基准。
 * （沿用原页面既有写法，非本轮新增） */
.desc-area :deep(uni-textarea) {
  display: inline-block;
  overflow: hidden;
}

.desc-count {
  margin-top: var(--space-2xs);
  display: flex;
  justify-content: space-between;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.desc-count .is-warn {
  color: var(--color-warn-text);
}
</style>
