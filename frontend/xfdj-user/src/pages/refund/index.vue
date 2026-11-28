<script lang="ts" setup>
/**
 * 心飞到家 · C 端退款申请页（订单详情「申请退款」唯一入口）
 * 1:1 复刻 docs/prototypes/c-refund.html
 * 结构：关联订单摘要 → 可退金额 → 审批分级 → 退款原因（单选）→ 提交
 *
 * 数据/契约：
 * - 摘要：08 §2.5 `GET /api/v1/user/order/{orderNo}`
 * - 提交：08 §2.5 `POST /api/v1/user/order/{orderNo}/refund-apply`（入参只有 reason；返回 refundNo/refundAmount/status）
 * - 08 无 C 端「退款试算」端点，也没有退款凭证上传字段，故提交前金额显示「待核算」，
 *   举证凭证引导走客服工单（不发明接口，也不摆假金额）。
 * 拆分：四张卡各自成组件（13 §19.2 页面 ≤400 行）。
 */
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { getOrderDetail, refundApply } from '@/api/order'
import type { IOrderDetail } from '@/api/types/order'
import EmptyState from '@/components/empty-state.vue'
import SkeletonList from '@/components/skeleton-list.vue'
import { formatPrice } from '@/utils'
import RefundEstimate from './_components/refund-estimate.vue'
import RefundReasons from './_components/refund-reasons.vue'
import RefundSummary from './_components/refund-summary.vue'
import RefundTiers from './_components/refund-tiers.vue'
import { REFUND_REASONS } from './_components/reasons'

defineOptions({ name: 'RefundIndexPage' })

definePage({
  style: {
    // 自绘页头（page-head），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '申请退款',
  },
})

/** 审批分级四档（业务规则说明，07 refund_rule 金额档，非数据）；
 * 文案用 en dash 且不留空格，避免 116px 范围列换行。 */
const tiers = [
  { range: '≤¥200', level: '自动审批 · level=0', time: '即时' },
  { range: '¥200.01–¥1000', level: 'L1 主管 · level=1', time: '2h 内' },
  { range: '¥1000.01–¥4999.99', level: 'L2 经理 · level=2', time: '8h 内' },
  { range: '≥¥5000', level: '运营主管 · level=3', time: '24h 内' },
]

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  if (getCurrentPages().length > 1) {
    uni.navigateBack()
    return
  }
  uni.redirectTo({ url: `/pages/order/detail?orderNo=${encodeURIComponent(orderNo.value)}` })
}

function handleResultBack() {
  uni.redirectTo({ url: `/pages/order/detail?orderNo=${encodeURIComponent(orderNo.value)}` })
}

/* ============ 订单摘要（08 §2.5 GET /order/{orderNo}） ============ */
const orderNo = ref('')
const detail = ref<IOrderDetail | null>(null)
const loading = ref(false)
const loadError = ref(false)

const summaryName = computed(() => {
  const d = detail.value
  if (!d)
    return ''
  return d.duration ? `${d.serviceName} · ${d.duration} 分钟` : d.serviceName
})

const summarySub = computed(() => {
  const d = detail.value
  if (!d)
    return ''
  const at = String(d.appointTime || '').replace('T', ' ')
  const atText = at.length >= 16 ? at.slice(5, 16) : at
  return `预约 ${atText} · ${d.orderNo}`
})

/** 服务费（与「下单实付」区分：实付含出行费等） */
const summaryPrice = computed(() => formatPrice(detail.value?.amount, true))

const summaryPaid = computed(() => formatPrice(detail.value?.payAmount, true))

/** 距服务时间（原型 `distance` 位，如「18 小时」） */
const summaryDistance = computed(() => {
  const at = detail.value?.appointTime
  if (!at)
    return '—'
  const t = new Date(String(at).replace(' ', 'T')).getTime()
  if (Number.isNaN(t))
    return '—'
  const diffH = (t - Date.now()) / 3600000
  if (diffH <= 0)
    return '已过服务时间'
  if (diffH < 1)
    return '1 小时内'
  return `${Math.floor(diffH)} 小时`
})

