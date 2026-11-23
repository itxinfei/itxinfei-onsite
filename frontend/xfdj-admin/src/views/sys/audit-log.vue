<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { getAuditLogList } from '@/api/admin'
import type { IAuditLogResp } from '@/api/admin'
import { formatTime, OPERATOR_TYPE_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const list = ref<IAuditLogResp[]>([])
const total = ref(0)

const query = reactive({
  operatorType: undefined as number | undefined,
  operatorId: '',
  action: '',
  targetType: '',
  targetId: '',
  ip: '',
  startTime: '',
  endTime: '',
  page: 1,
  pageSize: 20,
})

const dateRange = ref<[string, string] | null>(null)

async function loadData() {
  loading.value = true
  try {
    const resp = await getAuditLogList({
      operatorType: query.operatorType,
      operatorId: query.operatorId || undefined,
      action: query.action || undefined,
      targetType: query.targetType || undefined,
      targetId: query.targetId || undefined,
      ip: query.ip || undefined,
      startTime: dateRange.value?.[0] || undefined,
      endTime: dateRange.value?.[1] || undefined,
      page: query.page,
      pageSize: query.pageSize,
    })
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

function handleReset() {
  query.operatorType = undefined
  query.operatorId = ''
  query.action = ''
  query.targetType = ''
  query.targetId = ''
  query.ip = ''
  dateRange.value = null
  query.page = 1
  loadData()
}

onMounted(loadData)
</script>

<template>
  <PageHead title="审计日志">
    后台操作留痕 · 按时间检索
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never" class="filter-bar">
      <el-form inline @submit.prevent="handleSearch">
        <el-form-item label="操作方类型">
          <el-select v-model="query.operatorType" placeholder="全部" clearable style="width: 120px">
            <el-option
              v-for="(label, value) in OPERATOR_TYPE_MAP"
              :key="value"
              :label="label"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="操作方ID">
          <el-input v-model="query.operatorId" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="动作">
          <el-input v-model="query.action" clearable style="width: 120px" />
        </el-form-item>
        <el-form-item label="目标类型">
          <el-input v-model="query.targetType" clearable style="width: 120px" />
        </el-form-item>
        <el-form-item label="目标ID">
          <el-input v-model="query.targetId" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="IP">
          <el-input v-model="query.ip" clearable style="width: 130px" />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            value-format="YYYY-MM-DD HH:mm:ss"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 360px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            查询
          </el-button>
          <el-button @click="handleReset">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="operatorType" label="操作方类型" width="100">
          <template #default="{ row }">
            {{ OPERATOR_TYPE_MAP[row.operatorType] ?? row.operatorType }}
          </template>
        </el-table-column>
        <el-table-column prop="operatorId" label="操作方ID" min-width="140" show-overflow-tooltip />
        <el-table-column prop="action" label="动作" width="140" show-overflow-tooltip />
        <el-table-column prop="targetType" label="目标类型" width="120" show-overflow-tooltip />
        <el-table-column prop="targetId" label="目标ID" min-width="140" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP" width="130" />
        <el-table-column prop="createdAt" label="时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        class="page-bar"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>
  </div>
</template>

<style scoped>
.filter-bar {
  margin-bottom: 12px;
}

.filter-bar :deep(.el-form-item) {
  margin-bottom: 4px;
}

.page-bar {
  margin-top: 12px;
  justify-content: flex-end;
}
</style>