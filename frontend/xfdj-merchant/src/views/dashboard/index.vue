<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { getMerchantFinanceSummary, getMerchantIncomeTrend } from '@/api/merchant'
import type { IMerchantFinanceSummaryResp, IMerchantIncomeTrendResp } from '@/api/merchant'
import { fenToYuan } from '@/utils/format'

const loading = ref(false)
const summary = ref<IMerchantFinanceSummaryResp | null>(null)
const trend = ref<IMerchantIncomeTrendResp[]>([])

async function loadData() {
  loading.value = true
  try {
    const [s, t] = await Promise.allSettled([
      getMerchantFinanceSummary(),
      getMerchantIncomeTrend(7),
    ])
    if (s.status === 'fulfilled')
      summary.value = s.value
    if (t.status === 'fulfilled')
      trend.value = t.value
  }
  finally {
    loading.value = false
  }
}

/** KPI 卡（39 §2.3 六卡口径，数据源 finance/summary，状态条色对齐 39 §2.5） */
const kpiCards = computed(() => [
  { label: '今日营收', value: summary.value?.todayIncome, sub: '含出行费', bar: 'var(--color-accent)' },
  { label: '今日订单', value: summary.value?.todayOrders != null ? String(summary.value.todayOrders) : '0', sub: '全部状态', bar: 'var(--color-accent)' },
  { label: '本月营收', value: summary.value?.monthIncome, sub: '当月累计', bar: 'var(--color-accent)' },
  { label: '累计营收', value: summary.value?.totalIncome, sub: '含已结算', bar: 'var(--color-accent)' },
  { label: '待结算', value: summary.value?.pendingSettle, sub: 'T+1 自动结算', bar: 'var(--color-warn)' },
  { label: '已结算', value: summary.value?.settledAmount, sub: '已入账余额', bar: 'var(--color-success)' },
])

/** 是否金额型 KPI（订单数为计数型，不加 ¥） */
function isAmount(label: string) {
  return label !== '今日订单'
}

// ── SVG 折线图（营收，分→元） ──────────────────────────────────────────────
const CHART_W = 560
const CHART_H = 200
const PAD = { l: 44, r: 16, t: 20, b: 30 }

const lineChart = computed(() => {
  const values = trend.value.map((t) => Number(t.income) / 100)
  const n = values.length
  if (n === 0)
    return { points: [], labels: [], path: '' }
  const innerW = CHART_W - PAD.l - PAD.r
  const innerH = CHART_H - PAD.t - PAD.b
  const max = Math.max(...values, 0)
  const range = max || 1
  const points = values.map((v, i) => {
    const x = PAD.l + (n === 1 ? innerW / 2 : (i / (n - 1)) * innerW)
    const y = PAD.t + innerH - (v / range) * innerH
    return { x, y }
  })
  const path = points.map((p, i) => `${i === 0 ? 'M' : 'L'}${p.x},${p.y}`).join(' ')
  const labels = trend.value.map((t) => t.date.slice(5))
  return { points, labels, path }
})

// ── SVG 柱状图（订单量） ────────────────────────────────────────────────────
const barChart = computed(() => {
  const values = trend.value.map((t) => t.orders)
  const n = values.length
  if (n === 0)
    return { bars: [], labels: [] }
  const innerW = CHART_W - PAD.l - PAD.r
  const innerH = CHART_H - PAD.t - PAD.b
  const max = Math.max(...values, 1)
  const slot = innerW / n
  const barW = Math.min(slot * 0.5, 32)
  const bars = values.map((v, i) => {
    const cx = PAD.l + slot * i + slot / 2
    const h = (v / max) * innerH
    return { x: cx - barW / 2, y: PAD.t + innerH - h, w: barW, h }
  })
  const labels = trend.value.map((t) => t.date.slice(5))
  return { bars, labels }
})

onMounted(loadData)
</script>

<template>
  <div v-loading="loading">
    <!-- ① 今日 KPI 卡片（39 §2.2 六卡等高带，卡左 2px 状态条） -->
    <el-row :gutter="16" class="kpi-row">
      <el-col v-for="card in kpiCards" :key="card.label" :span="4">
        <el-card shadow="hover" class="kpi-card">
          <span class="kpi-bar" :style="{ background: card.bar }" />
          <div class="kpi-label">{{ card.label }}</div>
          <div class="kpi-value">
            <template v-if="isAmount(card.label)">¥{{ fenToYuan(card.value || '0') }}</template>
            <template v-else>{{ card.value }}</template>
          </div>
          <div class="kpi-sub">{{ card.sub }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- ② 营收趋势 + 订单趋势（左右分栏，39 §2.2 / §2.5 共享周轴） -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <div class="chart-card__head">近 7 日营收（元）</div>
          <svg :viewBox="`0 0 ${CHART_W} ${CHART_H}`" class="chart-svg" preserveAspectRatio="xMidYMid meet">
            <path :d="lineChart.path" class="chart-line" />
            <circle
              v-for="(p, i) in lineChart.points"
              :key="i"
              :cx="p.x"
              :cy="p.y"
              r="3"
              class="chart-dot"
            />
            <text
              v-for="(l, i) in lineChart.labels"
              :key="i"
              :x="lineChart.points[i]?.x"
              :y="CHART_H - 8"
              class="chart-label"
              text-anchor="middle"
            >{{ l }}</text>
          </svg>
          <el-empty v-if="trend.length === 0" description="暂无营收数据" :image-size="60" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never" class="chart-card">
          <div class="chart-card__head">近 7 日订单量（单）</div>
          <svg :viewBox="`0 0 ${CHART_W} ${CHART_H}`" class="chart-svg" preserveAspectRatio="xMidYMid meet">
            <rect
              v-for="(b, i) in barChart.bars"
              :key="i"
              :x="b.x"
              :y="b.y"
              :width="b.w"
              :height="b.h"
              class="chart-bar"
            />
            <text
              v-for="(l, i) in barChart.labels"
              :key="i"
              :x="PAD.l + (CHART_W - PAD.l - PAD.r) / barChart.bars.length * i + (CHART_W - PAD.l - PAD.r) / barChart.bars.length / 2"
              :y="CHART_H - 8"
              class="chart-label"
              text-anchor="middle"
            >{{ l }}</text>
          </svg>
          <el-empty v-if="trend.length === 0" description="暂无订单数据" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.kpi-row {
  margin-bottom: var(--space-lg);
}

.kpi-card {
  position: relative;
  text-align: center;
  height: 120px;
  overflow: hidden;
}

.kpi-bar {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 2px;
}

.kpi-label {
  font-size: var(--text-sm);
  color: var(--el-text-color-secondary);
  margin-bottom: var(--space-xs);
}

.kpi-value {
  font-size: var(--text-2xl);
  font-weight: 700;
  color: var(--color-ink);
  font-family: var(--font-num);
}

.kpi-sub {
  font-size: var(--text-2xs);
  color: var(--color-muted);
  margin-top: var(--space-2xs);
}

.chart-row {
  margin-bottom: var(--space-lg);
}

.chart-card {
  height: 100%;
}

.chart-card__head {
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
  margin-bottom: var(--space-xs);
}

.chart-svg {
  width: 100%;
  height: 200px;
  display: block;
}

.chart-line {
  fill: none;
  stroke: var(--color-accent);
  stroke-width: 2;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.chart-dot {
  fill: var(--color-accent);
}

.chart-bar {
  fill: var(--color-warn);
}

.chart-label {
  font-size: 10px;
  fill: var(--color-muted);
}
</style>
