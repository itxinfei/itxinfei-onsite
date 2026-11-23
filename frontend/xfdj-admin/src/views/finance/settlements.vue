<script setup lang="ts">
defineOptions({ name: 'FinanceSettlements' })
import { onMounted, reactive, ref } from 'vue'
import { getFinanceSettlements } from '@/api/admin'
import type { IAdminSplitResp } from '@/api/admin'
import { fenToYuan, formatTime } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const list = ref<IAdminSplitResp[]>([])
const total = ref(0)

const query = reactive({
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getFinanceSettlements(query)
    list.value = resp.list
    total.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <PageHead title="结算单">
    分账成功视图 · 按单结算明细
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="orderNo" label="订单号" min-width="180" show-overflow-tooltip />
        <el-table-column prop="paidAmount" label="实付金额" width="110" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.paidAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="platformAmount" label="平台抽佣" width="110" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.platformAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="merchantAmount" label="商户分账" width="110" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.merchantAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="therapistAmount" label="技师分账" width="110" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.therapistAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="channelCode" label="渠道" width="100" />
        <el-table-column prop="settleTime" label="结算时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.settleTime) }}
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
.page-bar {
  margin-top: 12px;
  justify-content: flex-end;
}
</style>