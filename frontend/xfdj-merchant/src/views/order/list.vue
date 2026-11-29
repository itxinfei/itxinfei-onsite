<script setup lang="ts">
/**
 * 订单管理（商户端）—— 39 §3.1~§3.6 施工口径的装配页。
 *
 * 页面只留三件事：数据拉取、跨组件流程编排、M1 静态终态提示；
 * 视觉与表单结构按 39 §3.2/§3.3/§3.5/§3.6 拆进 _components（13 §19.2 页面 ≤400 行）：
 * - order-filter-bar.vue  筛选栏（折叠区，08 仅 status 生效，其余 O-100 占位）
 * - order-status-tabs.vue 状态 Tab（39 §3.3 → 25 态映射）
 * - order-table.vue       列表与行内入口（按前置态显隐）
 * - order-drawer.vue      详情抽屉（信息 / 派单 / 履约时间轴）
 * - reassign-dialog.vue   改派（status=2）
 * - cancel-order-dialog.vue / refund-audit-dialog.vue  两个 M1 静态终态弹窗
 * - order-utils.ts        状态标签、轨迹文案、地址快照解析、状态 Tab 数据共通口径
 */
import { asArray } from '@/utils/format'
defineOptions({ name: 'OrderListPage' })

import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import AppIcon from '@/components/AppIcon.vue'
import PageHead from '@/components/page-head.vue'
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
  IMerchantServiceResp,
  IMerchantTherapistResp,
  INearbyTherapistResp,
  ITrackPointResp,
} from '@/api/merchant'
import { ORDER_STATUS_TABS, parseAddressSnapshot } from './_components/order-utils'
import OrderFilterBar from './_components/order-filter-bar.vue'
import OrderStatusTabs from './_components/order-status-tabs.vue'
import OrderTable from './_components/order-table.vue'
import OrderDrawer from './_components/order-drawer.vue'
import ReassignDialog from './_components/reassign-dialog.vue'
import CancelOrderDialog from './_components/cancel-order-dialog.vue'
import RefundAuditDialog from './_components/refund-audit-dialog.vue'

// ==================== 列表 ====================
const loading = ref(false)
const loadError = ref(false)
const list = ref<IDispatchOrderResp[]>([])
/** 当前状态 Tab：undefined=全部 */
const activeStatus = ref<number | undefined>(undefined)

