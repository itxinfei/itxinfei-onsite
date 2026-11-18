<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue'
import { onLoad, onPullDownRefresh } from '@dcloudio/uni-app'
import {
  cancelOrder,
  confirmEnd,
  getOrderDetail,
  getOrderTrack,
  refundApply,
  urgeOrder,
} from '@/api/order'
import type { IOrderDetail, IOrderTrack } from '@/api/types/order'
import { ORDER_STATUS } from '@/api/types/order'
import { formatPrice } from '@/utils'

defineOptions({ name: 'OrderDetail' })

definePage({
  style: {
    navigationBarTitleText: '订单详情',
    enablePullDownRefresh: true,
  },
})

const orderNo = ref('')
const loading = ref(false)
const detail = ref<IOrderDetail | null>(null)
const track = ref<IOrderTrack | null>(null)

async function loadData() {
  if (!orderNo.value) return
  loading.value = true
  try {
    const [d, t] = await Promise.all([
      getOrderDetail(orderNo.value),
      getOrderTrack(orderNo.value).catch(() => null),
    ])
    detail.value = d
    track.value = t
  }
  catch (err) {
    console.error('加载订单详情失败', err)
  }
  finally {
    loading.value = false
  }
}

// ---- 14 态操作可见性 ----
const status = computed(() => detail.value?.status ?? -1)

const canPay = computed(() => status.value === ORDER_STATUS.PENDING_PAY)
const canCancel = computed(() => status.value === ORDER_STATUS.PENDING_PAY || status.value === ORDER_STATUS.PENDING_ACCEPT)
const canUrge = computed(() => status.value === ORDER_STATUS.PENDING_ACCEPT || status.value === ORDER_STATUS.PENDING_DISPATCH)
const canConfirmEnd = computed(() => status.value === ORDER_STATUS.IN_SERVICE)
const canReview = computed(() => status.value === ORDER_STATUS.COMPLETED)
const canRefund = computed(() => status.value === ORDER_STATUS.COMPLETED || status.value === ORDER_STATUS.SETTLEMENT_PENDING)
const showTrack = computed(() =>
  status.value >= ORDER_STATUS.ACCEPTED && status.value <= ORDER_STATUS.IN_SERVICE,
)

// ---- 操作 ----
function goPay() {
  uni.navigateTo({ url: `/pages/order/pay?orderNo=${orderNo.value}` })
}

async function handleCancel() {
  uni.showModal({
    title: '取消订单',
    content: '确定取消该订单吗？未支付订单取消无需退款。',
    editable: true,
    placeholderText: '请输入取消原因',
    success: async (res) => {
      if (res.confirm) {
        const reason = res.content || '用户主动取消'
        try {
          await cancelOrder(orderNo.value, reason)
          uni.showToast({ title: '订单已取消', icon: 'success' })
          loadData()
        }
        catch (err) {
          console.error('取消失败', err)
        }
      }
    },
  })
}

async function handleUrge() {
  try {
    const res = await urgeOrder(orderNo.value)
    uni.showToast({
      title: res.urgeCount > 1 ? `已催单${res.urgeCount}次` : '催单成功',
      icon: 'success',
    })
  }
  catch (err) {
    console.error('催单失败', err)
  }
}

async function handleConfirmEnd() {
  uni.showModal({
    title: '确认完成',
    content: '确认本次服务已完成？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await confirmEnd(orderNo.value)
          uni.showToast({ title: '服务已完成', icon: 'success' })
          loadData()
        }
        catch (err) {
          console.error('确认完成失败', err)
        }
      }
    },
  })
}

function goReview() {
  if (!detail.value) return
  uni.navigateTo({ url: `/pages/review/submit?orderId=${detail.value.orderId}&orderNo=${orderNo.value}&serviceName=${encodeURIComponent(detail.value.serviceName)}` })
}

// ---- 退款申请弹窗 ----
const refundVisible = ref(false)
const refundReason = ref('')

function openRefund() {
  refundReason.value = ''
  refundVisible.value = true
}

async function submitRefund() {
  if (!refundReason.value.trim()) {
    uni.showToast({ title: '请填写退款原因', icon: 'none' })
    return
  }
  try {
    const res = await refundApply(orderNo.value, { reason: refundReason.value.trim() })
    refundVisible.value = false
    uni.showModal({
      title: '退款申请已提交',
      content: `退款单号：${res.refundNo}\n退款金额：${formatPrice(res.refundAmount, true)}\n等待审核处理`,
      showCancel: false,
    })
    loadData()
  }
  catch (err) {
    console.error('退款申请失败', err)
  }
}