async function loadDetail() {
  if (!orderNo.value) {
    loadError.value = true
    return
  }
  loading.value = true
  loadError.value = false
  try {
    detail.value = await getOrderDetail(orderNo.value)
  }
  catch (e) {
    console.error('退款页加载订单失败：', e)
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

/* ============ 退款原因（9 条 → 14 sys_dict.refund_reason id90-98） ============ */
const reasonIndex = ref(-1)
const otherText = ref('')

const needOtherText = computed(() => reasonIndex.value >= 0 && !!REFUND_REASONS[reasonIndex.value]?.needText)

/* ============ 提交（08 §2.5 refund-apply） ============ */
const submitting = ref(false)
const result = ref<{ refundNo: string, refundAmount: string, status: number } | null>(null)
/** 已提交的原因文案（结果态只读展示，避免用户以为还能改） */
const submittedReason = ref('')

/** 审批分级档位（金额单位分） */
const tierIndex = computed(() => {
  if (!result.value)
    return -1
  const c = Number(result.value.refundAmount)
  if (Number.isNaN(c))
    return -1
  if (c <= 20000)
    return 0
  if (c <= 100000)
    return 1
  if (c < 500000)
    return 2
  return 3
})

const auditBadge = computed(() => {
  const idx = tierIndex.value
  if (idx < 0)
    return '提交后按金额分级'
  return ['自动审批 · level=0', 'L1 主管 · level=1', 'L2 经理 · level=2', '运营主管 · level=3'][idx]
})

const estimateAmount = computed(() => (result.value ? formatPrice(result.value.refundAmount) : '待核算'))

const ratioBadge = computed(() => (result.value ? '已按 refund_rule 核算' : '按 refund_rule 分档'))

const estimateLines = computed<Array<{ label: string, value: string }>>(() => {
  if (!result.value) {
    return [
      { label: '服务费退（按档位比例）', value: '待核算' },
      { label: '出行费退（同比例）', value: '待核算' },
      { label: '预计可退', value: '待核算' },
    ]
  }
  return [{ label: '实际可退（含出行费同比例）', value: formatPrice(result.value.refundAmount, true) }]
})

const estimateNote = computed(() => (result.value
  ? `退款单号 ${result.value.refundNo}；金额由服务端按 refund_rule 核算，审核通过后原路退回。`
  : '退款比例按距服务时长分档（07 refund_rule，运营后台可热更新）；08 无试算端点，提交后以服务端核算金额为准。举证凭证请在客服工单补充上传。'))

function buildReason() {
  const idx = reasonIndex.value
  if (idx < 0)
    return ''
  const item = REFUND_REASONS[idx]
  if (item?.needText) {
    const extra = otherText.value.trim()
    return extra ? `其他：${extra}` : ''
  }
  return item?.label ?? ''
}

async function handleSubmit() {
  if (result.value) {
    handleBack()
    return
  }
  if (submitting.value)
    return
  if (!detail.value) {
    say(loadError.value ? '订单信息加载失败，请返回重试' : '订单信息加载中')
    return
  }
  if (reasonIndex.value < 0) {
    say('请先选择退款原因')
    return
  }
  const reason = buildReason()
  if (!reason) {
    say('请填写「其他」的具体说明')
    return
  }
  submitting.value = true
  try {
    const res = await refundApply(detail.value.orderNo, { reason })
    result.value = res
    submittedReason.value = reason
    say(`退款申请已提交，可退 ${formatPrice(res.refundAmount, true)}`)
  }
  catch (e) {
    console.error('退款申请失败：', e)
    say('提交失败，请稍后重试')
  }
  finally {
    submitting.value = false
  }
}

onLoad((options) => {
  orderNo.value = options?.orderNo || ''
  loadDetail()
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">申请退款</text>

    <app-page-head title="申请退款" @back="handleBack" />

    <EmptyState
      v-if="!orderNo"
      icon="no-result"
      text="缺少订单号"
      subtext="请从订单详情页点「申请退款」进入"
    />

    <template v-else>
      <SkeletonList v-if="loading && !detail" :rows="2" :cover="true" />

      <EmptyState
        v-else-if="!detail"
        icon="no-result"
        text="订单信息加载失败"
        subtext="网络异常或订单不存在，可返回订单详情重试"
      />

      <template v-else>
        <RefundSummary
          class="rise"
          :name="summaryName"
          :sub="summarySub"
          :price="summaryPrice"
          :distance="summaryDistance"
          :paid="summaryPaid"
        />

        <RefundEstimate
          class="rise rise--d1"
          :amount="estimateAmount"
          :pending="!result"
          :ratio-badge="ratioBadge"
          :audit-badge="auditBadge"
          :lines="estimateLines"
          :note="estimateNote"
        />

        <RefundTiers class="rise rise--d2" :items="tiers" :current="tierIndex" />

        <RefundReasons v-if="!result" v-model="reasonIndex" class="rise rise--d3" @pick="say" />

        <view v-if="!result && needOtherText" class="section section--panel rise rise--d4">
          <view class="sec-label">
            补充说明<text class="sec-hint">选填 · 最多 200 字</text>
          </view>
          <textarea
            v-model="otherText"
            class="input"
            auto-height
            :maxlength="200"
            placeholder="描述具体情况，便于客服核实"
          />
        </view>

        <view v-if="result" class="section section--panel rise rise--d4" aria-label="已提交的退款原因">
          <view class="sec-label">
            退款原因<text class="sec-hint">已提交，不可修改</text>
          </view>
          <view class="stack">
            <text class="small muted">提交内容</text>
            <text class="small">{{ submittedReason }}</text>
          </view>
        </view>

        <view class="submit-bar rise rise--d5">
          <template v-if="!result">
            <view class="btn btn--quiet" hover-class="press-hover" :hover-stay-time="80" @tap="handleBack">
              再想想
            </view>
            <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="handleSubmit">
              {{ submitting ? '提交中…' : '提交申请' }}
            </view>
          </template>
          <view v-else class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="handleResultBack">
            返回订单详情
          </view>
        </view>
      </template>
    </template>

    <app-toast ref="toastRef" />
  </view>
</template>

<!-- 共享类（section--panel / sec-label / sec-hint / req / chip / input / submit-bar / btn /
 * page-head / rise）均由 style/ 提供；按压反馈走全局 hover-class="press-hover"，本页无私有样式。 -->
