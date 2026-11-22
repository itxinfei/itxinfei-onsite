<script setup lang="ts">
defineOptions({ name: 'OrderListPage' })

import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import AppIcon from '@/components/AppIcon.vue'
import {
  assignOrder,
  getMerchantOrderDetail,
  getMerchantOrderList,
  getMerchantOrderTrack,
  getMerchantServiceList,
  getMerchantTherapistList,
  getNearbyTherapists,
  reassignOrder,
  urgeOrder,
} from '@/api/merchant'
import type {
  IDispatchOrderResp,
  IOrderDetailResp,
  ITrackPointResp,
  IMerchantServiceResp,
  IMerchantTherapistResp,
  INearbyTherapistResp,
} from '@/api/merchant'
import { enumLabel, fenToYuan, formatTime, ONLINE_STATUS_MAP, ORDER_STATUS_MAP, THERAPIST_LEVEL_MAP, TRACK_EVENT_MAP } from '@/utils/format'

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

// ==================== 筛选栏（39 §3.2 ① 折叠区；08 order/list 仅 status → 其余条件 M1 静态，O-100） ====================
const filterExpanded = ref(false)
const filterForm = ref({
  orderNo: '',
  contactMobile: '',
  therapistId: '' as string,
  status: undefined as number | undefined,
  serviceId: '',
  dateRange: [] as string[],
})
const filterTherapists = ref<IMerchantTherapistResp[]>([])
const filterServices = ref<IMerchantServiceResp[]>([])

async function loadFilterOptions() {
  const [t, s] = await Promise.allSettled([getMerchantTherapistList(), getMerchantServiceList()])
  if (t.status === 'fulfilled')
    filterTherapists.value = t.value
  if (s.status === 'fulfilled')
    filterServices.value = s.value
}

function handleFilterQuery() {
  const hasAdvanced = filterForm.value.orderNo
    || filterForm.value.contactMobile
    || filterForm.value.therapistId
    || filterForm.value.serviceId
    || filterForm.value.dateRange.length
  if (hasAdvanced) {
    ElMessage.info('M1 未开放：08 订单列表仅支持 status 筛选（45 §8 O-100），其余条件待契约补齐')
    return
  }
  activeStatus.value = filterForm.value.status
  loadData()
}

function handleFilterReset() {
  filterForm.value = {
    orderNo: '',
    contactMobile: '',
    therapistId: '',
    status: undefined,
    serviceId: '',
    dateRange: [],
  }
  activeStatus.value = undefined
  loadData()
}

// ==================== 订单详情抽屉（39 §3.6 右侧抽屉 60% 宽） ====================
const drawerVisible = ref(false)
const drawerLoading = ref(false)
const drawerOrderNo = ref('')
const drawerDetail = ref<IOrderDetailResp | null>(null)
const drawerTrack = ref<ITrackPointResp[]>([])
/** 派单模式：态=1 待接单时露出「派单操作」区（39 §3.6） */
const dispatchMode = ref(false)

/** 地址快照 JSON 展开（07 §2 order.address_snapshot：name/mobile/address/longitude/latitude） */
const addressInfo = computed(() => {
  if (!drawerDetail.value?.addressSnapshot)
    return null
  try {
    return JSON.parse(drawerDetail.value.addressSnapshot) as Record<string, unknown>
  }
  catch {
    return null
  }
})

/** 派单候选技师（08 §4.4 nearby-therapists 优先，缺经纬度回退技师列表） */
const dispatchOptions = ref<{ id: string; name: string; onlineStatus: number; distance?: number }[]>([])
const selectedTherapistId = ref<string>('')
const notifyWechat = ref(true)
const notifySms = ref(true)
const assigning = ref(false)

async function openDrawer(row: IDispatchOrderResp) {
  drawerOrderNo.value = row.orderNo
  drawerDetail.value = null
  drawerTrack.value = []
  dispatchMode.value = row.status === 1
  selectedTherapistId.value = ''
  notifyWechat.value = true
  notifySms.value = true
  drawerVisible.value = true
  await loadDrawerDetail()
  await loadDispatchOptions()
}

async function loadDrawerDetail() {
  drawerLoading.value = true
  try {
    const [d, t] = await Promise.allSettled([
      getMerchantOrderDetail(drawerOrderNo.value),
      getMerchantOrderTrack(drawerOrderNo.value),
    ])
    if (d.status === 'fulfilled')
      drawerDetail.value = d.value
    if (t.status === 'fulfilled')
      drawerTrack.value = t.value
  }
  finally {
    drawerLoading.value = false
  }
}

