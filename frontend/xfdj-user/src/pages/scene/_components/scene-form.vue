<script lang="ts" setup>
/**
 * 场景页 · 场景补充信息（按 scene_type 切换表单；原型 c-scene.html `[data-form]` 五段）。
 *
 * props: scene（当前 scene_type '1'..'5'）、desc（「其他」描述文本，≤30 字）
 * emits: update:desc —— textarea 输入回传（已截断 30 字）
 * 依赖：共享 `.section--panel` / `.sec-label` / `.req` / `.opt` / `.input` / `textarea.input`。
 */
defineOptions({ name: 'SceneForm' })

withDefaults(defineProps<{ scene?: string, desc?: string }>(), { scene: '1', desc: '' })
const emit = defineEmits<{ 'update:desc': [value: string] }>()

/** 原型口径：描述上限 30 字（sys_config scene_desc_max_len） */
const MAX_LEN = 30

function onInput(e: any) {
  const value: string = e.detail?.value ?? ''
  emit('update:desc', value.length > MAX_LEN ? value.slice(0, MAX_LEN) : value)
}
</script>

<template>
  <section class="section section--panel" aria-label="场景补充信息">
    <view class="sec-label">
      场景补充信息
    </view>

    <!-- 家庭上门：无需补充 -->
    <view v-show="scene === '1'" class="scene-form">
      <view class="scene-note">
        <image class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
        <text class="scene-note__text">常规住宅场景，按默认地址上门，无需补充额外信息。</text>
      </view>
    </view>

    <!-- 酒店上门 -->
    <view v-show="scene === '2'" class="scene-form">
      <view class="form-block">
        <view class="field-label">
          <text>酒店名称</text><text class="req">*</text>
        </view>
        <input class="input" type="text" placeholder="请输入酒店名称" aria-label="酒店名称">
      </view>
      <view class="form-block">
        <view class="field-label">
          <text>房间号</text><text class="req">*</text>
        </view>
        <input class="input" type="text" placeholder="请输入房间号" aria-label="房间号">
      </view>
      <view class="form-block">
        <view class="field-label">
          <text>入住时间</text><text class="opt">选填</text>
        </view>
        <input class="input" type="text" placeholder="如：18:00 后入住" aria-label="入住时间">
      </view>
    </view>

    <!-- 写字楼 -->
    <view v-show="scene === '3'" class="scene-form">
      <view class="form-block">
        <view class="field-label">
          <text>公司名称</text><text class="req">*</text>
        </view>
        <input class="input" type="text" placeholder="请输入公司名称" aria-label="公司名称">
      </view>
      <view class="form-block">
        <view class="field-label">
          <text>楼层 / 工号</text><text class="req">*</text>
        </view>
        <input class="input" type="text" placeholder="如：18 楼 · 工号 1024" aria-label="楼层工号">
      </view>
    </view>

    <!-- 医院·康复 -->
    <view v-show="scene === '4'" class="scene-form">
      <view class="form-block">
        <view class="field-label">
          <text>科室 / 病区</text><text class="req">*</text>
        </view>
        <input class="input" type="text" placeholder="请输入科室或病区" aria-label="科室病区">
      </view>
      <view class="form-block">
        <view class="field-label">
          <text>床号</text><text class="opt">选填</text>
        </view>
        <input class="input" type="text" placeholder="如有请填写床号" aria-label="床号">
      </view>
    </view>

    <!-- 其他 -->
    <view v-show="scene === '5'" class="scene-form">
      <view class="form-block">
        <view class="field-label">
          <text>场景描述</text><text class="req">*</text><text class="opt">≤{{ MAX_LEN }} 字</text>
        </view>
        <textarea class="input" placeholder="请简要描述服务场景" aria-label="场景描述" :value="desc" @input="onInput" />
        <view class="scene-count">
          {{ desc.length || 0 }} / {{ MAX_LEN }} 字
        </view>
      </view>
    </view>
  </section>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-scene.html <style>（组件私有） */
.scene-form {
  margin-top: var(--space-sm);
}

.form-block {
  margin-bottom: var(--space-md);
}

.field-label {
  display: flex;
  gap: var(--space-2xs);
  align-items: center;
  margin-bottom: var(--space-2xs);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}

.field-label .req {
  color: var(--color-alert);
}

.field-label .opt {
  margin-left: auto;
  font-size: var(--text-xs);
  font-weight: 500;
  color: var(--color-muted);
}

.form-block .input {
  min-height: var(--control-h);
}

.scene-note {
  display: flex;
  gap: var(--space-sm);
  align-items: flex-start;
  padding: var(--space-md);
  color: var(--color-accent-ink);
  background: var(--color-accent-soft-2);
  border-radius: var(--radius-sm);
}

.scene-note .icon {
  flex: none;
  width: var(--icon-md);
  height: var(--icon-md);
  margin-top: var(--space-3xs);
}

.scene-note__text {
  font-size: var(--text-sm);
  line-height: 1.5;
}

.scene-count {
  display: flex;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
  justify-content: flex-end;
}
</style>