// ---- 地址快照解析 ----
const addressText = computed(() => {
  if (!detail.value?.addressSnapshot) return '-'
  try {
    const snap = JSON.parse(detail.value.addressSnapshot)
    return [snap.province, snap.city, snap.district, snap.detail].filter(Boolean).join('')
  }
  catch {
    return detail.value.addressSnapshot
  }
})

// ---- 状态步骤条（0-7 主流程） ----
const steps = [
  { status: ORDER_STATUS.PENDING_PAY, label: '待支付' },
  { status: ORDER_STATUS.PENDING_ACCEPT, label: '待接单' },
  { status: ORDER_STATUS.ACCEPTED, label: '已接单' },
  { status: ORDER_STATUS.DEPARTED, label: '已出发' },
  { status: ORDER_STATUS.ARRIVED, label: '已到达' },
  { status: ORDER_STATUS.IN_SERVICE, label: '服务中' },
  { status: ORDER_STATUS.COMPLETED, label: '已完成' },
]

const currentStep = computed(() => {
  const idx = steps.findIndex(s => s.status === status.value)
  if (idx >= 0) return idx
  // 8/13 归已完成，9-12 归终止态
  if (status.value === ORDER_STATUS.SETTLEMENT_PENDING || status.value === ORDER_STATUS.SETTLED) return steps.length - 1
  return -1
})

onLoad((options) => {
  orderNo.value = options?.orderNo || ''
  loadData()
})

onPullDownRefresh(async () => {
  await loadData()
  uni.stopPullDownRefresh()
})
</script>

