<script setup lang="ts">
defineOptions({ name: 'FinanceSplits' })
import { onMounted, reactive, ref } from 'vue'
import { getFinanceSplits } from '@/api/admin'
import type { IAdminSplitResp } from '@/api/admin'
import { fenToYuan, formatTime } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const list = ref<IAdminSplitResp[]>([])
const total = ref(0)

const query = reactive({
  isSplitDone: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getFinanceSplits(query)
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
  <PageHead title="分账记录">
    订单分账明细 · 平台抽佣与商户分账
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never" class="filter-bar">
      <el-form inline @submit.prevent="() => { query.page = 1; loadData() }">
        <el-form-item label="分账状态">
          <el-select v-model="query.isSplitDone" placeholder="全部" clearable style="width: 140px">
            <el-option label="已分账" :value="1" />
            <el-option label="未分账" :value="0" />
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
        <el-table-column prop="orderNo" label="订单号" min-width="180" show-overflow-tooltip />
        <el-table-column prop="paidAmount" label="实付金额" width="100" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.paidAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="serviceAmount" label="服务费" width="100" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.serviceAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="platformAmount" label="平台抽佣" width="100" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.platformAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="platformRate" label="抽佣比例" width="90" align="right" />
        <el-table-column prop="merchantAmount" label="商户分账" width="100" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.merchantAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="therapistAmount" label="技师分账" width="100" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.therapistAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="travelFeeShare" label="出行费分摊" width="100" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.travelFeeShare) }}
          </template>
        </el-table-column>
        <el-table-column prop="channelCode" label="渠道" width="90" />
        <el-table-column prop="isSplitDone" label="分账状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.isSplitDone === 1 ? 'success' : 'warning'">
              {{ row.isSplitDone === 1 ? '已分账' : '未分账' }}
            </el-tag>
          </template>
        </el-table-column>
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