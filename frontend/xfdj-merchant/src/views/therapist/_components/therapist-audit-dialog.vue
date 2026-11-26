<script setup lang="ts">
/**
 * 技师管理 · 入驻审核弹窗（39 §4）。
 *
 * 审核结果与驳回原因由本组件持有，每次打开重置为「通过、无原因」；
 * 提交时整体回传，接口调用与成功提示留在页面。
 *
 * props
 * - modelValue / submitting：开关与提交中
 * - target：待审技师（null 时字段留空）
 * emits
 * - update:modelValue / submit({approved, auditRemark})
 */
import { reactive, watch } from 'vue'
import type { IMerchantTherapistResp } from '@/api/merchant'

defineOptions({ name: 'TherapistAuditDialog' })

const props = defineProps<{
  modelValue: boolean
  submitting: boolean
  target: IMerchantTherapistResp | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  submit: [payload: { approved: boolean, auditRemark?: string }]
}>()

const form = reactive({ approved: true, auditRemark: '' })

watch(() => props.modelValue, (open) => {
  if (!open)
    return
  form.approved = true
  form.auditRemark = ''
})

function handleSubmit() {
  emit('submit', { approved: form.approved, auditRemark: form.auditRemark || undefined })
}
</script>

<template>
  <el-dialog :model-value="props.modelValue" title="技师入驻审核" width="440px" @update:model-value="emit('update:modelValue', $event)">
    <el-descriptions :column="1" border>
      <el-descriptions-item label="技师姓名">
        {{ props.target?.name }}
      </el-descriptions-item>
      <el-descriptions-item label="手机号">
        {{ props.target?.mobile }}
      </el-descriptions-item>
    </el-descriptions>
    <el-form label-width="80px" class="audit-form">
      <el-form-item label="审核结果">
        <el-radio-group v-model="form.approved">
          <el-radio-button :value="true">
            通过
          </el-radio-button>
          <el-radio-button :value="false">
            驳回
          </el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="!form.approved" label="驳回原因">
        <el-input v-model="form.auditRemark" type="textarea" :rows="2" placeholder="请填写驳回原因" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">
        取消
      </el-button>
      <el-button type="primary" :loading="props.submitting" :disabled="props.submitting" @click="handleSubmit">
        确认
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.audit-form {
  margin-top: var(--space-md);
}
</style>