async function loadDispatchOptions() {
  const lng = Number(addressInfo.value?.longitude)
  const lat = Number(addressInfo.value?.latitude)
  if (Number.isFinite(lng) && Number.isFinite(lat)) {
    try {
      const nearby = await getNearbyTherapists(lng, lat)
      dispatchOptions.value = nearby.map((t: INearbyTherapistResp) => ({
        id: t.therapistId,
        name: t.name,
        onlineStatus: t.onlineStatus,
        distance: t.distance,
      }))
      return
    }
    catch {
      // 回退技师列表
    }
  }
  try {
    const all = await getMerchantTherapistList()
    dispatchOptions.value = all.map((t: IMerchantTherapistResp) => ({
      id: t.id,
      name: t.name,
      onlineStatus: t.onlineStatus,
    }))
  }
  catch {
    dispatchOptions.value = []
  }
}

async function confirmAssign() {
  if (!selectedTherapistId.value) {
    ElMessage.warning('请选择技师')
    return
  }
  assigning.value = true
  try {
    await assignOrder(drawerOrderNo.value, { therapistId: Number(selectedTherapistId.value) })
    ElMessage.success('派单成功')
    drawerVisible.value = false
    loadData()
  }
  finally {
    assigning.value = false
  }
}

function trackIconType(eventType: number) {
  if (eventType === 9 || eventType === 5)
    return 'danger'
  if (eventType === 4)
    return 'success'
  return 'primary'
}

function trackLabel(point: ITrackPointResp) {
  return point.eventTypeLabel || enumLabel(TRACK_EVENT_MAP, point.eventType)
}

// ==================== 取消订单（39 §3.5 态 1；08 无商户端取消契约 → M1 静态终态，O-100） ====================
const cancelVisible = ref(false)
const cancelLoading = ref(false)
const cancelOrderNo = ref('')

function openCancel(orderNo: string) {
  cancelOrderNo.value = orderNo
  cancelVisible.value = true
}

async function confirmCancel() {
  // M1 静态终态：08 仅有 C 端 POST /api/v1/user/order/{orderNo}/cancel，无商户端取消契约（45 §8 O-100）
  cancelLoading.value = true
  try {
    ElMessage.info('M1 未开放：商户端无取消订单契约，请引导用户在 C 端自助取消')
  }
  finally {
    cancelLoading.value = false
    cancelVisible.value = false
  }
}

// ==================== 退款审批（39 §3.5 态 9/10；08 仅 admin refund audit → M1 静态终态，O-100） ====================
const refundVisible = ref(false)
const refundLoading = ref(false)
const refundOrder = ref<IDispatchOrderResp | null>(null)
const refundRemark = ref('')

function openRefund(row: IDispatchOrderResp) {
  refundOrder.value = row
  refundRemark.value = ''
  refundVisible.value = true
}

async function submitRefund(action: 'approve' | 'reject') {
  // M1 静态终态：08 退款审核为 admin POST /api/v1/admin/refund/{id}/audit，商户端无审批契约（45 §8 O-100）
  refundLoading.value = true
  try {
    ElMessage.info(
      `M1 未开放：退款审批在运营后台（08 §5.4 admin refund audit），商户端仅可查看；本次操作=${action === 'approve' ? '通过' : '驳回'}`,
    )
    refundVisible.value = false
  }
  finally {
    refundLoading.value = false
  }
}

// ---- 改派弹窗（status=2 已派单） ----
const reassignVisible = ref(false)
const reassignLoading = ref(false)
const reassignOrderNo = ref('')
const reassignRemark = ref('')
const selectedReassignId = ref<number | null>(null)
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
  selectedReassignId.value = null
  reassignVisible.value = true
  loadMyTherapists()
}

