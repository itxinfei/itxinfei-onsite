<script setup lang="ts">
/**
 * 紧急联系人 · 新增 / 编辑表单（emergency 页私有子组件，08 §5.28 C 端 5 接口）
 * 用途：emergency 页在「列表 ↔ 表单」间切换，新增与编辑共用同一视图。
 * props：visible 是否展示；editingId 有值 = 编辑态；initialName/initialRelationship 编辑回填。
 * emits：close 取消并回到列表；submit 校验通过后提交（父页调接口 + toast）；invalid 校验失败文案（父页 toast）。
 * 依赖令牌：间距/字号/圆角/色值全部走 tokens，几何复用共享类 .form-row / .input。
 */
import { reactive, ref, watch } from 'vue'
import type { EmergencyContactFormPayload } from '@/api/safety'
import { RELATIONSHIP_MAP } from '@/api/safety'
import { handleControlKeydown, handleControlKeyup } from '@/composables/use-control-keyboard'

const props = withDefaults(
  defineProps<{
    visible: boolean
    /** 有值 = 编辑该联系人；空 = 新增 */
    editingId?: string
    initialName?: string
    /** -1 = 未选择（新增态默认值） */
    initialRelationship?: number
    locked?: boolean
  }>(),
  { editingId: '', initialName: '', initialRelationship: -1, locked: false },
)

const emit = defineEmits<{
  close: []
  submit: [payload: EmergencyContactFormPayload]
  invalid: [message: string]
}>()

/** 关系选项（07 §2 emergency_contact.relationship：0其他/1父母/2配偶/3子女/4兄弟姐妹/5朋友） */
const REL_OPTIONS = Object.entries(RELATIONSHIP_MAP).map(([value, label]) => ({
  value: Number(value),
  label,
}))

/** 手机号口径与后端一致（EmergencyContactUpdateReq @Pattern） */
const MOBILE_RE = /^1[3-9]\d{9}$/

const name = ref('')
const relationship = ref(-1)
const mobile = ref('')
const errors = reactive({ name: '', relationship: '', mobile: '' })

watch(
  () => props.visible,
  (v) => {
    if (!v)
      return
    name.value = props.initialName ?? ''
    relationship.value = props.initialRelationship ?? -1
    // 列表仅下发脱敏手机号，编辑态不回填、不填即不改（UpdateReq 非空字段才更新）
    mobile.value = ''
    errors.name = ''
    errors.relationship = ''
    errors.mobile = ''
  },
)

/** 关系选择：动作面板（工程内无 picker 先例，沿用 uni 原生面板，零新增样式） */
function pickRelationship() {
  if (props.locked)
    return
  uni.showActionSheet({
    itemList: REL_OPTIONS.map(o => o.label),
    success: (res) => {
      relationship.value = REL_OPTIONS[res.tapIndex].value
      errors.relationship = ''
    },
  })
}

function validate(): boolean {
  errors.name = name.value.trim() ? '' : '请填写联系人姓名'
  errors.relationship = relationship.value >= 0 ? '' : '请选择关系'
  const m = mobile.value.trim()
  if (!m)
    errors.mobile = props.editingId ? '' : '请填写手机号'
  else
    errors.mobile = MOBILE_RE.test(m) ? '' : '请填写正确的 11 位手机号'
  return !errors.name && !errors.relationship && !errors.mobile
}

function handleSubmit() {
  if (props.locked)
    return
  if (name.value.trim().length > 32) {
    emit('invalid', '姓名最多 32 个字符')
    return
  }
  if (!validate()) {
    emit('invalid', '请检查表单填写')
    return
  }
  const m = mobile.value.trim()
  if (props.editingId) {
    // 编辑态留空 = 不改手机号（后端 UpdateReq 非空字段才更新）
    emit('submit', {
      mode: 'update',
      id: props.editingId,
      data: {
        contactName: name.value.trim(),
        relationship: relationship.value,
        contactMobile: m || undefined,
      },
    })
    return
  }
  emit('submit', {
    mode: 'create',
    data: {
      contactName: name.value.trim(),
      relationship: relationship.value,
      contactMobile: m,
    },
  })
}

/** 父页底栏「保存」按钮直接调用（校验与错误展示仍内聚在本组件） */
defineExpose({ submit: handleSubmit })
</script>

<template>
  <view v-if="visible" class="contact-form page-body" aria-label="联系人表单">
    <view class="form-row">
      <text class="form-row__label">姓名</text>
      <input
        v-model="name"
        class="input"
        :disabled="locked"
        :maxlength="32"
        placeholder="紧急联系人姓名"
        aria-label="姓名"
        :aria-invalid="!!errors.name"
      >
      <text v-if="errors.name" class="contact-form__error">{{ errors.name }}</text>
    </view>

    <view class="form-row">
      <text class="form-row__label">关系</text>
      <view
        class="input contact-form__select"
        :class="{ 'is-placeholder': relationship < 0 }"
        role="button"
        :tabindex="locked ? -1 : 0"
        :aria-disabled="locked"
        :aria-invalid="!!errors.relationship"
        aria-label="选择关系"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="pickRelationship"
        @keydown="handleControlKeydown($event, pickRelationship)"
        @keyup="handleControlKeyup($event, pickRelationship)"
      >
        <text>{{ relationship < 0 ? '请选择关系' : RELATIONSHIP_MAP[relationship] }}</text>
        <image class="icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" aria-hidden="true" />
      </view>
      <text v-if="errors.relationship" class="contact-form__error">{{ errors.relationship }}</text>
    </view>

    <view class="form-row">
      <text class="form-row__label">手机号</text>
      <input
        v-model="mobile"
        class="input"
        :disabled="locked"
        type="tel"
        :maxlength="11"
        :placeholder="editingId ? '不填则保留原手机号' : '11 位手机号'"
        aria-label="手机号"
        :aria-invalid="!!errors.mobile"
      >
      <text v-if="errors.mobile" class="contact-form__error">{{ errors.mobile }}</text>
      <text v-else-if="editingId" class="form-row__hint">报警短信将发送至该号码</text>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 关系选择行：几何复用共享 .input，仅补布局与占位色（不复制 .input 外观属性） */
.contact-form__select {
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

.contact-form__select:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}

.contact-form__select.is-placeholder {
  color: var(--color-muted);
}

.contact-form__error {
  font-size: var(--text-xs);
  color: var(--color-alert-text);
}
</style>
