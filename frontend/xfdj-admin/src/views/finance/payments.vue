<script setup lang="ts">
defineOptions({ name: 'FinancePayments' })
import { onMounted, reactive, ref } from 'vue'
import { getFinancePayments } from '@/api/admin'
import type { IAdminPaymentResp } from '@/api/admin'
import { fenToYuan, formatTime, PAY_STATUS_MAP, PAY_TYPE_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const list = ref<IAdminPaymentResp[]>([])
const total = ref(0)

const query = reactive({
  payStatus: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getFinancePayments(query)
    list.value = resp.list
    total.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

function statusTagType(status: number) {
  if (status === 1)
    return 'success'
  if (status === 3)
    return 'warning'
  if (status === 2)
    return 'info'
  return 'primary'
}

onMounted(loadData)
</script>

<template>
  <PageHead title="支付流水">
    支付流水查询 · 成功 / 失败与退款明细
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never" class="filter-bar">
      <el-form inline @submit.prevent="() => { query.page = 1; loadData() }">
        <el-form-item label="支付状态">
          <el-select v-model="query.payStatus" placeholder="全部" clearable style="width: 140px">
            <el-option
              v-for="(label, value) in PAY_STATUS_MAP"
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
        <el-table-column prop="payNo" label="支付单号" min-width="200" show-overflow-tooltip />
        <el-table-column prop="orderNo" label="订单号" min-width="200" show-overflow-tooltip />
        <el-table-column prop="payAmount" label="支付金额" width="110" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.payAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="payType" label="支付方式" width="100">
          <template #default="{ row }">
            {{ PAY_TYPE_MAP[row.payType] ?? row.payType }}
          </template>
        </el-table-column>
        <el-table-column prop="payStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.payStatus)">
              {{ PAY_STATUS_MAP[row.payStatus] ?? row.payStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="thirdPayNo" label="三方单号" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.thirdPayNo || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="paidAt" label="支付时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.paidAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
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