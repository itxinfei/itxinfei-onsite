<script lang="ts" setup>
/**
 * 收入明细 —— 38 §5（概览卡 + 结算说明 + 流水瀑布 + 抽佣说明）
 * 数据：08 §3.7 GET /income/summary + GET /income/entries（分页）
 *
 * 口径说明（M1）：后端收入 = 已完成订单（7/8/13）实付金额合计，未扣平台抽佣；
 * 分账实体 split_record 属 M2，故「阶梯抽佣」区 M1 只做说明卡、不展示虚构数字。
 * 08 契约只提供 本月/累计/待结算 三项，38 §5.2 的「今日/本周」无契约支撑，故不展示。
 */
import type { IIncomeEntry, IIncomeSummary } from '@/api/therapist/types'
import { computed, ref } from 'vue'
import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import { getIncomeEntries, getIncomeSummary } from '@/api/therapist/income'
import { formatPrice } from '@/utils'

defineOptions({ name: 'IncomeDetail' })

definePage({
  style: {
    navigationBarTitleText: '收入',
    enablePullDownRefresh: true,
  },
})

const PAGE_SIZE = 20

const summary = ref<IIncomeSummary | null>(null)
const entries = ref<IIncomeEntry[]>([])
const page = ref(1)
const finished = ref(false)
const loading = ref(false)

/** 按日期分组，渲染瀑布流（38 §5.2 ③） */
const grouped = computed(() => {
  const map = new Map<string, IIncomeEntry[]>()
  entries.value.forEach((entry) => {
    const date = entry.time ? entry.time.slice(0, 10) : '未知日期'
    const list = map.get(date) || []
    list.push(entry)
    map.set(date, list)
  })
  return Array.from(map.entries()).map(([date, list]) => ({ date, list }))
})

function typeLabel(type: string) {
  switch (type) {
    case 'ORDER_INCOME': return '服务报酬'
    default: return '收入'
  }
}

const timeHm = (time: string) => (time ? time.slice(11, 16) : '')

function weekdayOf(date: string): string {
  const d = new Date(`${date}T00:00:00`)
  if (Number.isNaN(d.getTime()))
    return ''
  return ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][d.getDay()]
}

async function loadSummary() {
  try {
    summary.value = await getIncomeSummary()
  }
  catch {
    // 请求层已提示
  }
}

async function loadEntries(reset = false) {
  if (loading.value)
    return
  if (reset) {
    page.value = 1
    finished.value = false
    entries.value = []
  }
  if (finished.value)
    return
  loading.value = true
  try {
    const res = await getIncomeEntries(page.value, PAGE_SIZE)
    entries.value = reset ? res.list : [...entries.value, ...res.list]
    if (entries.value.length >= res.total || res.list.length < PAGE_SIZE)
      finished.value = true
    else
      page.value += 1
  }
  catch {
    finished.value = true
  }
  finally {
    loading.value = false
  }
}

async function reload() {
  await Promise.all([loadSummary(), loadEntries(true)])
}

onShow(() => {
  reload()
})

onPullDownRefresh(async () => {
  await reload()
  uni.stopPullDownRefresh()
})

onReachBottom(() => {
  loadEntries()
})
</script>

