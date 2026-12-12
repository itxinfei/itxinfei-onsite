<script setup lang="ts">
/**
 * 订单列表 · 改派弹窗（39 §3.5；25 态：仅 status=2 已派单可改派）。
 *
 * 选中行与备注由本组件持有，确认时整体回传；页面只调 08 的 reassign 接口。
 * 每次打开重置选择，避免把上一单的技师带过来。
 *
 * props
 * - modelValue / loading / orderNo：开关、提交中、目标单号
 * - therapists：可选技师（08 §4.4 商户技师列表）
 * emits
 * - update:modelValue / confirm({therapistId, remark})
 */
import { ref, watch } from 'vue'
import { enumLabel, ONLINE_STATUS_MAP, THERAPIST_LEVEL_MAP } from '@/utils/format'
import type { IMerchantTherapistResp } from '@/api/merchant'
import { onlineTagType } from './order-utils'

defineOptions({ name: 'ReassignDialog' })

const props = defineProps<{
  modelValue: boolean
  loading: boolean
  orderNo: string
  therapists: IMerchantTherapistResp[]
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  confirm: [payload: { therapistId: string | null, remark?: string }]
}>()

const selectedReassignId = ref<string | null>(null)
const reassignRemark = ref('')

watch(() => props.modelValue, (open) => {
  if (!open)
    return
  selectedReassignId.value = null
  reassignRemark.value = ''
})

function handleCurrentChange(row: IMerchantTherapistResp | null) {
  selectedReassignId.value = row?.id ?? null
}

function handleConfirm() {
  // 未选技师也照常回传 null：提示文案统一由页面出（ElMessage 只在一处维护）
  emit('confirm', {
    therapistId: selectedReassignId.value,
    remark: reassignRemark.value || undefined,
  })
}
</script>

<template>
  <el-dialog :model-value="props.modelValue" title="改派技师" class="reassign-dialog" @update:model-value="emit('update:modelValue', $event)">
    <el-table
      :data="props.therapists"
      highlight-current-row
      max-height="320"
      @current-change="handleCurrentChange"
    >
      <el-table-column label="选择" width="70">
        <template #default="{ row }">
          <el-radio v-model="selectedReassignId" :value="row.id" :aria-label="`选择技师 ${row.name}`">
            <span class="visually-hidden">{{ row.name }}</span>
          </el-radio>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="mobile" label="手机号" width="130" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="onlineTagType(row.onlineStatus)" size="small">
            {{ enumLabel(ONLINE_STATUS_MAP, row.onlineStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="等级" width="80">
        <template #default="{ row }">
          {{ enumLabel(THERAPIST_LEVEL_MAP, row.level) }}
        </template>
      </el-table-column>
      <el-table-column prop="totalOrders" label="完成单数" width="90" align="right" />
      <el-table-column prop="rating" label="评分" width="70" align="right" />
    </el-table>

    <el-form label-position="top" class="reassign-form">
      <el-form-item label="改派备注（可选）">
        <el-input
          v-model="reassignRemark"
          type="textarea"
          :rows="2"
          maxlength="256"
          show-word-limit
          placeholder="改派原因等备注信息"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="emit('update:modelValue', false)">
        取消
      </el-button>
      <el-button type="primary" :loading="props.loading" @click="handleConfirm">
        确认改派
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.reassign-dialog {
  width: min(640px, calc(100vw - var(--space-lg) * 2));
}

.reassign-form {
  margin-top: var(--space-sm);
}
</style>