async function confirmReassign() {
  if (selectedReassignId.value === null) {
    ElMessage.warning('请选择技师')
    return
  }
  reassignLoading.value = true
  try {
    await reassignOrder(reassignOrderNo.value, {
      therapistId: selectedReassignId.value,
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

onMounted(() => {
  loadData()
  loadFilterOptions()
})
</script>

<template>
  <div>
    <!-- 页头（39 §3.1：标题 + 操作说明 + 导出） -->
    <div class="page-head">
      <div>
        <h1>订单管理</h1>
        <p>接单派单 · 改派催单 · 退款审批，全链路在此操作</p>
      </div>
      <div class="actions">
        <button class="btn btn--sm" type="button" disabled title="报表导出在后续版本接入">
          <AppIcon name="i-download" :size="14" />
          导出
        </button>
      </div>
    </div>

    <!-- ① 筛选栏（39 §3.2 折叠区） -->
    <el-card shadow="never" class="filter-bar">
      <el-form :inline="true" class="filter-form">
        <el-form-item label="订单号">
          <el-input v-model="filterForm.orderNo" placeholder="订单号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="用户手机">
          <el-input v-model="filterForm.contactMobile" placeholder="用户手机" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item v-if="filterExpanded" label="技师">
          <el-select v-model="filterForm.therapistId" placeholder="全部技师" clearable style="width: 140px">
            <el-option
              v-for="t in filterTherapists"
              :key="t.id"
              :value="t.id"
              :label="t.name"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="filterExpanded" label="订单状态">
          <el-select v-model="filterForm.status" placeholder="全部" clearable style="width: 130px">
            <el-option
              v-for="tab in statusTabs.filter(t => t.value !== undefined)"
              :key="String(tab.value)"
              :value="tab.value"
              :label="tab.label"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="filterExpanded" label="服务类型">
          <el-select v-model="filterForm.serviceId" placeholder="全部" clearable style="width: 140px">
            <el-option
              v-for="s in filterServices"
              :key="s.id"
              :value="s.id"
              :label="s.name"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="filterExpanded" label="日期">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始"
            end-placeholder="结束"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button @click="filterExpanded = !filterExpanded">
            {{ filterExpanded ? '收起筛选' : '展开筛选' }}
          </el-button>
          <el-button @click="handleFilterReset">
            重置
          </el-button>
          <el-button type="primary" @click="handleFilterQuery">
            查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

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
        <el-table-column prop="orderNo" label="订单号" min-width="200" show-overflow-tooltip />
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
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDrawer(row)">
              详情
            </el-button>
            <el-button v-if="row.status === 1" link type="primary" @click="openDrawer(row)">
              派单
            </el-button>
            <el-button v-if="row.status === 2" link type="warning" @click="openReassign(row)">
              改派
            </el-button>
            <el-button v-if="row.status === 2 || row.status === 3" link type="success" @click="handleUrge(row)">
              催技师
            </el-button>
            <el-button v-if="row.status === 9 || row.status === 10" link type="danger" @click="openRefund(row)">
              审批
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && list.length === 0" description="暂无订单" />
    </el-card>

    <!-- 订单详情抽屉（39 §3.6） -->
    <el-drawer v-model="drawerVisible" size="60%" :with-header="false" class="order-drawer">
      <div class="drawer-head">
        <h2>{{ drawerDetail?.orderNo || drawerOrderNo }}</h2>
        <el-tag v-if="drawerDetail" :type="statusTagType(drawerDetail.status)">
          {{ drawerDetail.statusLabel || enumLabel(ORDER_STATUS_MAP, drawerDetail.status) }}
        </el-tag>
        <el-button class="drawer-close" link aria-label="关闭抽屉" @click="drawerVisible = false">
          <AppIcon name="i-close" :size="16" aria-hidden="true" />
        </el-button>
      </div>

      <div class="drawer-body" v-loading="drawerLoading">
        <template v-if="drawerDetail">
          <!-- 服务信息 -->
          <section class="detail-block">
            <h3>服务信息</h3>
            <div class="detail-row">
              <span class="k">服务项目</span>
              <span class="v">{{ drawerDetail.serviceName }} {{ drawerDetail.duration }}min</span>
            </div>
            <div class="detail-row">
              <span class="k">服务金额</span>
              <span class="v num">¥{{ fenToYuan(drawerDetail.payAmount) }}</span>
            </div>
            <div class="detail-row">
              <span class="k">服务时段</span>
              <span class="v">{{ formatTime(drawerDetail.appointTime) }}</span>
            </div>
            <div class="detail-row">
              <span class="k">用户地址</span>
              <span class="v">{{ addressInfo?.address || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="k">联系手机</span>
              <span class="v">{{ addressInfo?.mobile || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="k">订单备注</span>
              <span class="v">{{ drawerDetail.userRemark || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="k">下单时间</span>
              <span class="v">{{ formatTime(drawerDetail.createdAt) }}</span>
            </div>
          </section>

          <!-- 用户信息（39 §3.6；08 detail 无用户名字段，M1 匿名保护终态） -->
          <section class="detail-block">
            <h3>用户信息</h3>
            <div class="detail-row">
              <span class="k">用户</span>
              <span class="v">{{ addressInfo?.name || '匿名保护' }}</span>
            </div>
            <div class="detail-row">
              <span class="k">历史回购</span>
              <span class="v">-</span>
            </div>
          </section>

          <!-- 派单操作（态=1 待接单时露出，39 §3.6） -->
          <section v-if="dispatchMode" class="detail-block">
            <h3>派单操作</h3>
            <el-form label-position="top">
              <el-form-item label="选择技师">
                <el-select v-model="selectedTherapistId" placeholder="选择技师" style="width: 100%">
                  <el-option
                    v-for="t in dispatchOptions"
                    :key="t.id"
                    :value="t.id"
                    :label="`${t.name}（${enumLabel(ONLINE_STATUS_MAP, t.onlineStatus)}${t.distance != null ? ` · ${t.distance}km` : ''}）`"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="通知技师">
                <el-checkbox v-model="notifyWechat">微信语音推送</el-checkbox>
                <el-checkbox v-model="notifySms">短信提醒</el-checkbox>
              </el-form-item>
            </el-form>
          </section>

          <!-- 履约时间轴 -->
          <section class="detail-block">
            <h3>履约时间轴</h3>
            <el-empty v-if="drawerTrack.length === 0" description="暂无轨迹记录" :image-size="40" />
            <el-timeline v-else>
              <el-timeline-item
                v-for="(point, idx) in drawerTrack"
                :key="idx"
                :timestamp="formatTime(point.createdAt)"
                :type="trackIconType(point.eventType)"
                placement="top"
              >
                <div class="track-item">
                  <span class="track-item__label">{{ trackLabel(point) }}</span>
                  <span v-if="point.longitude && point.latitude" class="track-item__geo">
                    ({{ point.longitude }}, {{ point.latitude }})
                  </span>
                </div>
              </el-timeline-item>
            </el-timeline>
          </section>
        </template>
      </div>

      <div class="drawer-foot">
        <el-button
          v-if="drawerDetail && drawerDetail.status === 1"
          @click="openCancel(drawerDetail.orderNo)"
        >
          取消订单
        </el-button>
        <el-button
          v-if="dispatchMode"
          type="primary"
          :loading="assigning"
          @click="confirmAssign"
        >
          确认派单
        </el-button>
      </div>
    </el-drawer>

    <!-- 改派弹窗 -->
    <el-dialog v-model="reassignVisible" title="改派技师" width="640px">
      <el-table
        :data="myTherapists"
        highlight-current-row
        max-height="320"
        @current-change="(row: IMerchantTherapistResp | null) => (selectedReassignId = row ? Number(row.id) : null)"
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

    <!-- 取消订单确认（M1 静态终态，O-100） -->
    <el-dialog v-model="cancelVisible" title="取消订单" width="440px">
      <p>确认取消订单将触发退款流程（按 07 refund_rule 档位试算）。</p>
      <template #footer>
        <el-button @click="cancelVisible = false">
          再想想
        </el-button>
        <el-button type="danger" :loading="cancelLoading" @click="confirmCancel">
          确认取消
        </el-button>
      </template>
    </el-dialog>

    <!-- 退款审批（39 §3.5；M1 静态终态，O-100） -->
    <el-dialog v-model="refundVisible" title="退款审批" width="480px">
      <template v-if="refundOrder">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="订单号">
            {{ refundOrder.orderNo }}
          </el-descriptions-item>
          <el-descriptions-item label="服务项目">
            {{ refundOrder.serviceName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="实付金额">
            ¥{{ fenToYuan(refundOrder.payAmount) }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            {{ refundOrder.statusLabel || enumLabel(ORDER_STATUS_MAP, refundOrder.status) }}
          </el-descriptions-item>
        </el-descriptions>
        <el-form label-position="top" style="margin-top: 12px">
          <el-form-item label="审批意见">
            <el-input
              v-model="refundRemark"
              type="textarea"
              :rows="2"
              maxlength="256"
              show-word-limit
              placeholder="退款审批备注"
            />
          </el-form-item>
        </el-form>
      </template>
      <template #footer>
        <el-button @click="refundVisible = false">
          取消
        </el-button>
        <el-button type="danger" plain @click="submitRefund('reject')">
          驳回
        </el-button>
        <el-button type="primary" :loading="refundLoading" @click="submitRefund('approve')">
          通过
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.filter-bar {
  margin-bottom: 12px;
}

.filter-bar .filter-form {
  row-gap: var(--space-2xs);
}

.tab-bar {
  margin-bottom: 12px;
}

.tab-bar :deep(.el-radio-group) {
  flex-wrap: wrap;
}

/* 抽屉（39 §3.6） */
.order-drawer :deep(.el-drawer__body) {
  padding: 0;
}

.drawer-head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md) 20px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.drawer-head h2 {
  margin: 0;
  font-size: var(--text-lg);
  font-weight: 600;
}

.drawer-close {
  margin-left: auto;
}

.drawer-body {
  padding: var(--space-md) 20px;
}

.detail-block {
  margin-bottom: 20px;
}

.detail-block h3 {
  margin: 0 0 10px;
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}

.detail-row {
  display: flex;
  justify-content: space-between;
  gap: var(--space-md);
  padding: 6px 0;
  font-size: var(--text-sm);
}

.detail-row .k {
  color: var(--color-ink-2);
}

.detail-row .v {
  text-align: right;
}

.detail-row .v.num {
  color: var(--color-alert-text);
  font-weight: 600;
}

.track-item {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.track-item__label {
  font-weight: 500;
}

.track-item__geo {
  font-size: var(--text-xs);
  color: var(--color-ink-2);
}

.drawer-foot {
  display: flex;
  gap: var(--space-sm);
  padding: var(--space-sm) 20px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.drawer-foot .el-button {
  flex: 1;
}
</style>
