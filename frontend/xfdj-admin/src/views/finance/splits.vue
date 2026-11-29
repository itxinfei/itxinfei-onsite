<script setup lang="ts">
defineOptions({ name: 'FinanceSplits' })
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { getFinanceSplits } from '@/api/admin'
import type { IAdminSplitResp } from '@/api/admin'
import { fenToYuan, formatTime } from '@/utils/format'
import LoadError from '@/components/load-error.vue'
import PageHead from '@/components/page-head.vue'
import TableStack from '@/components/table-stack.vue'

type LoadState = 'idle' | 'loading' | 'success' | 'error'

const loadState = ref<LoadState>('idle')
const loading = computed(() => loadState.value === 'loading')
const loadError = computed(() => loadState.value === 'error')
const list = ref<IAdminSplitResp[]>([])
const total = ref(0)
let requestSeq = 0

const query = reactive({
  isSplitDone: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

async function loadData() {
  const currentRequest = ++requestSeq
  loadState.value = 'loading'
  list.value = []
  total.value = 0
  try {
    const resp = await getFinanceSplits({ ...query })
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
  <PageHead title="分账记录">
    订单分账明细 · 平台抽佣与商户分账
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never">
      <el-form class="finance-filter" inline @submit.prevent="() => { query.page = 1; loadData() }">
        <el-form-item label="分账状态">
          <el-select v-model="query.isSplitDone" class="finance-filter__select" placeholder="全部" clearable>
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
      <LoadError
        v-if="loadError"
        title="分账记录加载失败"
        description="请检查网络后重试，当前不展示未经确认的分账记录。"
        @retry="loadData"
      />
      <el-table v-else v-loading="loading" :data="list" stripe>
        <el-table-column label="订单/渠道" min-width="190">
          <template #default="{ row }">
            <TableStack
              :primary="row.orderNo || '-'"
              :secondary="`渠道 ${row.channelCode || '-'}`"
            />
          </template>
        </el-table-column>
        <el-table-column label="实付/费用" width="190" align="right">
          <template #default="{ row }">
            <TableStack
              :primary="`¥${fenToYuan(row.paidAmount)}`"
              :secondary="`服务 ¥${fenToYuan(row.serviceAmount)} · 出行 ¥${fenToYuan(row.travelFeeShare)}`"
            />
          </template>
        </el-table-column>
        <el-table-column label="平台抽佣" width="130" align="right">
          <template #default="{ row }">
            <TableStack
              :primary="`¥${fenToYuan(row.platformAmount)}`"
              :secondary="`比例 ${row.platformRate || '-'}%`"
            />
          </template>
        </el-table-column>
        <el-table-column label="分账金额" width="170" align="right">
          <template #default="{ row }">
            <TableStack
              :primary="`商户 ¥${fenToYuan(row.merchantAmount)}`"
              :secondary="`技师 ¥${fenToYuan(row.therapistAmount)}`"
            />
          </template>
        </el-table-column>
        <el-table-column prop="isSplitDone" label="分账状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isSplitDone === 1 ? 'success' : 'warning'">
              {{ row.isSplitDone === 1 ? '已分账' : '未分账' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="结算/创建时间" width="190">
          <template #default="{ row }">
            <TableStack
              :primary="formatTime(row.settleTime)"
              :secondary="`创建 ${formatTime(row.createdAt)}`"
            />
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
        class="finance-page-bar"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>
  </div>
</template>
