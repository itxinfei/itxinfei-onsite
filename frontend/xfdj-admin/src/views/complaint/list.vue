<script setup lang="ts">
defineOptions({ name: 'ComplaintList' })
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getComplaintList, handleComplaint } from '@/api/admin'
import type { IAdminComplaintResp } from '@/api/admin'
import { formatTime, COMPLAINT_STATUS_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const list = ref<IAdminComplaintResp[]>([])
const total = ref(0)

const query = reactive({
  status: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getComplaintList(query)
    list.value = resp.list
    total.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

// ---- 处理弹窗 ----
const handleVisible = ref(false)
const handleLoading = ref(false)
const handleTarget = ref<IAdminComplaintResp | null>(null)
const handleForm = reactive({
  status: 2,
  handleResult: '',
})

const AGAINST_TYPE_MAP: Record<number, string> = { 1: '技师', 2: '商户' }

function openHandle(row: IAdminComplaintResp) {
  handleTarget.value = row
  handleForm.status = 2
  handleForm.handleResult = row.handleResult || ''
  handleVisible.value = true
}

async function submitHandle() {
  if (!handleTarget.value)
    return
  handleLoading.value = true
  try {
    await handleComplaint(handleTarget.value.id, handleForm.status, handleForm.handleResult)
    ElMessage.success('处理成功')
    handleVisible.value = false
    loadData()
  }
  finally {
    handleLoading.value = false
  }
}

function statusTagType(status: number) {
  if (status === 2)
    return 'success'
  if (status === 3)
    return 'info'
  return 'warning'
}

onMounted(loadData)
</script>

<template>
  <PageHead title="投诉处理">
    投诉受理 · 处理结果回填
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never" class="filter-bar">
      <el-form inline @submit.prevent="() => { query.page = 1; loadData() }">
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option
              v-for="(label, value) in COMPLAINT_STATUS_MAP"
              :key="value"
              :label="label"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="() => { query.page = 1; loadData() }">
            查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="orderId" label="订单ID" min-width="160" show-overflow-tooltip />
        <el-table-column prop="userId" label="投诉人ID" min-width="140" show-overflow-tooltip />
        <el-table-column prop="againstType" label="被投诉方" width="90">
          <template #default="{ row }">
            {{ AGAINST_TYPE_MAP[row.againstType] ?? row.againstType }}
          </template>
        </el-table-column>
        <el-table-column prop="againstId" label="被投诉方ID" min-width="140" show-overflow-tooltip />
        <el-table-column prop="type" label="投诉类型" width="100" />
        <el-table-column prop="description" label="投诉描述" min-width="240" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ COMPLAINT_STATUS_MAP[row.status] ?? row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handlerId" label="处理人" width="120">
          <template #default="{ row }">
            {{ row.handlerId || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="handleResult" label="处理结果" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.handleResult || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="投诉时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openHandle(row)">
              处理
            </el-button>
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

    <!-- 处理弹窗 -->
    <el-dialog v-model="handleVisible" title="处理投诉" width="480px">
      <el-form label-position="top">
        <el-form-item label="目标状态">
          <el-radio-group v-model="handleForm.status">
            <el-radio :value="1">
              处理中
            </el-radio>
            <el-radio :value="2">
              已处理
            </el-radio>
            <el-radio :value="3">
              已关闭
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理结果">
          <el-input
            v-model="handleForm.handleResult"
            type="textarea"
            :rows="3"
            placeholder="填写处理结果说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="handleLoading" @click="submitHandle">
          确认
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

.page-bar {
  margin-top: 12px;
  justify-content: flex-end;
}
</style>