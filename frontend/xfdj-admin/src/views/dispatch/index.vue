<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { forceAssign } from '@/api/admin'
import PageHead from '@/components/page-head.vue'

defineOptions({ name: 'DispatchPage' })

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  orderNo: '',
  therapistId: '',
  remark: '',
})

const rules: FormRules = {
  orderNo: [{ required: true, message: '请输入订单号', trigger: 'blur' }],
  therapistId: [{ required: true, message: '请输入技师ID', trigger: 'blur' }],
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid)
    return
  try {
    await ElMessageBox.confirm(
      `订单 ${form.orderNo} 将绕过商户归属，直接指派给技师 ${form.therapistId}（状态 1→2）。确认继续？`,
      '强制派单确认',
      { type: 'warning', confirmButtonText: '确认指派', cancelButtonText: '取消' },
    )
  }
  catch {
    return
  }
  loading.value = true
  try {
    await forceAssign(form.orderNo, {
      therapistId: form.therapistId,
      remark: form.remark,
    })
    ElMessage.success('强制指派成功')
    formRef.value?.resetFields()
  }
  finally {
    loading.value = false
  }
}
</script>

<template>
  <PageHead title="强制派单">
    绕过商户归属直接指派技师（订单状态 1→2）· 谨慎操作
  </PageHead>
  <div>
    <el-card shadow="never">
      <el-alert
        title="强制指派将绕过商户归属校验，直接将订单指派给指定技师（订单状态 1→2）。请谨慎操作。"
        type="warning"
        :closable="false"
        class="dispatch-alert"
      />
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        style="max-width: 520px"
      >
        <el-form-item label="订单号" prop="orderNo">
          <el-input v-model="form.orderNo" placeholder="请输入待派单的订单号" />
        </el-form-item>
        <el-form-item label="技师ID" prop="therapistId">
          <el-input v-model="form.therapistId" placeholder="请输入目标技师ID" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="派单备注（可选）"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            v-permission="'order:dispatch'"
            type="primary"
            :loading="loading"
            @click="handleSubmit"
          >
            确认指派
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.dispatch-alert {
  margin-bottom: 20px;
}
</style>