<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getMerchantOrderList,
  getMerchantTherapistList,
  reassignOrder,
  urgeOrder,
} from '@/api/merchant'
import type { IDispatchOrderResp, IMerchantTherapistResp } from '@/api/merchant'
import { enumLabel, fenToYuan, formatTime, ONLINE_STATUS_MAP, ORDER_STATUS_MAP, THERAPIST_LEVEL_MAP } from '@/utils/format'

const router = useRouter()

const loading = ref(false)
const list = ref<IDispatchOrderResp[]>([])
/** 当前状态 Tab：undefined=全部 */
const activeStatus = ref<number | undefined>(undefined)

/** 状态 Tab 列表（39 §3.3 → 25 态映射） */
const statusTabs = [
  { label: '全部', value: undefined as number | undefined },
  { label: '待接单', value: 1 },
  { label: '已派单', value: 2 },
  { label: '技师出发', value: 3 },
  { label: '已到达', value: 4 },
  { label: '服务中', value: 5 },
  { label: '待用户确认', value: 6 },
  { label: '已完成', value: 7 },
  { label: '待分账', value: 8 },
  { label: '售后中', value: 9 },
  { label: '已取消', value: 12 },
]

async function loadData() {
  loading.value = true
  try {
    list.value = await getMerchantOrderList(activeStatus.value)
  }
  finally {
    loading.value = false
  }
}

function handleTabChange() {
  loadData()
}

function goDetail(orderNo: string) {
  router.push(`/order/detail/${orderNo}`)
}

// ---- 改派弹窗（status=2 已派单） ----
const reassignVisible = ref(false)
const reassignLoading = ref(false)
const reassignOrderNo = ref('')
const reassignRemark = ref('')
const selectedTherapistId = ref<number | null>(null)
const myTherapists = ref<IMerchantTherapistResp[]>([])

async function loadMyTherapists() {
  try {
    myTherapists.value = await getMerchantTherapistList()
  }
  catch {
    myTherapists.value = []
  }
}

function openReassign(row: IDispatchOrderResp) {
  reassignOrderNo.value = row.orderNo
  reassignRemark.value = ''
  selectedTherapistId.value = null
  reassignVisible.value = true
  loadMyTherapists()
}

async function confirmReassign() {
  if (selectedTherapistId.value === null) {
    ElMessage.warning('请选择技师')
    return
  }
  reassignLoading.value = true
  try {
    await reassignOrder(reassignOrderNo.value, {
      therapistId: selectedTherapistId.value,
      remark: reassignRemark.value || undefined,
    })
    ElMessage.success('改派成功')
    reassignVisible.value = false
    loadData()
  }
  finally {
    reassignLoading.value = false
  }
}

// ---- 催技师（status∈[2,3]，1 次/5min 频控） ----
async function handleUrge(row: IDispatchOrderResp) {
  try {
    const resp = await urgeOrder(row.orderNo)
    ElMessage.success(`已催单（累计 ${resp.urgeCount} 次，${resp.nextUrgeAfterSec}s 后可再次催单）`)
  }
  catch {
    // 频控超限等错误由 request 拦截器统一提示
  }
}

function statusTagType(status: number) {
  if (status === 7 || status === 13)
    return 'success'
  if (status === 12 || status === 11)
    return 'info'
  if (status === 9 || status === 10)
    return 'warning'
  if (status === 0)
    return 'danger'
  return 'primary'
}

function onlineTagType(status: number) {
  if (status === 1)
    return 'success'
  if (status === 2)
    return 'warning'
  if (status === 3)
    return 'danger'
  return 'info'
}

onMounted(loadData)
</script>

<template>
  <div>
    <!-- 状态 Tab -->
    <el-card shadow="never" class="tab-bar">
      <el-radio-group v-model="activeStatus" @change="handleTabChange">
        <el-radio-button
          v-for="tab in statusTabs"
          :key="String(tab.value)"
          :value="tab.value"
        >
          {{ tab.label }}
        </el-radio-button>
      </el-radio-group>
    </el-card>

    <!-- 订单表格 -->
    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="orderNo" label="订单号" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link type="primary" @click="goDetail(row.orderNo)">
              {{ row.orderNo }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="serviceName" label="服务项目" min-width="120">
          <template #default="{ row }">
            {{ row.serviceName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ row.statusLabel || enumLabel(ORDER_STATUS_MAP, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="服务地址" min-width="200" show-overflow-tooltip />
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
        <el-table-column prop="createdAt" label="下单时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row.orderNo)">
              详情
            </el-button>
            <el-button v-if="row.status === 2" link type="warning" @click="openReassign(row)">
              改派
            </el-button>
            <el-button v-if="row.status === 2 || row.status === 3" link type="success" @click="handleUrge(row)">
              催技师
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && list.length === 0" description="暂无订单" />
    </el-card>

    <!-- 改派弹窗 -->
    <el-dialog v-model="reassignVisible" title="改派技师" width="640px">
      <el-table
        :data="myTherapists"
        highlight-current-row
        max-height="320"
        @current-change="(row: IMerchantTherapistResp | null) => (selectedTherapistId = row ? Number(row.id) : null)"
      >
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="mobile" label="手机号" width="130" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="onlineTagType(row.onlineStatus)" size="small">
              {{ enumLabel(ONLINE_STATUS_MAP, row.onlineStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="等级" width="80">
          <template #default="{ row }">
            {{ enumLabel(THERAPIST_LEVEL_MAP, row.level) }}
          </template>
        </el-table-column>
        <el-table-column prop="totalOrders" label="完成单数" width="90" align="right" />
        <el-table-column prop="rating" label="评分" width="70" align="right" />
      </el-table>

      <el-form label-position="top" style="margin-top: 12px">
        <el-form-item label="改派备注（可选）">
          <el-input
            v-model="reassignRemark"
            type="textarea"
            :rows="2"
            maxlength="256"
            show-word-limit
            placeholder="改派原因等备注信息"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="reassignVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="reassignLoading" @click="confirmReassign">
          确认改派
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.tab-bar {
  margin-bottom: 12px;
}

.tab-bar :deep(.el-radio-group) {
  flex-wrap: wrap;
}
</style>