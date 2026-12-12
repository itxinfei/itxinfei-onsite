<script setup lang="ts">
/**
 * 设置 · 资料更正申请表单（settings 页私有子组件，08 §2.9 更正权）
 * 用途：提交「手机号 / 姓名 / 其他资料」更正请求，写 audit_queue 人工审核（3 工作日）。
 * props：visible 是否展示。
 * emits：close 取消；submit 校验通过后提交（父页调接口 + toast）；invalid 校验失败文案（父页 toast）。
 * 依赖令牌：间距/字号/圆角/色值走 tokens，几何复用共享类 .form-row / .input。
 */
import { ref, watch } from 'vue'
import type { IProfileEditReq } from '@/api/privacy'
import { PROFILE_EDIT_TYPE_MAP } from '@/api/privacy'

const props = defineProps<{ visible: boolean }>()

const emit = defineEmits<{
  close: []
  submit: [payload: IProfileEditReq]
  invalid: [message: string]
}>()

/** 更正类型选项（07 v1.24：1=手机号 / 2=姓名 / 3=其他资料） */
const EDIT_TYPES = Object.entries(PROFILE_EDIT_TYPE_MAP).map(([value, label]) => ({
  value: Number(value),
  label,
}))

const requestType = ref(-1)
const oldValue = ref('')
const newValue = ref('')
const errors = ref({ type: '', old: '', next: '' })

watch(
  () => props.visible,
  (v) => {
    if (!v)
      return
    requestType.value = -1
    oldValue.value = ''
    newValue.value = ''
    errors.value = { type: '', old: '', next: '' }
  },
)

function pickType() {
  uni.showActionSheet({
    itemList: EDIT_TYPES.map(t => t.label),
    success: (res) => {
      requestType.value = EDIT_TYPES[res.tapIndex].value
      errors.value.type = ''
    },
  })
}

function handleSubmit() {
  const oldV = oldValue.value.trim()
  const newV = newValue.value.trim()
  errors.value.type = requestType.value >= 0 ? '' : '请选择更正类型'
  errors.value.old = oldV ? '' : '请填写原资料'
  errors.value.next = newV ? '' : '请填写新资料'
  if (errors.value.type || errors.value.old || errors.value.next) {
    emit('invalid', '请检查表单填写')
    return
  }
  if (oldV.length > 64 || newV.length > 64) {
    emit('invalid', '资料内容最多 64 个字符')
    return
  }
  // faceVerifyToken：requestType=1/2 后端要求必填，M1 人脸核为 Mock 通道（仅透传不校验），端侧留空
  emit('submit', { requestType: requestType.value, oldValue: oldV, newValue: newV })
}

defineExpose({ submit: handleSubmit })
</script>

<template>
  <view v-if="visible" class="page-body" aria-label="资料更正申请表单">
    <view class="form-row">
      <text class="form-row__label">更正类型</text>
      <view
        class="input edit-form__select"
        :class="{ 'is-placeholder': requestType < 0 }"
        role="button"
        tabindex="0"
        aria-label="选择更正类型"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="pickType"
        @keydown.enter="pickType"
        @keyup.space="pickType"
      >
        <text>{{ requestType < 0 ? '请选择更正类型' : PROFILE_EDIT_TYPE_MAP[requestType] }}</text>
        <image class="icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" aria-hidden="true" />
      </view>
      <text v-if="errors.type" class="edit-form__error">{{ errors.type }}</text>
    </view>

    <view class="form-row">
      <text class="form-row__label">原资料</text>
      <input
        v-model="oldValue"
        class="input"
        :maxlength="64"
        placeholder="当前认证的原资料"
        aria-label="原资料"
        :aria-invalid="!!errors.old"
      >
      <text v-if="errors.old" class="edit-form__error">{{ errors.old }}</text>
    </view>

    <view class="form-row">
      <text class="form-row__label">新资料</text>
      <input
        v-model="newValue"
        class="input"
        :maxlength="64"
        placeholder="更正后的资料"
        aria-label="新资料"
        :aria-invalid="!!errors.next"
      >
      <text v-if="errors.next" class="edit-form__error">{{ errors.next }}</text>
      <text class="form-row__hint">提交后由人工审核，3 个工作日内处置</text>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 选择行：几何复用共享 .input，仅补布局与占位色 */
.edit-form__select {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-xs);
  cursor: pointer;

  text {
    flex: 1 1 auto;
    min-width: 0;
  }

  image {
    flex: none;
    width: var(--icon-sm);
    height: var(--icon-sm);
    color: var(--color-muted);
  }
}

.edit-form__select.is-placeholder {
  color: var(--color-muted);
}

.edit-form__error {
  font-size: var(--text-xs);
  color: var(--color-alert-text);
}
</style>
