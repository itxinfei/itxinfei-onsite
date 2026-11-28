<script setup lang="ts">
defineOptions({ name: 'UserList' })
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAdminUserList,
  getAdminUserDetail,
  changeAdminUserStatus,
  getAdminUserOrders,
} from '@/api/admin'
import type { IAdminUserListResp, IAdminUserDetailResp } from '@/api/admin'
import { formatTime, enumLabel, USER_STATUS_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

// 用户域枚举标签（PII 页面内联，避免污染公共 format.ts）
const GENDER_MAP: Record<number, string> = { 0: '未知', 1: '男', 2: '女' }
const CANCEL_STATUS_MAP: Record<number, string> = { 0: '正常', 1: '冷静期', 2: '已注销' }

const loading = ref(false)
const list = ref<IAdminUserListResp[]>([])
const total = ref(0)

const query = reactive({
  keyword: '',
  status: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getAdminUserList(query)
    list.value = resp.list
    total.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

// ---- 详情抽屉 ----
const detailVisible = ref(false)
const detailLoading = ref(false)
const detailError = ref(false)
const detail = ref<IAdminUserDetailResp | null>(null)
const orderLoading = ref(false)
const orderError = ref(false)
const orderUserId = ref('')
const orderList = ref<Record<string, unknown>[]>([])

async function loadOrders() {
  if (!orderUserId.value)
    return
  orderLoading.value = true
  orderError.value = false
  try {
    const orders = await getAdminUserOrders(orderUserId.value)
    orderList.value = orders.list
  }
  catch {
    orderList.value = []
    orderError.value = true
  }
  finally {
    orderLoading.value = false
  }
}

async function openDetail(id: string) {
  detailVisible.value = true
  detailLoading.value = true
  detailError.value = false
  detail.value = null
  orderList.value = []
  orderError.value = false
  orderUserId.value = id
  try {
    detail.value = await getAdminUserDetail(id)
    await loadOrders()
  }
  catch {
    detail.value = null
    detailError.value = true
  }
  finally {
    detailLoading.value = false
  }
}

// ---- 冻结/解冻 ----
async function toggleStatus(row: IAdminUserListResp) {
  const next = row.status === 1 ? 0 : 1
  const action = next === 0 ? '冻结' : '解冻'
  try {
    await ElMessageBox.confirm(
      `确认${action}用户「${row.nickname || row.mobile}」？`,
      `${action}确认`,
      { type: next === 0 ? 'warning' : 'info' },
    )
  }
  catch {
    return
  }
  await changeAdminUserStatus(row.id, next)
  ElMessage.success(`${action}成功`)
  loadData()
}

onMounted(loadData)
</script>

<template>
  <PageHead title="用户管理">
    C 端用户账号 · 状态与订单查询
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never" class="filter-bar">
      <el-form class="user-filter" inline @submit.prevent="() => { query.page = 1; loadData() }">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="手机号 / 昵称 / 实名"
            clearable
            @keyup.enter="() => { query.page = 1; loadData() }"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item class="user-filter__actions">
          <el-button type="primary" @click="() => { query.page = 1; loadData() }">
            查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="id" label="用户ID" width="180" show-overflow-tooltip />
        <el-table-column prop="mobile" label="手机号" width="140" />
        <el-table-column prop="nickname" label="昵称" width="130">
          <template #default="{ row }">
            {{ row.nickname || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="realName" label="实名" width="110">
          <template #default="{ row }">
            {{ row.realName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="faceVerify" label="人脸核身" width="90">
          <template #default="{ row }">
            <el-tag :type="row.faceVerify === 1 ? 'success' : 'info'" size="small">
              {{ row.faceVerify === 1 ? '已核身' : '未核身' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cancelStatus" label="注销状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.cancelStatus === 0 ? 'success' : 'warning'" size="small">
              {{ enumLabel(CANCEL_STATUS_MAP, row.cancelStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ enumLabel(USER_STATUS_MAP, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row.id)">
              详情
            </el-button>
            <el-button
              link
              :type="row.status === 1 ? 'danger' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '冻结' : '解冻' }}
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

    <!-- 用户详情抽屉 -->
    <el-drawer v-model="detailVisible" title="用户画像" size="480px">
      <div v-loading="detailLoading">
        <template v-if="detail">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="用户ID">{{ detail.id }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ detail.mobile }}</el-descriptions-item>
            <el-descriptions-item label="昵称">{{ detail.nickname || '-' }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ enumLabel(GENDER_MAP, detail.gender) }}</el-descriptions-item>
            <el-descriptions-item label="实名">
              {{ detail.realNameVerified === 1 ? `已实名（${detail.realName || '-'}）` : '未实名' }}
            </el-descriptions-item>
            <el-descriptions-item label="人脸核身">
              {{ detail.faceVerify === 1 ? '已核身' : '未核身' }}
            </el-descriptions-item>
            <el-descriptions-item label="注销状态">
              {{ enumLabel(CANCEL_STATUS_MAP, detail.cancelStatus) }}
            </el-descriptions-item>
            <el-descriptions-item label="注册城市">{{ detail.registerCityId ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="首次登录">{{ formatTime(detail.firstLoginAt) }}</el-descriptions-item>
            <el-descriptions-item label="最近登录">{{ formatTime(detail.lastLoginAt) }}</el-descriptions-item>
            <el-descriptions-item label="注册时间">{{ formatTime(detail.createdAt) }}</el-descriptions-item>
            <el-descriptions-item label="累计订单">{{ detail.orderCount }} 单</el-descriptions-item>
          </el-descriptions>

          <div class="order-section">
            <h4>订单历史</h4>
            <el-alert
              v-if="orderError"
              type="error"
              show-icon
              :closable="false"
              title="订单历史加载失败"
              description="用户资料已加载，订单记录请重试。"
            >
              <el-button link type="primary" @click="loadOrders">重试</el-button>
            </el-alert>
            <el-table v-else v-loading="orderLoading" :data="orderList" size="small" empty-text="暂无订单数据">
              <el-table-column prop="orderNo" label="订单号" />
            </el-table>
          </div>
        </template>
        <el-empty v-else-if="detailError" description="用户信息加载失败">
          <el-button type="primary" @click="openDetail(orderUserId)">
            重试
          </el-button>
        </el-empty>
        <el-empty v-else description="正在加载用户信息" />
      </div>
    </el-drawer>
  </div>
</template>

<style scoped>
.filter-bar {
  margin-bottom: var(--space-sm);
}

.user-filter {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-sm);
}

.user-filter__actions {
  flex: 0 0 auto;
}

.page-bar {
  margin-top: var(--space-sm);
  justify-content: flex-end;
}

.order-section {
  margin-top: var(--space-lg);
}

.order-section h4 {
  margin: 0 0 var(--space-xs);
  font-size: var(--text-md);
}
</style>

<style>
.user-filter .el-form-item {
  flex: 1 1 calc(var(--space-2xl) * 3);
  min-width: 0;
  margin-bottom: 0;
}

.user-filter .el-form-item__content {
  min-width: 0;
}

.user-filter .el-input,
.user-filter .el-select {
  width: 100%;
}
</style>
