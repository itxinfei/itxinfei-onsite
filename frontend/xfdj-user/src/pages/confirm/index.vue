<script lang="ts" setup>
/**
 * 心飞到家 · G9 用户验收双确认页 · 编排层。
 * 数据与动作见 ./_components/use-confirm.ts，各区块见同目录 confirm-* 组件。
 * 契约：08 §2.5 confirm-start / confirm-end；状态机 25 §2.1（6a 仅为逻辑子态）。
 */
import { onLoad } from '@dcloudio/uni-app'
import EmptyState from '@/components/empty-state.vue'
import ConfirmActionBar from './_components/confirm-action-bar.vue'
import ConfirmBanner from './_components/confirm-banner.vue'
import ConfirmInfoCard from './_components/confirm-info-card.vue'
import ConfirmSafeCard from './_components/confirm-safe-card.vue'
import ConfirmStage from './_components/confirm-stage.vue'
import ConfirmTimeline from './_components/confirm-timeline.vue'
import { useConfirm } from './_components/use-confirm'

defineOptions({ name: 'ConfirmIndexPage' })

definePage({
  style: {
    // 自绘 page-head（head-back + head-title），隐藏原生导航栏
    navigationStyle: 'custom',
    navigationBarTitleText: '服务验收',
  },
})

const {
  orderNo,
  loading,
  loadError,
  detail,
  toastRef,
  stage,
  bannerVariant,
  bannerTitle,
  bannerDesc,
  serviceName,
  techName,
  techInitial,
  tagText,
  tagClass,
  amountText,
  serviceRange,
  flowRow2Active,
  tlDoneTime,
  tlStartClass,
  tlStartTime,
  tlEndClass,
  tlEndTime,
  barMainText,
  barDisabled,
  loadData,
  prepare,
  handleBarMain,
  handleSafeOrder,
  handleShare,
  handleComplaint,
} = useConfirm()

function handleBack() {
  uni.navigateBack()
}

onLoad((options) => {
  prepare(options?.orderNo)
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">服务验收</text>

    <app-page-head title="服务验收" @back="handleBack" />

    <!-- 缺订单号：不静默空转，明确告知入口（与退款页同口径） -->
    <EmptyState
      v-if="!orderNo"
      icon="no-result"
      text="缺少订单号"
      subtext="请从订单详情页点「服务验收」进入"
    />

    <view v-else-if="loading && !detail" class="loading-wrap">
      <text class="loading-text">加载中...</text>
    </view>

    <EmptyState
      v-else-if="loadError"
      icon="no-content"
      text="订单加载失败"
      subtext="请检查网络后重试"
    >
      <template #action>
        <view class="empty-state__btn" hover-class="press-hover" :hover-stay-time="80" @tap="loadData">
          重新加载
        </view>
      </template>
    </EmptyState>

    <view v-else-if="detail" class="confirm-body">
      <confirm-banner
        class="rise"
        :variant="bannerVariant"
        :title="bannerTitle"
        :desc="bannerDesc"
      />

      <confirm-info-card
        class="rise rise--d1"
        :service-name="serviceName"
        :tech-name="techName"
        :tech-initial="techInitial"
        :tag-text="tagText"
        :tag-class="tagClass"
        :order-no="detail.orderNo || ''"
        :amount-text="amountText"
        :service-range="serviceRange"
      />

      <confirm-safe-card
        class="rise rise--d2"
        @safe-order="handleSafeOrder"
        @share="handleShare"
      />

      <confirm-stage :stage="stage" :flow-row2-active="flowRow2Active" />

      <confirm-timeline
        class="rise rise--d3"
        :done-time="tlDoneTime"
        :start-class="tlStartClass"
        :start-time="tlStartTime"
        :end-class="tlEndClass"
        :end-time="tlEndTime"
      />
    </view>

    <!-- 流内确认栏：双签按钮（不在验收流程时整栏隐藏） -->
    <confirm-action-bar
      v-if="stage !== -1"
      class="rise rise--d4"
      :main-text="barMainText"
      :disabled="barDisabled"
      @main="handleBarMain"
      @complaint="handleComplaint"
    />

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* 页面只剩加载态与空态按钮；区块外观全部下沉到 _components，入场统一走全局 .rise。 */
.confirm-body {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--page-gutter) 0;
}

.loading-wrap {
  display: flex;
  justify-content: center;
  padding-top: var(--space-4xl);
}

.loading-text {
  font-size: var(--text-md);
  color: var(--color-muted);
}

.empty-state__btn {
  margin-top: var(--space-sm);
  padding: var(--space-xs) var(--space-lg);
  border-radius: var(--radius-pill);
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
  font-size: var(--text-sm);
  font-weight: 600;
}
</style>
