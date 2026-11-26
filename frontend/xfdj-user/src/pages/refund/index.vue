<script lang="ts" setup>
/**
 * 心飞到家 · C 端退款申请与金额试算页
 * 1:1 复刻 docs/prototypes/c-refund.html
 * 结构：关联订单摘要 → 预计可退试算（四档比例）→ 审批分级四档 → 退款原因（单选）→ 举证上传（选填）→ 提交
 * 数据：原型示例数据；比例口径 07 refund_rule 表 TIER_1-4（距服务时长分档，运营后台可热更新）
 * 拆分：五张卡各自成组件（13 §19.2 页面 ≤400 行）。
 */
import { ref } from 'vue'
import RefundEstimate from './_components/refund-estimate.vue'
import RefundEvidence from './_components/refund-evidence.vue'
import RefundReasons from './_components/refund-reasons.vue'
import RefundSummary from './_components/refund-summary.vue'
import RefundTiers from './_components/refund-tiers.vue'

defineOptions({ name: 'RefundIndexPage' })

definePage({
  style: {
    // 自绘页头（page-head），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '申请退款',
  },
})

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  say('返回订单详情')
}

/* ============ 退款原因单选（9 条 → 14 sys_dict.refund_reason id90-98） ============ */
const reasonIndex = ref(-1)

/* ============ 试算与分级示例数据（口径 07 refund_rule TIER_1-4） ============ */
const estimateLines = [
  { label: '服务费退（80%）', value: '¥174.40' },
  { label: '出行费退（同比例 80%）', value: '¥6.40' },
  { label: '预计可退', value: '¥180.80' },
]

const tiers = [
  { range: '≤ ¥200', level: '自动审批 · level=0', time: '即时' },
  { range: '¥200.01 - ¥1000', level: 'L1 主管 · level=1', time: '2h 内' },
  { range: '¥1000.01 - ¥4999.99', level: 'L2 经理 · level=2', time: '8h 内' },
  { range: '≥ ¥5000', level: '运营主管 · level=3', time: '24h 内' },
]

function handleUpload() {
  say('图片上传（演示流程）')
}

function handleCancel() {
  say('返回订单详情')
}

function handleSubmit() {
  if (reasonIndex.value < 0) {
    say('请先选择退款原因')
    return
  }
  say('退款申请已提交，预计退款 ¥180.80，按自动审批即时处理')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">申请退款</text>

    <app-page-head title="申请退款" @back="handleBack" />

    <RefundSummary
      class="rise"
      name="中式推拿 · 90 分钟"
      sub="预约 10-27 14:30 · XF202610260001"
      price="¥218"
      distance="18 小时"
      paid="¥226（含出行费）"
    />

    <RefundEstimate
      class="rise rise--d1"
      amount="180.80"
      ratio-badge="退 80% · 距服务 12-24h 档"
      audit-badge="≤¥200 · 自动审批"
      :lines="estimateLines"
      note="退款比例按距服务时长分档，运营后台可热更新；出行费同比例退，试算金额均为示例数据。"
    />

    <RefundTiers class="rise rise--d2" :items="tiers" :current="0" />

    <RefundReasons v-model="reasonIndex" class="rise rise--d3" @pick="say" />

    <RefundEvidence class="rise rise--d4" @upload="handleUpload" />

    <!-- 提交区 -->
    <view class="submit-bar rise rise--d5">
      <view class="btn btn--quiet" hover-class="press-hover" :hover-stay-time="80" @tap="handleCancel">
        再想想
      </view>
      <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="handleSubmit">
        提交申请
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<!-- 共享类（section--panel / sec-label / sec-hint / req / chip / fee-line / upload-* /
 * submit-bar / btn / page-head）均由 style/ 提供；入场动效走共享层 `.rise`，
 * 按压反馈走全局 `hover-class="press-hover"`，本页无私有样式。 -->
