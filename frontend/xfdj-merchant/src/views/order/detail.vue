<script setup lang="ts">
defineOptions({ name: 'OrderDetailPage' })

import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { getMerchantOrderDetail, getMerchantOrderTrack } from '@/api/merchant'
import type { IOrderDetailResp, ITrackPointResp } from '@/api/merchant'
import { enumLabel, fenToYuan, formatTime, ORDER_STATUS_MAP, TRACK_EVENT_MAP } from '@/utils/format'

const route = useRoute()

const loading = ref(false)
const loadError = ref(false)
const trackLoading = ref(false)
const trackError = ref(false)
const detail = ref<IOrderDetailResp | null>(null)
const track = ref<ITrackPointResp[]>([])

const orderNo = computed(() => route.params.orderNo as string)

/** 地址快照 JSON 展开 */
const addressInfo = computed(() => {
  if (!detail.value?.addressSnapshot)
    return null
  try {
    return JSON.parse(detail.value.addressSnapshot) as Record<string, unknown>
  }
  catch {
    return null
  }
})

async function loadTrack() {
  trackLoading.value = true
  trackError.value = false
  try {
    track.value = await getMerchantOrderTrack(orderNo.value)
  }
  catch {
    track.value = []
    trackError.value = true
  }
  finally {
    trackLoading.value = false
  }
}

async function loadData() {
  loading.value = true
  loadError.value = false
  trackError.value = false
  track.value = []
  try {
    detail.value = await getMerchantOrderDetail(orderNo.value)
  }
  catch {
    detail.value = null
    loadError.value = true
  }
  finally {
    loading.value = false
  }
  if (!loadError.value)
    await loadTrack()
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

function trackIconType(eventType: number) {
  if (eventType === 9 || eventType === 5)
    return 'danger'
  if (eventType === 4)
    return 'success'
  return 'primary'
}

onMounted(loadData)
</script>

<template>
  <div v-loading="loading">
    <el-page-header content="订单详情" @back="$router.back()" />

    <div v-if="loadError" class="load-error" role="alert">
      <p>订单数据加载失败，请检查网络后重试。</p>
      <button class="btn btn--sm" type="button" @click="loadData">重新加载</button>
    </div>

    <template v-else-if="detail">
      <!-- 基本信息 -->
      <el-card shadow="never" class="section">
        <template #header>
          <div class="section-header">
            <span>基本信息</span>
            <el-tag :type="statusTagType(detail.status)" size="large">
              {{ detail.statusLabel || enumLabel(ORDER_STATUS_MAP, detail.status) }}
            </el-tag>
          </div>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="订单号">
            {{ detail.orderNo }}
          </el-descriptions-item>
          <el-descriptions-item label="服务项目">
            {{ detail.serviceName }}
          </el-descriptions-item>
          <el-descriptions-item label="时长">
            {{ detail.duration }} 分钟
          </el-descriptions-item>
          <el-descriptions-item label="预约时间">
            {{ formatTime(detail.appointTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="技师 ID">
            {{ detail.therapistId || '未派单' }}
          </el-descriptions-item>
          <el-descriptions-item label="下单时间">
            {{ formatTime(detail.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="支付时间">
            {{ formatTime(detail.payTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="用户备注" :span="2">
            {{ detail.userRemark || '-' }}
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.cancelReason" label="取消原因" :span="3">
            {{ detail.cancelReason }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 金额明细 -->
      <el-card shadow="never" class="section">
        <template #header>
          金额明细
        </template>
        <el-descriptions :column="4" border>
          <el-descriptions-item label="订单金额">
            ¥{{ fenToYuan(detail.amount) }}
          </el-descriptions-item>
          <el-descriptions-item label="出行费">
            ¥{{ fenToYuan(detail.travelFee) }}
          </el-descriptions-item>
          <el-descriptions-item label="优惠抵扣">
            -¥{{ fenToYuan(detail.discountAmount) }}
          </el-descriptions-item>
          <el-descriptions-item label="实付金额">
            <span class="amount-highlight">¥{{ fenToYuan(detail.payAmount) }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 服务地址 -->
      <el-card shadow="never" class="section">
        <template #header>
          服务地址
        </template>
        <template v-if="addressInfo">
          <el-descriptions :column="2" border>
            <el-descriptions-item v-for="(val, key) in addressInfo" :key="String(key)" :label="String(key)">
              {{ val }}
            </el-descriptions-item>
          </el-descriptions>
        </template>
        <el-empty v-else description="无地址快照" :image-size="40" />
      </el-card>

      <!-- 履约轨迹 -->
      <el-card shadow="never" class="section">
        <template #header>
          履约轨迹
        </template>
        <div v-if="trackError" class="load-error" role="alert">
          <p>履约轨迹加载失败，请检查网络后重试。</p>
          <button class="btn btn--sm" type="button" @click="loadTrack">重新加载轨迹</button>
        </div>
        <el-empty v-else-if="trackLoading" description="轨迹加载中..." :image-size="60" />
        <el-empty v-else-if="track.length === 0" description="暂无轨迹记录" :image-size="60" />
        <el-timeline v-else>
          <el-timeline-item
            v-for="(point, idx) in track"
            :key="idx"
            :timestamp="formatTime(point.createdAt)"
            :type="trackIconType(point.eventType)"
            placement="top"
          >
            <div class="track-item">
              <span class="track-item__label">{{ point.eventTypeLabel || enumLabel(TRACK_EVENT_MAP, point.eventType) }}</span>
              <span v-if="point.longitude && point.latitude" class="track-item__geo">
                ({{ point.longitude }}, {{ point.latitude }})
              </span>
              <el-image
                v-if="point.snapshotImage"
                :src="point.snapshotImage"
                :preview-src-list="[point.snapshotImage]"
                fit="cover"
                class="track-item__img"
              />
            </div>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </template>

    <el-empty v-else-if="!loading" description="订单不存在或无权查看" />
  </div>
</template>

<style scoped>
.section {
  margin-top: 16px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.amount-highlight {
  font-size: var(--text-base);
  font-weight: 600;
  color: var(--color-alert-text);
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

.track-item__img {
  width: 60px;
  height: 60px;
  border-radius: 4px;
}
</style>