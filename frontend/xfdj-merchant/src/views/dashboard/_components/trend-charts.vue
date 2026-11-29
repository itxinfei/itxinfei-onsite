<script setup lang="ts">
import { computed } from 'vue'
import type { IMerchantIncomeTrendResp } from '@/api/merchant'
import ChartAxes from './chart-axes.vue'

const props = defineProps<{
  trend: IMerchantIncomeTrendResp[]
  loaded: boolean
}>()

const CHART_W = 520
const CHART_H = 180
const PAD = { l: 36, r: 20, t: 20, b: 30 }
const WEEK_LABELS = ['日', '一', '二', '三', '四', '五', '六']

function weekLabel(date: string) {
  const d = new Date(date)
  return Number.isNaN(d.getTime()) ? date.slice(5) : WEEK_LABELS[d.getDay()]
}

function tickLabel(v: number) {
  if (v >= 1000) {
    const k = v / 1000
    return `${Number.isInteger(k) ? k : k.toFixed(1)}k`
  }
  return String(Math.round(v))
}

function chartTicks(max: number) {
  const innerH = CHART_H - PAD.t - PAD.b
  return [max, max * 2 / 3, max / 3, 0].map(v => ({
    v,
    y: PAD.t + innerH - (v / max) * innerH,
    label: tickLabel(v),
  }))
}

const lineChart = computed(() => {
  const values = props.trend.map(t => Number(t.income) / 100)
  const n = values.length
  if (n === 0)
    return { points: [] as Array<{ x: number, y: number }>, labels: [] as string[], line: '', area: '', ticks: [] as Array<{ v: number, y: number, label: string }> }
  const innerW = CHART_W - PAD.l - PAD.r
  const innerH = CHART_H - PAD.t - PAD.b
  const max = Math.max(...values, 1)
  const pts = values.map((v, i) => ({
    x: PAD.l + (n === 1 ? innerW / 2 : (i / (n - 1)) * innerW),
    y: PAD.t + innerH - (v / max) * innerH,
  }))
  const line = pts.map((p, i) => `${i === 0 ? 'M' : 'L'}${p.x} ${p.y}`).join(' ')
  const base = PAD.t + innerH
  const firstPt = pts[0]!
  const lastPt = pts[pts.length - 1]!
  const area = `${line} L${lastPt.x} ${base} L${firstPt.x} ${base} Z`
  return { points: pts, labels: props.trend.map(t => weekLabel(t.date)), line, area, ticks: chartTicks(max) }
})

const barChart = computed(() => {
  const values = props.trend.map(t => t.orders)
  const n = values.length
  if (n === 0)
    return { bars: [] as Array<{ x: number, y: number, w: number, h: number }>, labels: [] as string[], ticks: [] as Array<{ v: number, y: number, label: string }> }
  const innerW = CHART_W - PAD.l - PAD.r
  const innerH = CHART_H - PAD.t - PAD.b
  const max = Math.max(...values, 1)
  const slot = innerW / n
  const barW = Math.min(slot * 0.42, 24)
  const bars = values.map((v, i) => {
    const cx = PAD.l + slot * i + slot / 2
    const h = (v / max) * innerH
    return { x: cx - barW / 2, y: PAD.t + innerH - h, w: barW, h }
  })
  return { bars, labels: props.trend.map(t => weekLabel(t.date)), ticks: chartTicks(max) }
})
</script>

<template>
  <div class="charts">
    <section class="panel chart" aria-labelledby="rev-title">
      <div class="panel-head">
        <h3 id="rev-title">近 7 日营收</h3>
        <span class="chart__legend">单位：元</span>
      </div>
      <svg v-if="loaded" viewBox="0 0 520 180" role="img" aria-label="近 7 日营收折线">
        <ChartAxes :ticks="lineChart.ticks" />
        <path v-if="lineChart.area" :d="lineChart.area" fill="var(--color-accent-soft)" />
        <path v-if="lineChart.line" :d="lineChart.line" fill="none" stroke="var(--color-accent-deep)" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" />
        <g fill="var(--color-accent-deep)">
          <circle v-for="(p, i) in lineChart.points" :key="i" :cx="p.x" :cy="p.y" r="3" />
        </g>
        <g class="chart__axis" text-anchor="middle">
          <text v-for="(l, i) in lineChart.labels" :key="i" :x="lineChart.points[i]?.x" y="170">{{ l }}</text>
        </g>
      </svg>
      <p v-if="!loaded" class="chart__legend" role="alert">营收趋势加载失败，请刷新重试</p>
      <p v-else-if="trend.length === 0" class="chart__legend">暂无营收数据</p>
    </section>

    <section class="panel chart" aria-labelledby="order-title">
      <div class="panel-head">
        <h3 id="order-title">近 7 日订单</h3>
        <span class="chart__legend">单位：单</span>
      </div>
      <svg v-if="loaded" viewBox="0 0 520 180" role="img" aria-label="近 7 日订单柱状">
        <ChartAxes :ticks="barChart.ticks" />
        <g fill="var(--color-accent-mid)">
          <rect
            v-for="(b, i) in barChart.bars"
            :key="i"
            :x="b.x"
            :y="b.y"
            :width="b.w"
            :height="b.h"
            rx="4"
            :fill="i === barChart.bars.length - 1 ? 'var(--color-accent-deep)' : 'var(--color-accent-mid)'"
          />
        </g>
        <g class="chart__axis" text-anchor="middle">
          <text v-for="(b, i) in barChart.bars" :key="i" :x="b.x + b.w / 2" y="170">{{ barChart.labels[i] }}</text>
        </g>
      </svg>
      <p v-if="!loaded" class="chart__legend" role="alert">订单趋势加载失败，请刷新重试</p>
      <p v-else-if="trend.length === 0" class="chart__legend">暂无订单数据</p>
    </section>
  </div>
</template>
