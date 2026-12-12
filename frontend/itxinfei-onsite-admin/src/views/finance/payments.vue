<script setup lang="ts">
defineOptions({ name: 'FinancePayments' })
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { getFinancePayments } from '@/api/admin'
import type { IAdminPaymentResp } from '@/api/admin'
import { fenToYuan, formatTime, PAY_STATUS_MAP, PAY_TYPE_MAP } from '@/utils/format'
import LoadError from '@/components/load-error.vue'
import PageHead from '@/components/page-head.vue'
import TableStack from '@/components/table-stack.vue'

type LoadState = 'idle' | 'loading' | 'success' | 'error'

const loadState = ref<LoadState>('idle')
const loading = computed(() => loadState.value === 'loading')
const loadError = computed(() => loadState.value === 'error')
const list = ref<IAdminPaymentResp[]>([])
const total = ref(0)
let requestSeq = 0

const query = reactive({
  payStatus: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

async function loadData() {
  const currentRequest = ++requestSeq
  loadState.value = 'loading'
  list.value = []
  total.value = 0
  try {
    const resp = await getFinancePayments({ ...query })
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
    <el-card shadow="never">
      <el-form class="finance-filter" inline @submit.prevent="() => { query.page = 1; loadData() }">
        <el-form-item label="支付状态">
          <el-select v-model="query.payStatus" class="finance-filter__select" placeholder="全部" clearable>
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
      <LoadError
        v-if="loadError"
        title="支付流水加载失败"
        description="请检查网络后重试，当前不展示未经确认的支付流水。"
        @retry="loadData"
      />
      <el-table v-else v-loading="loading" :data="list" stripe>
        <el-table-column label="支付信息" min-width="320">
          <template #default="{ row }">
            <TableStack
              :primary="row.payNo || '-'"
              :secondary="`订单 ${row.orderNo || '-'} · 三方 ${row.thirdPayNo || '-'}`"
            />
          </template>
        </el-table-column>
        <el-table-column prop="payAmount" label="支付金额" width="120" align="right">
          <template #default="{ row }">
            <TableStack :primary="`¥${fenToYuan(row.payAmount)}`" />
          </template>
        </el-table-column>
        <el-table-column prop="payType" label="支付方式" width="90">
          <template #default="{ row }">
            {{ PAY_TYPE_MAP[row.payType] ?? row.payType }}
          </template>
        </el-table-column>
        <el-table-column prop="payStatus" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.payStatus)">
              {{ PAY_STATUS_MAP[row.payStatus] ?? row.payStatus }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="支付时间" width="190">
          <template #default="{ row }">
            <TableStack
              :primary="formatTime(row.paidAt)"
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
