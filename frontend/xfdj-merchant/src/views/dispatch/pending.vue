<script setup lang="ts">
defineOptions({ name: 'DispatchPending' })

import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  assignOrder,
  getMerchantTherapistList,
  getNearbyTherapists,
  getPendingOrders,
  rejectOrder,
} from '@/api/merchant'
import type { IDispatchOrderResp, IMerchantTherapistResp, INearbyTherapistResp } from '@/api/merchant'
import { asArray, enumLabel, fenToYuan, formatTime, NEARBY_LEVEL_MAP, ONLINE_STATUS_MAP, THERAPIST_LEVEL_MAP } from '@/utils/format'
import { useAuthStore } from '@/store/auth'

const authStore = useAuthStore()

const loading = ref(false)
const loadError = ref(false)
const list = ref<IDispatchOrderResp[]>([])
const myTherapistError = ref(false)
const nearbyTherapistError = ref(false)

// ---- 指派弹窗 ----
const assignVisible = ref(false)
const assignLoading = ref(false)
const assignOrderNo = ref('')
const assignRemark = ref('')
const selectedTherapistId = ref<string | null>(null)
const myTherapists = ref<IMerchantTherapistResp[]>([])
const nearbyTherapists = ref<INearbyTherapistResp[]>([])
const assignTab = ref<'my' | 'nearby'>('my')

// ---- 拒单弹窗 ----
const rejectVisible = ref(false)
const rejectLoading = ref(false)
const rejectOrderNo = ref('')
const rejectReason = ref('')

