<script lang="ts" setup>
/**
 * 评价页 · 图文评价卡（图片为原型演示占位，M1 未接真实上传）。
 *
 * props: images（图片地址数组）、content（正文）、max（字数上限）
 * emits: add —— 点「+」；remove(index)；update:content —— 输入正文
 * 依赖：共享 `.section--panel` / `.sec-label` / `.sec-hint` / `.upload-grid` / `.upload-tile` / `.input`。
 */
defineOptions({ name: 'ReviewMedia' })

const props = withDefaults(defineProps<{
  images: string[]
  content: string
  max?: number
}>(), { max: 500 })

const emit = defineEmits<{
  add: []
  remove: [index: number]
  'update:content': [value: string]
}>()

function onInput(e: any) {
  const v: string = e.detail?.value ?? ''
  emit('update:content', v.length > props.max ? v.slice(0, props.max) : v)
}
</script>

<template>
  <view class="section--panel" aria-label="图文评价">
    <view class="sec-label">
      <text>图文评价</text><text class="sec-hint">选填</text>
    </view>
    <view class="upload-grid upload-grid--loose">
      <view v-for="(img, i) in images" :key="img" class="upload-tile">
        <image class="upload-tile__img" :src="img" mode="aspectFill" />
        <view
          class="upload-tile__del"
          :aria-label="`删除第 ${i + 1} 张图片`"
          @tap="emit('remove', i)"
          hover-class="press-hover"
          :hover-stay-time="80"
        >
          <image class="icon" src="/static/proto/icons/i-close-w.svg" mode="aspectFit" />
        </view>
      </view>
      <view
        class="upload-tile upload-tile--add"
        aria-label="上传图片（JPG/PNG，单张 ≤10MB）"
        @tap="emit('add')"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        <image class="icon" src="/static/proto/icons/i-plus-accent.svg" mode="aspectFit" />
      </view>
    </view>
    <view class="upload-text">
      <textarea
        class="input"
        :value="content"
        placeholder="说说本次服务体验，帮助更多用户做出选择…"
        :maxlength="max"
        @input="onInput"
      />
      <view class="upload-count">
        <text>{{ content.length }} / {{ max }} 字</text>
        <text>图文评价为选填</text>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 图文评价（原型 .upload-text / .upload-count） */
.upload-text {
  margin-top: var(--space-md);
}

.upload-text .input {
  display: block;
  height: 96px;
  min-height: 96px;
  /* 原型 textarea 为 inline-block，与下方 .upload-count（margin-top 4）之间有
   * 6px 基线间隙，合计 10px；uni-app 组件根为 block，相邻 margin 会折叠，
   * 故此处直接给 10px 保持与原型一致。 */
  margin-bottom: 10px;
  padding: var(--space-sm);
  resize: none;
}

.upload-count {
  display: flex;
  justify-content: space-between;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}
</style>
