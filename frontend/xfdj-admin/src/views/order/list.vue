<script setup lang="ts">
defineOptions({ name: 'OrderList' })
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getAdminOrderList } from '@/api/admin'
import type { IAdminOrderListResp } from '@/api/admin'
import { fenToYuan, formatTime, ORDER_STATUS_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'
import OrderMobileCard from './_components/order-mobile-card.vue'

const router = useRouter()
const loading = ref(false)
const loadError = ref(false)
const list = ref<IAdminOrderListResp[]>([])
const total = ref(0)
const isMobile = ref(false)
let viewportQuery: MediaQueryList | undefined
let loadSequence = 0

const query = reactive({
  status: undefined as number | undefined,
  keyword: '',
  page: 1,
  pageSize: 20,
})

async function loadData() {
  const requestId = ++loadSequence
  const params = { ...query }
  loading.value = true
  loadError.value = false
  try {
    const resp = await getAdminOrderList(params, { hideErrorToast: true })
    if (requestId !== loadSequence)
      return
    list.value = resp.list
    total.value = Number(resp.total)
  }
  catch {
    if (requestId !== loadSequence)
      return
    list.value = []
    total.value = 0
    loadError.value = true
  }
  finally {
    if (requestId === loadSequence)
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

function syncViewport() {
  isMobile.value = viewportQuery?.matches ?? window.innerWidth < 1280
}

onMounted(() => {
  viewportQuery = window.matchMedia('(max-width: 1279px)')
  syncViewport()
  viewportQuery.addEventListener('change', syncViewport)
  loadData()
})

onBeforeUnmount(() => {
  loadSequence++
  viewportQuery?.removeEventListener('change', syncViewport)
})
</script>

<template>
  <PageHead title="订单监控">
    全平台订单查询 · 状态流转与履约跟踪
    <template #actions>
      <el-button size="small" :disabled="loading" @click="loadData">
        刷新
      </el-button>
    </template>
  </PageHead>
  <div class="order-page">
    <el-card shadow="never" class="filter-bar">
      <el-form class="filter-form" label-position="top" @submit.prevent="handleSearch">
        <el-form-item label="订单状态">
          <el-select v-model="query.status" class="filter-field" placeholder="全部" clearable>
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
            class="filter-field"
            placeholder="订单号 / 收件人"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item class="filter-actions">
          <el-button type="primary" @click="handleSearch">
            查询
          </el-button>
          <el-button @click="handleReset">
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-alert
      v-if="loadError"
      class="load-error"
      type="error"
      show-icon
      :closable="false"
      title="订单加载失败"
      description="请检查网络后重试。"
    >
      <el-button link type="primary" @click="loadData">重试</el-button>
    </el-alert>

    <el-card v-else-if="!isMobile" shadow="never" class="list-card">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column label="订单 / 服务对象" min-width="240" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link class="order-number" type="primary" @click="goDetail(row.orderNo)">
              {{ row.orderNo }}
            </el-link>
            <div class="order-parties">
              <span>用户 {{ row.userId }}</span>
              <span>技师 {{ row.therapistId || '-' }}</span>
              <span>商户 {{ row.merchantId }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ row.statusLabel || ORDER_STATUS_MAP[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payAmount" label="实付金额" width="100" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.payAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="appointTime" label="预约时间" width="150">
          <template #default="{ row }">
            {{ formatTime(row.appointTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="150">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="64">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row.orderNo)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && list.length === 0" description="暂无订单数据" />
    </el-card>

    <div v-else v-loading="loading" class="order-mobile-list" role="region" aria-label="订单列表">
      <OrderMobileCard
        v-for="row in list"
        :key="row.orderNo"
        :order="row"
        @detail="goDetail"
      />
      <el-empty v-if="!loading && list.length === 0" description="暂无订单数据" />
    </div>

    <el-card v-if="!loadError" shadow="never" class="pagination-card">
      <div class="page-bar">
        <span v-if="isMobile" class="mobile-total">共 {{ total }} 条</span>
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.pageSize"
          class="order-pagination"
          :total="total"
          :page-sizes="[10, 20, 50]"
          :layout="isMobile ? 'prev, pager, next' : 'total, sizes, prev, pager, next, jumper'"
          :small="isMobile"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.order-page {
  width: 100%;
  max-width: 100%;
  min-width: 0;
}

.filter-bar {
  margin-bottom: var(--space-sm);
}

.filter-form {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr) auto;
  align-items: start;
  gap: var(--space-sm) var(--space-md);
  min-width: 0;
}

.filter-form > .el-form-item {
  min-width: 0;
  margin-bottom: 0;
}

.filter-field {
  inline-size: 100%;
  max-inline-size: 100%;
  min-width: 0;
}

.filter-actions {
  align-self: end;
}

.load-error {
  margin-bottom: var(--space-sm);
}

.list-card {
  min-width: 0;
  max-width: 100%;
}

.order-number {
  max-width: 100%;
  overflow-wrap: anywhere;
}

.order-parties {
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
  min-width: 0;
  margin-top: var(--space-2xs);
  color: var(--el-text-color-secondary);
  font-family: var(--font-num);
  font-size: var(--text-xs);
  line-height: var(--leading-snug);
  overflow-wrap: anywhere;
}

.order-mobile-list {
  display: grid;
  gap: var(--space-sm);
  min-width: 0;
}

.pagination-card {
  margin-top: var(--space-sm);
}

.page-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: flex-end;
  gap: var(--space-sm);
  min-width: 0;
}

.mobile-total {
  color: var(--el-text-color-secondary);
  font-size: var(--text-xs);
}

@media (max-width: 1279px) {
  .filter-form {
    grid-template-columns: minmax(0, 1fr);
  }

  .filter-actions {
    justify-self: stretch;
  }

  .page-bar,
  .order-pagination {
    justify-content: center;
  }

  .order-pagination {
    flex: 1 1 100%;
  }
}
</style>