<template>
  <view class="page">
    <!-- ① 收入概览卡 -->
    <view class="card summary-card">
      <view class="summary-item">
        <text class="summary-num">{{ formatPrice(summary?.monthIncome, true) }}</text>
        <text class="summary-label">本月收入</text>
      </view>
      <view class="summary-divider" />
      <view class="summary-item">
        <text class="summary-num">{{ formatPrice(summary?.totalIncome, true) }}</text>
        <text class="summary-label">累计收入</text>
      </view>
      <view class="summary-divider" />
      <view class="summary-item">
        <text class="summary-num summary-num--pending">{{ formatPrice(summary?.pendingSettle, true) }}</text>
        <text class="summary-label">待结算</text>
      </view>
    </view>

    <!-- ② 结算说明 -->
    <view class="card settle-card">
      <view class="settle-head">
        <text class="settle-title">T+1 自动结算</text>
        <text class="settle-tag">M1 Mock</text>
      </view>
      <view class="settle-line">
        可结算余额：<text class="settle-amount">{{ formatPrice(summary?.pendingSettle, true) }}</text>
      </view>
      <view class="settle-tip">
        M1 走 Mock 支付，分账通道 M2 接入；实际到账以运营结算单为准。
      </view>
    </view>

    <!-- ③ 流水瀑布 -->
    <view class="section-title">
      收支明细
    </view>

    <view v-for="group in grouped" :key="group.date" class="day-group">
      <view class="day-head">
        <text class="day-date">{{ group.date }}</text>
        <text class="day-week">{{ weekdayOf(group.date) }}</text>
      </view>
      <view class="card entry-card">
        <view v-for="(entry, idx) in group.list" :key="entry.orderNo + idx" class="entry">
          <view class="entry-left">
            <text class="entry-title">{{ typeLabel(entry.type) }}</text>
            <text class="entry-no">订单 {{ entry.orderNo }}</text>
          </view>
          <view class="entry-right">
            <text class="entry-amount">+{{ formatPrice(entry.amount, true) }}</text>
            <text class="entry-time">{{ timeHm(entry.time) }}</text>
          </view>
        </view>
      </view>
    </view>

    <view v-if="!grouped.length && !loading" class="empty">
      <view class="empty-icon i-carbon-wallet" />
      <text class="empty-text">暂无收入流水</text>
      <text class="empty-sub">完成订单后自动入账</text>
    </view>

    <view v-if="loading" class="load-tip">
      加载中…
    </view>
    <view v-else-if="finished && grouped.length" class="load-tip">
      没有更多了
    </view>

    <!-- ④ 抽佣说明（M1 无分账实体，仅说明） -->
    <view class="card commission-card">
      <view class="commission-title">
        平台抽佣说明
      </view>
      <view class="commission-tip">
        M1 收入展示为订单实付金额合计，未扣平台抽佣；阶梯抽佣与分账明细随 M2 分账流水上线后开放。
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: var(--color-page-bg);
  padding: var(--space-sm) var(--page-gutter) calc(var(--tabbar-h) + var(--space-3xl));
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.card {
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  padding: var(--space-sm);
}

/* ① 概览 */
.summary-card {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  background: var(--color-accent-ink);
  border-color: var(--color-accent-ink);
}
.summary-item {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
}
.summary-num {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--color-ink-inverse);
}
.summary-num--pending {
  color: var(--color-accent-mid);
}
.summary-label {
  font-size: var(--text-2xs);
  color: var(--color-accent-mid);
}
.summary-divider {
  width: var(--rule-hair);
  height: var(--space-xl);
  background: oklch(100% 0 0 / 0.18);
}

/* ② 结算说明 */
.settle-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.settle-title {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}
.settle-tag {
  padding: var(--space-3xs) var(--space-xs);
  border-radius: var(--radius-xs);
  background: var(--color-accent-mid);
  color: var(--color-accent-ink);
  font-size: var(--text-2xs);
  font-weight: 600;
}
.settle-line {
  margin-top: var(--space-tight);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.settle-amount {
  font-family: var(--font-num);
  font-weight: 600;
  color: var(--color-alert-strong);
}
.settle-tip {
  margin-top: var(--space-2xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
  line-height: var(--leading-snug);
}

/* ③ 流水 */
.section-title {
  margin-top: var(--space-2xs);
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}
.day-group {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
}
.day-head {
  display: flex;
  align-items: baseline;
  gap: var(--space-xs);
  padding-left: var(--space-2xs);
}
.day-date {
  font-family: var(--font-num);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-ink-2);
}
.day-week {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.entry-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}
.entry {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-xs);
}
.entry-left {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
}
.entry-title {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}
.entry-no {
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.entry-right {
  flex: none;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: var(--space-3xs);
}
.entry-amount {
  font-family: var(--font-num);
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-accent-ink);
}
.entry-time {
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

/* 空态 / 加载 */
.empty {
  padding: var(--space-2xl) 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-xs);
}
.empty-icon {
  font-size: 40px;
  color: var(--color-rule-strong);
}
.empty-text {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}
.empty-sub {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.load-tip {
  padding: var(--space-sm) 0;
  text-align: center;
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

/* ④ 抽佣说明 */
.commission-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
}
.commission-title {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}
.commission-tip {
  font-size: var(--text-2xs);
  color: var(--color-muted);
  line-height: var(--leading-snug);
}
</style>