async function loadData() {
  loading.value = true
  loadError.value = false
  try {
    list.value = asArray(await getMerchantOrderList(activeStatus.value))
  }
  catch (error) {
    console.error('加载商户订单失败', error)
    list.value = []
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

function handleTabChange(status: number | undefined) {
  activeStatus.value = status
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

// ==================== 详情抽屉（39 §3.6） ====================
const drawerVisible = ref(false)
const drawerLoading = ref(false)
const drawerOrderNo = ref('')
const drawerDetail = ref<IOrderDetailResp | null>(null)
const drawerTrack = ref<ITrackPointResp[]>([])
const drawerError = ref(false)
const drawerTrackError = ref(false)
/** 派单模式：态=1 待接单时露出「派单操作」区 */
const dispatchMode = ref(false)
const dispatchOptions = ref<{ id: string, name: string, onlineStatus: number, distance?: number }[]>([])
const assigning = ref(false)
let drawerRequestSeq = 0

watch(() => drawerVisible.value, (open) => {
  if (!open)
    drawerRequestSeq++
})

onBeforeUnmount(() => {
  drawerRequestSeq++
})

async function openDrawer(row: IDispatchOrderResp) {
  drawerOrderNo.value = row.orderNo
  drawerDetail.value = null
  drawerTrack.value = []
  drawerError.value = false
  drawerTrackError.value = false
  dispatchOptions.value = []
  dispatchMode.value = row.status === 1
  drawerVisible.value = true
  await loadDrawerDetail()
}

async function loadDrawerDetail() {
  const orderNo = drawerOrderNo.value
  const requestId = ++drawerRequestSeq
  drawerLoading.value = true
  drawerError.value = false
  drawerTrackError.value = false
  try {
    const [d, t] = await Promise.allSettled([
      getMerchantOrderDetail(orderNo),
      getMerchantOrderTrack(orderNo),
    ])
    if (requestId !== drawerRequestSeq)
      return
    drawerError.value = d.status === 'rejected'
    drawerTrackError.value = t.status === 'rejected'
    if (d.status === 'fulfilled')
      drawerDetail.value = d.value
    if (t.status === 'fulfilled')
      drawerTrack.value = t.value
    if (d.status === 'fulfilled' && dispatchMode.value)
      await loadDispatchOptions(d.value.addressSnapshot, requestId)
  }
  finally {
    if (requestId === drawerRequestSeq)
      drawerLoading.value = false
  }
}

/** 派单候选：08 §4.4 nearby-therapists 优先，缺经纬度回退商户技师列表 */
async function loadDispatchOptions(addressSnapshot: string | undefined, requestId: number) {
  const address = parseAddressSnapshot(addressSnapshot)
  const lng = Number(address?.longitude)
  const lat = Number(address?.latitude)
  if (address?.longitude && address?.latitude && Number.isFinite(lng) && Number.isFinite(lat)) {
    try {
      const nearby = asArray<INearbyTherapistResp>(await getNearbyTherapists(lng, lat))
      if (requestId !== drawerRequestSeq)
        return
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
    const all = asArray<IMerchantTherapistResp>(await getMerchantTherapistList())
    if (requestId !== drawerRequestSeq)
      return
    dispatchOptions.value = all.map((t: IMerchantTherapistResp) => ({
      id: t.id,
      name: t.name,
      onlineStatus: t.onlineStatus,
    }))
  }
  catch {
    if (requestId === drawerRequestSeq)
      dispatchOptions.value = []
  }
}

async function confirmAssign(payload: { therapistId: string, notifyWechat: boolean, notifySms: boolean }) {
  if (assigning.value || !payload.therapistId || !drawerDetail.value || drawerDetail.value.orderNo !== drawerOrderNo.value) {
    ElMessage.warning('请选择技师')
    return
  }
  const orderNo = drawerOrderNo.value
  const requestId = drawerRequestSeq
  assigning.value = true
  try {
    // 08 只定义 therapistId，通知渠道开关 M1 不落到请求体（待契约补齐）
    await assignOrder(orderNo, { therapistId: payload.therapistId })
    if (requestId !== drawerRequestSeq)
      return
    ElMessage.success('派单成功')
    drawerVisible.value = false
    loadData()
  }
  finally {
    if (requestId === drawerRequestSeq)
      assigning.value = false
  }
}

// ==================== 取消订单（39 §3.5 态 1；08 无商户端取消契约 → M1 静态终态，O-100） ====================
const cancelVisible = ref(false)
const cancelOrderNo = ref('')

function openCancel(orderNo: string) {
  cancelOrderNo.value = orderNo
  cancelVisible.value = true
}

// ==================== 退款审批（39 §3.5 态 9/10；08 仅 admin refund audit → 商户端只读） ====================
const refundVisible = ref(false)
const refundOrder = ref<IDispatchOrderResp | null>(null)

function openRefund(row: IDispatchOrderResp) {
  refundOrder.value = row
  refundVisible.value = true
}

// ==================== 改派（status=2 已派单） ====================
const reassignVisible = ref(false)
const reassignLoading = ref(false)
const reassignOrderNo = ref('')
const myTherapists = ref<IMerchantTherapistResp[]>([])

async function loadMyTherapists() {
  try {
    myTherapists.value = asArray(await getMerchantTherapistList())
  }
  catch {
    myTherapists.value = []
  }
}

function openReassign(row: IDispatchOrderResp) {
  reassignOrderNo.value = row.orderNo
  reassignVisible.value = true
  loadMyTherapists()
}

async function confirmReassign(payload: { therapistId: string | null, remark?: string }) {
  if (reassignLoading.value)
    return
  if (payload.therapistId === null) {
    ElMessage.warning('请选择技师')
    return
  }
  reassignLoading.value = true
  try {
    await reassignOrder(reassignOrderNo.value, {
      therapistId: payload.therapistId,
      remark: payload.remark,
    })
    ElMessage.success('改派成功')
    reassignVisible.value = false
    loadData()
  }
  finally {
    reassignLoading.value = false
  }
}

// ==================== 催技师（status∈[2,3]，1 次/5min 频控） ====================
async function handleUrge(row: IDispatchOrderResp) {
  try {
    const resp = await urgeOrder(row.orderNo)
    ElMessage.success(`已催单（累计 ${resp.urgeCount} 次，${resp.nextUrgeAfterSec}s 后可再次催单）`)
  }
  catch {
    // 频控超限等错误由 request 拦截器统一提示
  }
}

onMounted(() => {
  loadData()
  loadFilterOptions()
})
</script>

<template>
  <div>
    <!-- 页头（39 §3.1：标题 + 操作说明 + 导出） -->
    <PageHead title="订单管理">
      接单派单 · 改派催单 · 退款审批，全链路在此操作
      <template #actions>
        <button class="btn btn--sm" type="button" disabled title="报表导出在后续版本接入">
          <AppIcon name="i-download" :size="14" />
          导出
        </button>
      </template>
    </PageHead>

    <OrderFilterBar
      v-model:form="filterForm"
      :expanded="filterExpanded"
      :therapists="filterTherapists"
      :services="filterServices"
      :status-tabs="ORDER_STATUS_TABS"
      @toggle="filterExpanded = !filterExpanded"
      @query="handleFilterQuery"
      @reset="handleFilterReset"
    />

    <OrderStatusTabs :tabs="ORDER_STATUS_TABS" :model-value="activeStatus" @change="handleTabChange" />

    <OrderTable
      :list="list"
      :loading="loading"
      :load-error="loadError"
      @retry="loadData"
      @detail="openDrawer"
      @reassign="openReassign"
      @urge="handleUrge"
      @refund="openRefund"
    />

    <OrderDrawer
      v-model:model-value="drawerVisible"
      :loading="drawerLoading"
      :order-no="drawerOrderNo"
      :detail="drawerDetail"
      :track="drawerTrack"
      :detail-error="drawerError"
      :track-error="drawerTrackError"
      :dispatch-mode="dispatchMode"
      :dispatch-options="dispatchOptions"
      :assigning="assigning"
      @assign="confirmAssign"
      @cancel="openCancel"
      @retry="loadDrawerDetail"
    />

    <ReassignDialog
      v-model:model-value="reassignVisible"
      :loading="reassignLoading"
      :order-no="reassignOrderNo"
      :therapists="myTherapists"
      @confirm="confirmReassign"
    />

    <CancelOrderDialog
      v-model:model-value="cancelVisible"
      :order-no="cancelOrderNo"
    />

    <RefundAuditDialog
      v-model:model-value="refundVisible"
      :order="refundOrder"
    />
  </div>
</template>
