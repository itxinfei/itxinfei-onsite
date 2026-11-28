<script setup lang="ts">
defineOptions({ name: 'TicketList' })
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getTicketList } from '@/api/admin'
import type { ITicketListResp } from '@/api/admin'
import { formatTime, TICKET_STATUS_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const router = useRouter()

const loading = ref(false)
const loadError = ref(false)
const list = ref<ITicketListResp[]>([])

const query = reactive({
  status: undefined as number | undefined,
  ticketType: undefined as number | undefined,
})

async function loadData() {
  loading.value = true
  loadError.value = false
  try {
    list.value = await getTicketList(query)
  }
  catch {
    list.value = []
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

function statusTagType(status: number) {
  if (status === 95)
    return 'info'
  if (status === 94)
    return 'success'
  if (status === 90)
    return 'danger'
  return 'warning'
}

function priorityTagType(priority: number) {
  if (priority === 0)
    return 'danger'
  return 'warning'
}

function goDetail(ticketNo: string) {
  router.push(`/ticket/${ticketNo}`)
}

onMounted(loadData)
</script>

<template>
  <PageHead title="工单列表">
    客服工单统一队列 · 状态跟踪
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never" class="filter-bar">
      <el-form inline @submit.prevent="loadData">
        <el-form-item label="工单状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px">
            <el-option
              v-for="(label, value) in TICKET_STATUS_MAP"
              :key="value"
              :label="label"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="工单类型">
          <el-select v-model="query.ticketType" placeholder="全部" clearable style="width: 130px">
            <el-option label="投诉" :value="1" />
            <el-option label="退款" :value="2" />
            <el-option label="咨询" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">
            查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-alert
        v-if="loadError"
        type="error"
        show-icon
        :closable="false"
        title="工单加载失败"
        description="请检查网络后重试，当前不展示未经确认的工单结果。"
      >
        <el-button link type="primary" @click="loadData">重试</el-button>
      </el-alert>
      <el-table v-else v-loading="loading" :data="list" stripe>
        <el-table-column prop="ticketNo" label="工单号" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link type="primary" @click="goDetail(row.ticketNo)">
              {{ row.ticketNo }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ticketType" label="类型" width="80" />
        <el-table-column prop="priority" label="优先级" width="80">
          <template #default="{ row }">
            <el-tag :type="priorityTagType(row.priority)" size="small">
              {{ row.priority === 0 ? 'P0' : 'P1' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ row.statusLabel || TICKET_STATUS_MAP[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row.ticketNo)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loadError && !loading && list.length === 0" description="暂无工单" />
    </el-card>
  </div>
</template>

<style scoped>
.filter-bar {
  margin-bottom: 12px;
}

.filter-bar :deep(.el-form-item) {
  margin-bottom: 0;
}
</style>