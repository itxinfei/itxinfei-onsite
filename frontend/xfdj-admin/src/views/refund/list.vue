<script setup lang="ts">
defineOptions({ name: 'RefundList' })
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminRefundList, auditRefund } from '@/api/admin'
import type { IAdminRefundResp } from '@/api/admin'
import { fenToYuan, formatTime, REFUND_STATUS_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const list = ref<IAdminRefundResp[]>([])
const total = ref(0)

const query = reactive({
  status: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getAdminRefundList(query)
    list.value = resp.list
    total.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  loadData()
}

// ---- 审核弹窗 ----
const auditVisible = ref(false)
const auditLoading = ref(false)
const auditTarget = ref<IAdminRefundResp | null>(null)
const auditForm = reactive({
  approved: true,
  remark: '',
})

function openAudit(row: IAdminRefundResp, approved: boolean) {
  auditTarget.value = row
  auditForm.approved = approved
  auditForm.remark = ''
  auditVisible.value = true
}

async function submitAudit() {
  if (!auditTarget.value)
    return
  auditLoading.value = true
  try {
    await auditRefund(auditTarget.value.id, {
      approved: auditForm.approved,
      remark: auditForm.remark,
    })
    ElMessage.success(auditForm.approved ? '退款已通过' : '退款已驳回')
    auditVisible.value = false
    loadData()
  }
  finally {
    auditLoading.value = false
  }
}

function statusTagType(status: number) {
  if (status === 3)
    return 'success'
  if (status === 4)
    return 'danger'
  if (status === 0 || status === 2)
    return 'warning'
  return 'info'
}

onMounted(loadData)
</script>

<template>
  <PageHead title="退款审核">
    退款申请审批 · 通过 / 驳回处理
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never" class="filter-bar">
      <el-form inline @submit.prevent="handleSearch">
        <el-form-item label="退款状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px">
            <el-option
              v-for="(label, value) in REFUND_STATUS_MAP"
              :key="value"
              :label="label"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="refundNo" label="退款单号" min-width="200" show-overflow-tooltip />
        <el-table-column prop="orderNo" label="订单号" min-width="200" show-overflow-tooltip />
        <el-table-column prop="refundAmount" label="退款金额" width="110" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ fenToYuan(row.refundAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="退款原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="refundType" label="退款类型" width="100" />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ REFUND_STATUS_MAP[row.status] ?? row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditUser" label="审核人" width="120">
          <template #default="{ row }">
            {{ row.auditUser || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button link type="success" @click="openAudit(row, true)">
                通过
              </el-button>
              <el-button link type="danger" @click="openAudit(row, false)">
                驳回
              </el-button>
            </template>
            <span v-else class="text-muted">已处理</span>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="page-bar"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <!-- 审核弹窗 -->
    <el-dialog
      v-model="auditVisible"
      :title="auditForm.approved ? '退款通过' : '退款驳回'"
      width="440px"
    >
      <el-alert
        v-if="auditTarget"
        :title="`退款单 ${auditTarget.refundNo} · ¥${fenToYuan(auditTarget.refundAmount)}`"
        type="info"
        :closable="false"
        class="audit-alert"
      />
      <el-form label-position="top">
        <el-form-item label="审核备注">
          <el-input
            v-model="auditForm.remark"
            type="textarea"
            :rows="3"
            :placeholder="auditForm.approved ? '通过备注（可选）' : '驳回原因（建议填写）'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">
          取消
        </el-button>
        <el-button
          :type="auditForm.approved ? 'success' : 'danger'"
          :loading="auditLoading"
          @click="submitAudit"
        >
          确认{{ auditForm.approved ? '通过' : '驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.filter-bar {
  margin-bottom: 12px;
}

.filter-bar :deep(.el-form-item) {
  margin-bottom: 0;
}

.amount {
  color: var(--el-color-danger);
  font-weight: 600;
}

.text-muted {
  color: var(--el-text-color-placeholder);
  font-size: 13px;
}

.page-bar {
  margin-top: 12px;
  justify-content: flex-end;
}

.audit-alert {
  margin-bottom: 16px;
}
</style>