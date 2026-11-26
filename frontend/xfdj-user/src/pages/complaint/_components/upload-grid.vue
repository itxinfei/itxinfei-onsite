<script lang="ts" setup>
/**
 * 投诉 · 举证附件（最多 9 张，可删除）。
 * props：uploads 附件列表、max 上限（默认 9）
 * emits：add、remove(index)
 */
import { computed } from 'vue'

const props = defineProps<{ uploads: { src: string }[], max?: number }>()
const emit = defineEmits<{ add: [], remove: [index: number] }>()

const addVisible = computed(() => props.uploads.length < (props.max ?? 9))
</script>

<template>
  <section class="section section--panel rise rise--d3" aria-label="举证附件">
    <view class="sec-label">
      <text>举证附件</text>
      <text class="sec-hint">最多 9 张 · JPG/PNG ≤10MB</text>
    </view>
    <view class="upload-grid" data-uploads>
      <view v-for="(upload, index) in uploads" :key="index" class="upload-tile">
        <image class="upload-tile__img" :src="upload.src" mode="aspectFill" />
        <view class="upload-tile__del" aria-label="删除该附件" @tap="emit('remove', index)" hover-class="press-hover" :hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-close-w.svg" mode="aspectFit" />
        </view>
      </view>
      <view v-if="addVisible" class="upload-tile upload-tile--add" aria-label="上传举证图片（JPG/PNG，单张 ≤10MB）" @tap="emit('add')" hover-class="press-hover" :hover-stay-time="80">
        <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <rect x="3" y="5" width="18" height="14" rx="2" stroke="currentColor" stroke-width="1.6" />
          <circle cx="9" cy="10" r="1.6" stroke="currentColor" stroke-width="1.6" />
          <path d="M4 17l4.5-4 3 2.5L15 12l5 5" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.section--panel {
  padding-inline: var(--space-md);
}

/* 加号图标尺寸（原型 26×26） */
.upload-tile--add svg {
  width: 26px;
  height: 26px;
}

.upload-tile--add,
.upload-tile__del {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.9);
  }
}

@media (hover: hover) {
  .upload-tile--add:hover,
  .upload-tile__del:hover {
    background-color: var(--color-accent-soft);
  }
}
</style>
