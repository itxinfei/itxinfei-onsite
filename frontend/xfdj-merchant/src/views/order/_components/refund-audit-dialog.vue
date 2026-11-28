<script setup lang="ts">
/**
 * 订单列表 · 退款审批说明。
 * 08 §5.4 仅运营后台有退款审核契约，商户端只读，不收集无法提交的审批意见。
 */
import { enumLabel, fenToYuan, ORDER_STATUS_MAP } from '@/utils/format'
import type { IDispatchOrderResp } from '@/api/merchant'

defineOptions({ name: 'RefundAuditDialog' })

defineProps<{
  modelValue: boolean
  order: IDispatchOrderResp | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()
</script>

<template>
  <el-dialog :model-value="modelValue" title="退款审批" width="480px" @update:model-value="emit('update:modelValue', $event)">
    <template v-if="order">
      <el-alert
        title="商户端仅可查看退款进度"
        description="退款审核由运营后台处理。本页不提供审批操作，也不会保存审批意见。"
        type="info"
        show-icon
        :closable="false"
      />
      <el-descriptions class="refund-summary" :column="1" border>
        <el-descriptions-item label="订单号">
          {{ order.orderNo }}
        </el-descriptions-item>
        <el-descriptions-item label="服务项目">
          {{ order.serviceName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">
          ¥{{ fenToYuan(order.payAmount) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ order.statusLabel || enumLabel(ORDER_STATUS_MAP, order.status) }}
        </el-descriptions-item>
      </el-descriptions>
    </template>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">关闭</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.refund-summary {
  margin-top: var(--space-sm);
}
</style>