/** 拉取待接单池（08 §4.4 GET /pending，后端已实现） */
async function loadPending() {
  loading.value = true
  loadError.value = false
  try {
    list.value = asArray(await getPendingOrders())
  }
  catch {
    list.value = []
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

/** 拉取我的在岗技师（指派弹窗用） */
async function loadMyTherapists() {
  myTherapistError.value = false
  try {
    myTherapists.value = asArray(await getMerchantTherapistList())
  }
  catch {
    myTherapists.value = []
    myTherapistError.value = true
  }
}

/** 拉取附近可派技师（Redis GEO，需要商户坐标） */
async function loadNearbyTherapists() {
  nearbyTherapistError.value = false
  const info = authStore.merchantInfo
  if (!info?.longitude || !info?.latitude) {
    ElMessage.warning('商户坐标未设置，无法搜索附近技师')
    return
  }
  try {
    nearbyTherapists.value = asArray(await getNearbyTherapists(Number(info.longitude), Number(info.latitude)))
  }
  catch {
    nearbyTherapists.value = []
    nearbyTherapistError.value = true
  }
}

/** 打开指派弹窗 */
function openAssign(row: IDispatchOrderResp) {
  assignOrderNo.value = row.orderNo
  assignRemark.value = ''
  selectedTherapistId.value = null
  assignTab.value = 'my'
  assignVisible.value = true
  loadMyTherapists()
}

/** 切换弹窗 Tab */
function handleTabChange(tab: string) {
  selectedTherapistId.value = null
  if (tab === 'nearby' && nearbyTherapists.value.length === 0)
    loadNearbyTherapists()
}

/** 确认指派/改派 */
async function confirmAssign() {
  if (assignLoading.value)
    return
  if (selectedTherapistId.value === null) {
    ElMessage.warning('请选择技师')
    return
  }
  assignLoading.value = true
  try {
    const payload = { therapistId: selectedTherapistId.value, remark: assignRemark.value || undefined }
    await assignOrder(assignOrderNo.value, payload)
    ElMessage.success('指派成功')
    assignVisible.value = false
    loadPending()
  }
  finally {
    assignLoading.value = false
  }
}

/** 打开拒单弹窗 */
function openReject(row: IDispatchOrderResp) {
  rejectOrderNo.value = row.orderNo
  rejectReason.value = ''
  rejectVisible.value = true
}

/** 确认拒单 */
async function confirmReject() {
  rejectLoading.value = true
  try {
    await rejectOrder(rejectOrderNo.value, { reason: rejectReason.value || undefined })
    ElMessage.success('拒单成功')
    rejectVisible.value = false
    loadPending()
  }
  finally {
    rejectLoading.value = false
  }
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

onMounted(loadPending)
</script>

<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>待接单池（已支付待指派）</span>
          <el-button @click="loadPending">
            刷新
          </el-button>
        </div>
      </template>

      <div v-if="loadError" class="load-error" role="alert">
        <p>待接单订单加载失败，请检查网络后重试。</p>
        <button class="btn btn--sm" type="button" @click="loadPending">重新加载</button>
      </div>
      <el-table v-else v-loading="loading" :data="list" stripe>
        <el-table-column prop="orderNo" label="订单号" min-width="160" show-overflow-tooltip />
        <el-table-column prop="serviceName" label="服务项目" min-width="110">
          <template #default="{ row }">
            {{ row.serviceName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="address" label="服务地址" min-width="130" show-overflow-tooltip />
        <el-table-column prop="appointTime" label="预约时间" width="150">
          <template #default="{ row }">
            {{ formatTime(row.appointTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="payAmount" label="实付金额" width="90" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.payAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" width="150">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openAssign(row)">
              指派
            </el-button>
            <el-button link type="danger" @click="openReject(row)">
              拒单
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loadError && !loading && list.length === 0" description="暂无待接单订单" />
    </el-card>

    <!-- 指派/改派弹窗 -->
    <el-dialog
      v-model="assignVisible"
      title="指派技师"
      width="640px"
    >
      <el-tabs v-model="assignTab" @tab-change="handleTabChange">
        <el-tab-pane label="我的技师" name="my">
          <div v-if="myTherapistError" class="load-error" role="alert">
            <p>我的技师加载失败，请重试。</p>
            <el-button link type="primary" @click="loadMyTherapists">重试</el-button>
          </div>
          <el-table
            v-else
            :data="myTherapists"
            highlight-current-row
            max-height="320"
            @current-change="(row: IMerchantTherapistResp | null) => (selectedTherapistId = row?.id ?? null)"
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
        </el-tab-pane>

        <el-tab-pane label="附近技师" name="nearby">
          <div v-if="nearbyTherapistError" class="load-error" role="alert">
            <p>附近技师加载失败，请重试。</p>
            <el-button link type="primary" @click="loadNearbyTherapists">重试</el-button>
          </div>
          <el-table
            v-else
            :data="nearbyTherapists"
            highlight-current-row
            max-height="320"
            @current-change="(row: INearbyTherapistResp | null) => (selectedTherapistId = row?.therapistId ?? null)"
          >
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column label="距离" width="100">
              <template #default="{ row }">
                {{ row.distance }} km
              </template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="onlineTagType(row.onlineStatus)" size="small">
                  {{ enumLabel(ONLINE_STATUS_MAP, row.onlineStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="等级" width="80">
              <template #default="{ row }">
                {{ enumLabel(NEARBY_LEVEL_MAP, row.level) }}
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>

      <el-form label-position="top" style="margin-top: var(--space-sm)">
        <el-form-item label="派单备注（可选）">
          <el-input
            v-model="assignRemark"
            type="textarea"
            :rows="2"
            maxlength="256"
            show-word-limit
            placeholder="请准时到达等备注信息"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="assignVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="assignLoading" @click="confirmAssign">
          确认指派
        </el-button>
      </template>
    </el-dialog>

    <!-- 拒单弹窗 -->
    <el-dialog v-model="rejectVisible" title="拒单确认" width="480px">
      <el-alert
        type="warning"
        :closable="false"
        title="拒单后订单将取消并全额退款给用户"
        style="margin-bottom: var(--space-md)"
      />
      <el-form label-position="top">
        <el-form-item label="拒单原因（可选）">
          <el-input
            v-model="rejectReason"
            type="textarea"
            :rows="3"
            maxlength="512"
            show-word-limit
            placeholder="请填写拒单原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">
          取消
        </el-button>
        <el-button type="danger" :loading="rejectLoading" @click="confirmReject">
          确认拒单
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>