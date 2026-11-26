<script setup lang="ts">
/**
 * 订单列表 · 退款审批弹窗（39 §3.5，态 9/10 可审批）。
 *
 * M1 静态终态：08 退款审核属运营后台 POST /api/v1/admin/refund/{id}/audit，
 * 商户端无审批契约（45 §8 O-100），本组件只负责收集意见并回传动作，不直连接口。
 *
 * props
 * - modelValue / loading：开关与提交中
 * - order：当前待审订单（null 时不渲染内容区）
 * emits
 * - update:modelValue / submit('approve' | 'reject', remark)
 */
import { ref, watch } from 'vue'
import { enumLabel, fenToYuan, ORDER_STATUS_MAP } from '@/utils/format'
import type { IDispatchOrderResp } from '@/api/merchant'

defineOptions({ name: 'RefundAuditDialog' })

const props = defineProps<{
  modelValue: boolean
  loading: boolean
  order: IDispatchOrderResp | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  submit: [action: 'approve' | 'reject', remark: string]
}>()

const remark = ref('')

watch(() => props.modelValue, (open) => {
  if (open)
    remark.value = ''
})
</script>

<template>
  <el-dialog :model-value="props.modelValue" title="退款审批" width="480px" @update:model-value="emit('update:modelValue', $event)">
    <template v-if="props.order">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">
          {{ props.order.orderNo }}
        </el-descriptions-item>
        <el-descriptions-item label="服务项目">
          {{ props.order.serviceName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">
          ¥{{ fenToYuan(props.order.payAmount) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ props.order.statusLabel || enumLabel(ORDER_STATUS_MAP, props.order.status) }}
        </el-descriptions-item>
      </el-descriptions>
      <el-form label-position="top" class="refund-form">
        <el-form-item label="审批意见">
          <el-input
            v-model="remark"
            type="textarea"
            :rows="2"
            maxlength="256"
            show-word-limit
            placeholder="退款审批备注"
          />
        </el-form-item>
      </el-form>
    </template>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">
        取消
      </el-button>
      <el-button type="danger" plain @click="emit('submit', 'reject', remark)">
        驳回
      </el-button>
      <el-button type="primary" :loading="props.loading" @click="emit('submit', 'approve', remark)">
        通过
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.refund-form {
  margin-top: var(--space-sm);
}
</style>
