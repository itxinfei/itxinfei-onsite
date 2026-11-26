<script setup lang="ts">
/**
 * 技师管理 · 招募技师弹窗（39 §4「新增技师」）。
 *
 * 姓名/手机号校验规则随表单一起放在组件内，通过校验才回传；
 * 接口调用与成功提示留在页面。
 *
 * props modelValue / submitting
 * emits update:modelValue / submit({name, mobile})
 */
import { reactive, ref, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'

defineOptions({ name: 'TherapistHireDialog' })

const props = defineProps<{
  modelValue: boolean
  submitting: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  submit: [payload: { name: string, mobile: string }]
}>()

const formRef = ref<FormInstance>()
const form = reactive({ name: '', mobile: '' })
const rules: FormRules = {
  name: [{ required: true, message: '请输入技师姓名', trigger: 'blur' }],
  mobile: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
}

watch(() => props.modelValue, (open) => {
  if (!open)
    return
  form.name = ''
  form.mobile = ''
})

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  }
  catch {
    return
  }
  emit('submit', { name: form.name, mobile: form.mobile })
}
</script>

<template>
  <el-dialog :model-value="props.modelValue" title="招募技师" width="440px" @update:model-value="emit('update:modelValue', $event)">
    <el-alert
      type="info"
      :closable="false"
      show-icon
      title="填写技师姓名与手机号发起招募，技师确认后绑定至本商户。"
      class="hire-tip"
    />
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="form.name" placeholder="技师真实姓名" />
      </el-form-item>
      <el-form-item label="手机号" prop="mobile">
        <el-input v-model="form.mobile" placeholder="技师手机号" maxlength="11" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">
        取消
      </el-button>
      <el-button type="primary" :loading="props.submitting" :disabled="props.submitting" @click="handleSubmit">
        发起招募
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.hire-tip {
  margin-bottom: var(--space-md);
}
</style>
