<script setup lang="ts">
defineOptions({ name: 'FinanceSettlements' })
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { getFinanceSettlements } from '@/api/admin'
import type { IAdminSplitResp } from '@/api/admin'
import { fenToYuan, formatTime } from '@/utils/format'
import LoadError from '@/components/load-error.vue'
import PageHead from '@/components/page-head.vue'

type LoadState = 'idle' | 'loading' | 'success' | 'error'

const loadState = ref<LoadState>('idle')
const loading = computed(() => loadState.value === 'loading')
const loadError = computed(() => loadState.value === 'error')
const list = ref<IAdminSplitResp[]>([])
const total = ref(0)
let requestSeq = 0

const query = reactive({
  page: 1,
  pageSize: 20,
})

async function loadData() {
  const currentRequest = ++requestSeq
  loadState.value = 'loading'
  list.value = []
  total.value = 0
  try {
    const resp = await getFinanceSettlements({ ...query })
    if (currentRequest !== requestSeq)
      return
    list.value = resp.list
    total.value = Number(resp.total)
    loadState.value = 'success'
  }
  catch {
    if (currentRequest !== requestSeq)
      return
    list.value = []
    total.value = 0
    loadState.value = 'error'
  }
}

onUnmounted(() => {
  requestSeq += 1
})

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
      <LoadError
        v-if="loadError"
        title="结算单加载失败"
        description="请检查网络后重试，当前不展示未经确认的结算单。"
        @retry="loadData"
      />
      <el-table v-else v-loading="loading" :data="list" stripe>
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
        v-if="!loadError"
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