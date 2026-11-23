<script setup lang="ts">
defineOptions({ name: 'OrderList' })
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getAdminOrderList } from '@/api/admin'
import type { IAdminOrderListResp } from '@/api/admin'
import { fenToYuan, formatTime, ORDER_STATUS_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const router = useRouter()

const loading = ref(false)
const list = ref<IAdminOrderListResp[]>([])
const total = ref(0)

const query = reactive({
  status: undefined as number | undefined,
  keyword: '',
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getAdminOrderList(query)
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
  query.status = undefined
  query.keyword = ''
  query.page = 1
  loadData()
}

function statusTagType(status: number) {
  if (status === 6)
    return 'success'
  if (status === 7 || status === 13)
    return 'info'
  if (status >= 8 && status <= 11)
    return 'warning'
  return 'primary'
}

function goDetail(orderNo: string) {
  router.push(`/order/${orderNo}`)
}

onMounted(loadData)
</script>

<template>
  <PageHead title="订单监控">
    全平台订单查询 · 状态流转与履约跟踪
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <!-- 筛选区 -->
    <el-card shadow="never" class="filter-bar">
      <el-form inline @submit.prevent="handleSearch">
        <el-form-item label="订单状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px">
            <el-option
              v-for="(label, value) in ORDER_STATUS_MAP"
              :key="value"
              :label="label"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="订单号 / 收件人"
            clearable
            style="width: 220px"
            @keyup.enter="handleSearch"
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

    <!-- 列表 -->
    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="orderNo" label="订单号" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link type="primary" @click="goDetail(row.orderNo)">
              {{ row.orderNo }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="用户ID" min-width="160" show-overflow-tooltip />
        <el-table-column prop="therapistId" label="技师ID" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.therapistId || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="merchantId" label="商户ID" min-width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ row.statusLabel || ORDER_STATUS_MAP[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payAmount" label="实付金额" width="110" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.payAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="appointTime" label="预约时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.appointTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row.orderNo)">
              详情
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