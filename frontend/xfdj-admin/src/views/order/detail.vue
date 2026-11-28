<script setup lang="ts">
defineOptions({ name: 'OrderDetail' })
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getAdminOrderDetail, getAdminOrderFullTrack } from '@/api/admin'
import type { IOrderDetailResp, IAdminFullTrackResp } from '@/api/admin'
import { fenToYuan, formatTime, ORDER_STATUS_MAP, OPERATOR_TYPE_MAP } from '@/utils/format'

const route = useRoute()
const orderNo = route.params.orderNo as string

const loading = ref(false)
const detail = ref<IOrderDetailResp | null>(null)
const track = ref<IAdminFullTrackResp | null>(null)
const trackError = ref(false)

const address = computed(() => {
  if (!detail.value?.addressSnapshot)
    return null
  try {
    return JSON.parse(detail.value.addressSnapshot) as Record<string, string>
  }
  catch {
    return null
  }
})

async function loadTrack() {
  trackError.value = false
  try {
    track.value = await getAdminOrderFullTrack(orderNo)
  }
  catch {
    track.value = null
    trackError.value = true
  }
}

async function loadData() {
  loading.value = true
  try {
    const [d] = await Promise.all([
      getAdminOrderDetail(orderNo),
      loadTrack(),
    ])
    detail.value = d
  }
  finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div v-loading="loading">
    <el-page-header content="订单详情" @back="$router.back()" />

    <!-- 订单基本信息 -->
    <el-card v-if="detail" shadow="never" class="section">
      <template #header>
        <el-tag>{{ detail.statusLabel || ORDER_STATUS_MAP[detail.status] }}</el-tag>
        <span class="order-no">{{ detail.orderNo }}</span>
      </template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="服务项目">
          {{ detail.serviceName }}
        </el-descriptions-item>
        <el-descriptions-item label="时长">
          {{ detail.duration }} 分钟
        </el-descriptions-item>
        <el-descriptions-item label="预约时间">
          {{ formatTime(detail.appointTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="订单金额">
          ¥{{ fenToYuan(detail.amount) }}
        </el-descriptions-item>
        <el-descriptions-item label="出行费">
          ¥{{ fenToYuan(detail.travelFee) }}
        </el-descriptions-item>
        <el-descriptions-item label="优惠抵扣">
          ¥{{ fenToYuan(detail.discountAmount) }}
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">
          <span class="amount">¥{{ fenToYuan(detail.payAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="技师ID">
          {{ detail.therapistId || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="商户ID">
          {{ detail.merchantId || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="支付时间">
          {{ formatTime(detail.payTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatTime(detail.createdAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="取消原因">
          {{ detail.cancelReason || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="用户备注" :span="3">
          {{ detail.userRemark || '-' }}
        </el-descriptions-item>
        <el-descriptions-item v-if="address" label="服务地址" :span="3">
          {{ address.contactName }} {{ address.contactMobile }} · {{ address.fullAddress || [address.province, address.city, address.district, address.detail].filter(Boolean).join('') }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card v-if="trackError" shadow="never" class="section">
      <el-alert
        type="error"
        show-icon
        :closable="false"
        title="履约轨迹与状态日志加载失败"
        description="订单资料已加载，轨迹记录请重试。"
      >
        <el-button link type="primary" @click="loadTrack">重试</el-button>
      </el-alert>
    </el-card>

    <!-- 履约轨迹 -->
    <el-card v-else-if="track && track.tracks.length > 0" shadow="never" class="section">
      <template #header>
        履约轨迹
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(point, idx) in track.tracks"
          :key="idx"
          :timestamp="formatTime(point.createdAt)"
          placement="top"
        >
          {{ point.eventTypeLabel }}
          <span v-if="point.longitude" class="track-coord">
            ({{ point.longitude }}, {{ point.latitude }})
          </span>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 状态变更日志 -->
    <el-card v-if="!trackError && track && track.statusLogs.length > 0" shadow="never" class="section">
      <template #header>
        状态变更日志
      </template>
      <el-table :data="track.statusLogs" stripe size="small">
        <el-table-column label="迁移" width="160">
          <template #default="{ row }">
            {{ row.fromStatus === null ? '创建' : ORDER_STATUS_MAP[row.fromStatus] }}
            →
            {{ ORDER_STATUS_MAP[row.toStatus] ?? row.toStatus }}
          </template>
        </el-table-column>
        <el-table-column prop="event" label="事件" width="140" />
        <el-table-column label="操作方" width="120">
          <template #default="{ row }">
            {{ OPERATOR_TYPE_MAP[row.operatorType] ?? row.operatorType }}
          </template>
        </el-table-column>
        <el-table-column prop="operatorId" label="操作方ID" min-width="160" show-overflow-tooltip />
        <el-table-column prop="reason" label="原因/备注" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.reason || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" width="170" />
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.section {
  margin-top: 12px;
}

.order-no {
  margin-left: 12px;
  font-weight: 600;
}

.amount {
  color: var(--el-color-danger);
  font-weight: 600;
}

.track-coord {
  margin-left: 8px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>