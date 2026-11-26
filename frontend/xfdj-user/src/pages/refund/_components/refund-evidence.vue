<script lang="ts" setup>
/**
 * 退款页 · 举证上传（选填，最多 9 张；M1 未接真实上传）。
 *
 * props: count（已上传张数，默认 0）
 * emits: upload —— 点「+」
 * 依赖：共享 `.section--panel` / `.sec-label` / `.sec-hint` / `.upload-grid` / `.upload-tile`。
 */
defineOptions({ name: 'RefundEvidence' })

withDefaults(defineProps<{ count?: number, max?: number }>(), { count: 0, max: 9 })
const emit = defineEmits<{ upload: [] }>()
</script>

<template>
  <section class="section section--panel" aria-label="举证上传">
    <view class="sec-label">
      举证上传<text class="sec-hint">选填 · 最多 {{ max }} 张</text>
    </view>
    <view class="upload-grid">
      <view
        v-for="i in count"
        :key="i"
        class="upload-tile"
      />
      <view
        class="upload-tile upload-tile--add"
        aria-label="上传举证图片（JPG/PNG，单张 ≤10MB）"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="emit('upload')"
      >
        <image class="icon" src="/static/proto/icons/i-plus-accent.svg" mode="aspectFit" />
      </view>
    </view>
  </section>
</template>
