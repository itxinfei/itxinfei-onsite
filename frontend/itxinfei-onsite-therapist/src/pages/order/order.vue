<script lang="ts" setup>
/**
 * 订单中心 —— 38 §3（4 Tab：待处理 / 进行中 / 已完成 / 已取消）。
 * 数据与动作收口到 use-order-center；状态映射（25 §1.1）：待处理 1·2 / 进行中 3·4·5·6 / 已完成 7·8·13 / 已取消 9·10·11·12。
 */
import FgTabbar from '@/tabbar/index.vue'
import TechEmpty from '@/components/tech-empty.vue'
import TechPageHead from '@/components/tech-page-head.vue'
import TechSectionState from '@/components/tech-section-state.vue'
import { formatHm, formatMd, formatPrice } from '@/utils'
import OrderActions from './_components/order-actions.vue'
import { useOrderCenter } from './_components/use-order-center'

defineOptions({ name: 'OrderCenter' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '订单中心',
    enablePullDownRefresh: true,
  },
})

const {
  tabs,
  activeTab,
  currentList,
  loading,
  hasLoadError,
  allLoadFailed,
  actionPending,
  countOf,
  loadAll,
  switchTab,
  statusClass,
  onAccept,
  onGrab,
  onReject,
  onDepart,
  onArrive,
  onStart,
  onComplete,
  onExtend,
  onUserConfirmEnd,
  callCustomer,
  onSearch,
  handleControlKeydown,
  handleControlKeyup,
} = useOrderCenter()

function activateControl(event: KeyboardEvent, action: () => void) {
  handleControlKeydown(event, action)
}

function activateControlOnKeyup(event: KeyboardEvent, action: () => void) {
  handleControlKeyup(event, action)
}
</script>

<template>
  <view class="page page--scroll">
    <FgTabbar />
    <TechPageHead title="订单中心">
      <view
        class="tt-search"
        role="button"
        tabindex="0"
        aria-label="搜索用户"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="onSearch"
        @keydown="activateControl($event, onSearch)"
        @keyup="activateControlOnKeyup($event, onSearch)"
      >
        <wd-icon name="search-line" size="20" />
      </view>
    </TechPageHead>

    <view class="tabs" role="group" aria-label="订单状态">
      <view
        v-for="tab in tabs"
        :key="tab.key"
        class="tab"
        :class="{ 'tab--active': activeTab === tab.key }"
        role="button"
        tabindex="0"
        :aria-pressed="activeTab === tab.key"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="switchTab(tab.key)"
        @keydown="activateControl($event, () => switchTab(tab.key))"
        @keyup="activateControlOnKeyup($event, () => switchTab(tab.key))"
      >
        <text class="tab-text">{{ tab.label }}</text>
        <text v-if="countOf(tab.key)" class="tab-count">{{ countOf(tab.key) }}</text>
      </view>
    </view>

    <view class="list">
      <TechSectionState
        v-if="loading && !currentList.length"
        status="loading"
        loading-text="订单加载中…"
      />
      <TechSectionState
        v-else-if="allLoadFailed"
        status="error"
        error-title="订单加载失败"
        retry-label="重试加载订单"
        @retry="loadAll"
      />
      <template v-else>
        <view v-for="item in currentList" :key="item.orderNo" class="card">
          <view class="card-head">
            <text :class="statusClass(item.status)">{{ item.statusLabel }}</text>
            <text class="amount">{{ formatPrice(item.payAmount, true) }}</text>
          </view>
          <view class="line-1">
            <text class="service">{{ item.serviceName || '上门服务' }}</text>
            <text class="appoint">{{ formatMd(item.appointTime) }} {{ formatHm(item.appointTime) }}</text>
          </view>
          <view class="addr">
            <wd-icon name="location" class="addr__icon" size="14" /> {{ item.address || '地址待同步' }}
          </view>
          <view class="order-no">
            订单号 {{ item.orderNo }}
          </view>
          <OrderActions
            :item="item"
            :pending="actionPending"
            :accept="onAccept"
            :grab="onGrab"
            :reject="onReject"
            :depart="onDepart"
            :arrive="onArrive"
            :start="onStart"
            :complete="onComplete"
            :extend="onExtend"
            :confirm-end="onUserConfirmEnd"
            :contact="callCustomer"
          />
        </view>
        <TechSectionState
          v-if="hasLoadError"
          status="error"
          error-title="部分订单加载失败"
          retry-label="重试加载订单"
          @retry="loadAll"
        />
        <TechEmpty
          v-else-if="!currentList.length"
          icon="i-carbon-list-boxes"
          :text="`暂无${tabs.find(t => t.key === activeTab)?.label}订单`"
          sub="下拉可刷新"
        />
      </template>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.tt-search {
  display: grid;
  flex: none;
  place-items: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: color-mix(in oklab, var(--color-ink-inverse) 15%, transparent);
  color: inherit;
}
.tt-search:focus-visible,
.tab:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}

.tabs {
  position: sticky;
  top: var(--status-bar-height, 0px);
  z-index: var(--z-sticky);
  display: flex;
  gap: var(--space-2xs);
  padding: var(--space-xs) var(--page-gutter);
  background: var(--color-paper);
  border-bottom: var(--rule-hair) solid var(--color-rule);
}
.tab {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-3xs);
  height: var(--control-h-sm);
  border-radius: var(--radius-pill);
  background: transparent;
}
.tab--active {
  background: var(--color-accent-mid);
}
.tab-text {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.tab--active .tab-text {
  color: var(--color-accent-ink);
  font-weight: 600;
}
.tab-count {
  min-width: var(--icon-sm);
  padding: 0 var(--space-2xs);
  border-radius: var(--radius-pill);
  background: var(--color-accent);
  color: var(--color-on-accent);
  font-size: var(--text-2xs);
  text-align: center;
  line-height: var(--icon-sm);
}

.list {
  padding: var(--space-sm) var(--page-gutter) 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.tag {
  padding: var(--space-3xs) var(--space-xs);
  border-radius: var(--radius-xs);
  font-size: var(--text-2xs);
  font-weight: 600;
}
.tag--warn {
  background: var(--color-warn-soft);
  color: var(--color-warn-text);
}
.tag--doing {
  background: var(--color-icon-blue-bg);
  color: var(--color-icon-blue);
}
.tag--done {
  background: var(--color-accent-mid);
  color: var(--color-accent-ink);
}
.tag--muted {
  background: var(--color-paper-3);
  color: var(--color-muted);
}
.amount {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 600;
  color: var(--color-ink);
}

.line-1 {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: var(--space-xs);
  min-width: 0;
  max-width: 100%;
}
.service {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
  min-width: 0;
  overflow-wrap: anywhere;
}
.appoint {
  flex: none;
  font-family: var(--font-num);
  font-size: var(--text-xs);
  color: var(--color-ink-2);
}
.addr {
  display: flex;
  align-items: center;
  gap: var(--space-3xs);
  margin-top: var(--space-tight);
  min-width: 0;
  max-width: 100%;
  font-size: var(--text-xs);
  color: var(--color-muted);
  line-height: var(--leading-snug);
  overflow-wrap: anywhere;
}
.addr__icon {
  flex: none;
  color: var(--color-muted);
}
.order-no {
  margin-top: var(--space-2xs);
  min-width: 0;
  max-width: 100%;
  font-size: var(--text-2xs);
  color: var(--color-muted);
  overflow-wrap: anywhere;
}
</style>