<template>
  <view class="detail-page">
    <view v-if="loading && !detail" class="loading-wrap">
      <text class="loading-text">加载中...</text>
    </view>

    <template v-if="detail">
      <!-- 状态卡片 -->
      <view class="status-card">
        <text class="status-label">{{ detail.statusLabel }}</text>
        <text class="order-no">订单号：{{ detail.orderNo }}</text>
        <!-- 步骤条 -->
        <view v-if="currentStep >= 0" class="steps">
          <view
            v-for="(step, idx) in steps"
            :key="step.status"
            class="step"
            :class="{
              'step--done': idx < currentStep,
              'step--active': idx === currentStep,
            }"
          >
            <view class="step-dot">
              <text v-if="idx < currentStep" class="step-check">✓</text>
              <text v-else class="step-num">{{ idx + 1 }}</text>
            </view>
            <text class="step-label">{{ step.label }}</text>
          </view>
        </view>
      </view>

      <!-- 技师信息（履约中） -->
      <view v-if="track?.therapist" class="section-card">
        <view class="section-title">
          技师信息
        </view>
        <view class="therapist-row">
          <image :src="track.therapist.avatar || '/static/images/default-avatar.png'" mode="aspectFill" class="therapist-avatar" />
          <view class="therapist-info">
            <text class="therapist-name">{{ track.therapist.name }}</text>
            <text class="therapist-mobile">{{ track.therapist.mobileMask }}</text>
          </view>
        </view>
      </view>

      <!-- 履约轨迹 -->
      <view v-if="showTrack && track?.tracks?.length" class="section-card">
        <view class="section-title">
          履约轨迹
        </view>
        <view class="timeline">
          <view
            v-for="(point, idx) in track.tracks"
            :key="idx"
            class="timeline-item"
            :class="{ 'timeline-item--last': idx === track.tracks!.length - 1 }"
          >
            <view class="timeline-dot" />
            <view class="timeline-content">
              <text class="timeline-event">{{ point.eventTypeLabel }}</text>
              <text class="timeline-time">{{ point.createdAt }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 订单信息 -->
      <view class="section-card">
        <view class="section-title">
          订单信息
        </view>
        <view class="info-row">
          <text class="info-label">服务项目</text>
          <text class="info-value">{{ detail.serviceName }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">服务时长</text>
          <text class="info-value">{{ detail.duration }}分钟</text>
        </view>
        <view class="info-row">
          <text class="info-label">预约时间</text>
          <text class="info-value">{{ detail.appointTime }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">服务地址</text>
          <text class="info-value">{{ addressText }}</text>
        </view>
        <view v-if="detail.userRemark" class="info-row">
          <text class="info-label">备注</text>
          <text class="info-value">{{ detail.userRemark }}</text>
        </view>
        <view v-if="detail.cancelReason" class="info-row">
          <text class="info-label">取消原因</text>
          <text class="info-value info-value--danger">{{ detail.cancelReason }}</text>
        </view>
      </view>

      <!-- 费用明细 -->
      <view class="section-card">
        <view class="section-title">
          费用明细
        </view>
        <view class="info-row">
          <text class="info-label">服务费</text>
          <text class="info-value">{{ formatPrice(detail.amount, true) }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">出行费</text>
          <text class="info-value">{{ formatPrice(detail.travelFee, true) }}</text>
        </view>
        <view v-if="Number(detail.discountAmount) > 0" class="info-row">
          <text class="info-label">优惠</text>
          <text class="info-value info-value--discount">-{{ formatPrice(detail.discountAmount, true) }}</text>
        </view>
        <view class="info-row info-row--total">
          <text class="info-label">实付</text>
          <text class="info-value info-value--total">{{ formatPrice(detail.payAmount, true) }}</text>
        </view>
      </view>

      <!-- 时间信息 -->
      <view class="section-card">
        <view class="section-title">
          时间信息
        </view>
        <view class="info-row">
          <text class="info-label">创建时间</text>
          <text class="info-value">{{ detail.createdAt }}</text>
        </view>
        <view v-if="detail.payTime" class="info-row">
          <text class="info-label">支付时间</text>
          <text class="info-value">{{ detail.payTime }}</text>
        </view>
      </view>

      <!-- 底部操作栏 -->
      <view class="bottom-bar">
        <view v-if="canCancel" class="btn btn--ghost" @tap="handleCancel">
          取消订单
        </view>
        <view v-if="canUrge" class="btn btn--ghost" @tap="handleUrge">
          催单
        </view>
        <view v-if="canRefund" class="btn btn--ghost" @tap="openRefund">
          申请退款
        </view>
        <view v-if="canConfirmEnd" class="btn btn--primary" @tap="handleConfirmEnd">
          确认完成
        </view>
        <view v-if="canReview" class="btn btn--primary" @tap="goReview">
          去评价
        </view>
        <view v-if="canPay" class="btn btn--primary" @tap="goPay">
          去支付
        </view>
      </view>
    </template>

    <!-- 退款弹窗 -->
    <view v-if="refundVisible" class="modal-mask" @tap="refundVisible = false">
      <view class="modal-content" @tap.stop>
        <text class="modal-title">申请退款</text>
        <textarea
          v-model="refundReason"
          class="modal-textarea"
          placeholder="请输入退款原因（必填）"
          :maxlength="500"
        />
        <view class="modal-actions">
          <view class="btn btn--ghost" @tap="refundVisible = false">
            取消
          </view>
          <view class="btn btn--primary" @tap="submitRefund">
            提交申请
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.detail-page {
  min-height: 100vh;
  padding-bottom: $space-4xl;
  background: var(--color-page-bg);
}

.loading-wrap {
  display: flex;
  justify-content: center;
  padding-top: $space-4xl;

  .loading-text {
    font-size: $text-md;
    color: #999;
  }
}

.status-card {
  padding: calc(env(safe-area-inset-top) + $space-md) $space-md $space-md;
  background: linear-gradient(135deg, var(--color-accent-ink), var(--color-accent-ink));

  .status-label {
    font-size: $text-xl;
    font-weight: 700;
    color: #fff;
  }

  .order-no {
    display: block;
    margin-top: $space-tight;
    font-size: $text-xs;
    color: rgba(255, 255, 255, 0.7);
  }
}

.steps {
  display: flex;
  margin-top: $space-md;

  .step {
    position: relative;
    flex: 1;
    text-align: center;

    .step-dot {
      width: 40rpx;
      height: 40rpx;
      margin: 0 auto;
      font-size: $text-2xs;
      line-height: 40rpx;
      color: rgba(255, 255, 255, 0.5);
      text-align: center;
      background: rgba(255, 255, 255, 0.15);
      border-radius: 50%;
    }

    .step-check {
      color: #fff;
    }

    .step-label {
      display: block;
      margin-top: $space-2xs;
      font-size: $text-2xs;
      color: rgba(255, 255, 255, 0.6);
    }

    &--done .step-dot {
      color: #fff;
      background: rgba(255, 255, 255, 0.35);
    }

    &--done .step-label {
      color: rgba(255, 255, 255, 0.9);
    }

    &--active .step-dot {
      color: var(--color-accent-ink);
      background: #fff;
    }

    &--active .step-label {
      font-weight: 600;
      color: #fff;
    }

    // 连接线
    &:not(:last-child)::after {
      position: absolute;
      top: 20rpx;
      left: 50%;
      width: 100%;
      height: 4rpx;
      background: rgba(255, 255, 255, 0.2);
      content: '';
    }

    &--done:not(:last-child)::after {
      background: rgba(255, 255, 255, 0.5);
    }
  }
}

.section-card {
  margin: $space-sm $space-md 0;
  padding: $space-md $space-md;
  background: #fff;
  border-radius: $radius-card;

  .section-title {
    margin-bottom: $space-snug;
    font-size: $text-control;
    font-weight: 600;
    color: var(--color-ink);
  }
}

.therapist-row {
  display: flex;
  align-items: center;

  .therapist-avatar {
    flex-shrink: 0;
    width: 88rpx;
    height: 88rpx;
    border-radius: 50%;
  }

  .therapist-info {
    margin-left: $space-snug;

    .therapist-name {
      font-size: $text-control;
      font-weight: 600;
      color: #333;
    }

    .therapist-mobile {
      display: block;
      margin-top: $space-2xs;
      font-size: $text-sm;
      color: #999;
    }
  }
}

.timeline {
  padding-left: $space-2xs;

  .timeline-item {
    position: relative;
    padding-left: $space-md;
    padding-bottom: $space-md;

    &:not(:last-child)::before {
      position: absolute;
      top: 20rpx;
      left: 9rpx;
      width: 2rpx;
      height: 100%;
      background: var(--color-rule);
      content: '';
    }

    &--last {
      padding-bottom: 0;
    }

    .timeline-dot {
      position: absolute;
      top: 8rpx;
      left: 0;
      width: 20rpx;
      height: 20rpx;
      background: var(--color-accent-ink);
      border: 4rpx solid var(--color-accent-mid);
      border-radius: 50%;
    }

    .timeline-content {
      .timeline-event {
        font-size: $text-md;
        font-weight: 500;
        color: #333;
      }

      .timeline-time {
        display: block;
        margin-top: $space-tight;
        font-size: $text-xs;
        color: #999;
      }
    }
  }
}

.info-row {
  display: flex;
  padding: $space-tight 0;

  .info-label {
    flex-shrink: 0;
    width: 160rpx;
    font-size: $text-sm;
    color: #999;
  }

  .info-value {
    flex: 1;
    font-size: $text-sm;
    color: #333;
    word-break: break-all;

    &--danger {
      color: var(--color-alert-cta);
    }

    &--discount {
      color: var(--color-alert-cta);
    }

    &--total {
      font-size: $text-lg;
      font-weight: 700;
      color: var(--color-ink);
    }
  }

  &--total {
    padding-top: $space-snug;
    margin-top: $space-tight;
    border-top: 1rpx solid var(--color-paper-2);
  }
}

.bottom-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 100;
  display: flex;
  gap: $space-snug;
  justify-content: flex-end;
  padding: $space-snug $space-md calc(env(safe-area-inset-bottom) + $space-snug);
  background: #fff;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);

  .btn {
    padding: $space-xs $space-lg;
    font-size: $text-md;
    border-radius: $radius-pill;

    &--primary {
      color: #fff;
      background: linear-gradient(135deg, var(--color-accent-ink), var(--color-accent-ink));
    }

    &--ghost {
      color: #666;
      border: 1rpx solid var(--color-rule);
    }
  }
}

.modal-mask {
  position: fixed;
  inset: 0;
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.5);

  .modal-content {
    width: 600rpx;
    padding: $space-lg;
    background: #fff;
    border-radius: $radius-card;

    .modal-title {
      font-size: $text-base;
      font-weight: 600;
      color: var(--color-ink);
      text-align: center;
    }

    .modal-textarea {
      width: 100%;
      height: 200rpx;
      margin-top: $space-sm;
      padding: $space-snug;
      font-size: $text-sm;
      background: var(--color-page-bg);
      border-radius: $radius-2xs;
    }

    .modal-actions {
      display: flex;
      gap: $space-sm;
      margin-top: $space-md;

      .btn {
        flex: 1;
        padding: $space-snug 0;
        font-size: $text-md;
        text-align: center;
        border-radius: $radius-pill;

        &--primary {
          color: #fff;
          background: linear-gradient(135deg, var(--color-accent-ink), var(--color-accent-ink));
        }

        &--ghost {
          color: #666;
          border: 1rpx solid var(--color-rule);
        }
      }
    }
  }
}
</style>