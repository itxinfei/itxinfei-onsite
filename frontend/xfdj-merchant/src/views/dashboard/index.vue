<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppIcon from '@/components/AppIcon.vue'
import {
  getMerchantFinanceSummary,
  getMerchantIncomeTrend,
  getMerchantOrderList,
  getMerchantTherapistList,
} from '@/api/merchant'
import type {
  IMerchantFinanceSummaryResp,
  IMerchantIncomeTrendResp,
  IMerchantTherapistResp,
  IDispatchOrderResp,
} from '@/api/merchant'
import { fenToYuan } from '@/utils/format'
import '../../styles/dashboard.css'

defineOptions({ name: 'DashboardIndex' })

const router = useRouter()

const loading = ref(false)
const summary = ref<IMerchantFinanceSummaryResp | null>(null)
const loadError = ref(false)
const trend = ref<IMerchantIncomeTrendResp[]>([])
const therapists = ref<IMerchantTherapistResp[]>([])
const orders = ref<IDispatchOrderResp[]>([])

async function loadData() {
  loading.value = true
  loadError.value = false
  try {
    const [s, t, th, od] = await Promise.allSettled([
      getMerchantFinanceSummary(),
      getMerchantIncomeTrend(7),
      getMerchantTherapistList(),
      getMerchantOrderList(),
    ])
    // 53 M-P1-11：全部失败才提示（部分失败静默降级，不整页阻断）
    if ([s, t, th, od].every(r => r.status === 'rejected'))
      loadError.value = true
    if (s.status === 'fulfilled')
      summary.value = s.value
    if (t.status === 'fulfilled')
      trend.value = t.value
    if (th.status === 'fulfilled')
      therapists.value = th.value
    if (od.status === 'fulfilled')
      orders.value = od.value
  }
  finally {
    loading.value = false
  }
}

onMounted(loadData)

/** 顶部副标：本地日期 + 数据更新时间（10 §时间口径 Asia/Shanghai 由运行时区呈现） */
const nowText = computed(() => {
  const d = new Date()
  const week = ['日', '一', '二', '三', '四', '五', '六'][d.getDay()]
  const date = `${d.getFullYear()} 年 ${d.getMonth() + 1} 月 ${d.getDate()} 日 星期${week}`
  const hm = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
  return `${date} · 数据更新于 ${hm}`
})

// ── KPI 6 卡（39 §2.3 口径）──────────────────────────────────────────────
const onDutyTechs = computed(() => therapists.value.filter(t => t.status === 1).length)
const pendingAudit = computed(() => therapists.value.filter(t => t.status === 0).length)
const onlineTechs = computed(() => therapists.value.filter(t => t.onlineStatus !== 0).length)

const kpis = computed(() => [
  { k: '今日营收', v: `¥${fenToYuan(summary.value?.todayIncome || '0')}`, d: '含出行费', tone: '', unit: '' },
  { k: '今日订单', v: String(summary.value?.todayOrders ?? 0), d: '全部状态', tone: '', unit: '单' },
  { k: '今日技师', v: String(onDutyTechs.value), d: '当前在排班', tone: '', unit: '人' },
  // 今日客诉无 08 契约（O-103），先置「—」不造假数据
  { k: '今日客诉', v: '—', d: '暂未接入', tone: 'warn', unit: '' },
  { k: '待审核', v: String(pendingAudit.value), d: pendingAudit.value > 0 ? '技师实名认证待处理' : '无待办', tone: pendingAudit.value > 0 ? 'alert' : '', unit: '人' },
  { k: '实时在线', v: `${onlineTechs.value} / ${therapists.value.length}`, d: '30 秒刷新', tone: 'ok', unit: '' },
])

// ── 订单流转带（39 §2.5：待接单 → 待派单 → 服务中 → 待结算；25 号态映射）─────
const flowStages = computed(() => {
  const pick = (codes: number[]) => orders.value.filter(o => codes.includes(o.status))
  const seg = (codes: number[]) => {
    const items = pick(codes)
    const last = items[0]
    const time = last?.createdAt ? last.createdAt.slice(11, 16) : ''
    return {
      n: items.length,
      meta: last ? `最近一单 ${time} 下单` : '暂无订单',
    }
  }
  return [
    { k: '待接单', ...seg([1]), to: '/dispatch/pending', link: '立即派单', alert: true },
    { k: '待派单', ...seg([2, 3, 4]), to: '/order/list', link: '手动派单', alert: false },
    { k: '服务中', ...seg([5]), to: '/order/list', link: '查看进度', alert: false },
    { k: '待结算', ...seg([8]), to: '/finance', link: '对账明细', alert: false },
  ]
})

const flowTotal = computed(() => flowStages.value.reduce((s, x) => s + x.n, 0))

// ── 待处理（39 §2.4；数据源 = 待接单池 + 待审核技师，无聚合契约不造假）──────
const todos = computed(() => {
  const list: Array<{ p: string; title: string; meta: string; action: string; to: string }> = []
  const pend = orders.value.filter(o => o.status === 1)
  const firstPend = pend[0]
  if (firstPend) {
    list.push({
      p: 'p0',
      title: `${pend.length} 单待派单 · ${firstPend.orderNo}`,
      meta: `${firstPend.serviceName}，${firstPend.appointTime}`,
      action: '直达派单',
      to: '/dispatch/pending',
    })
  }
  const audit = therapists.value.filter(t => t.status === 0)
  if (audit.length > 0) {
    list.push({
      p: 'p1',
      title: `${audit.length} 名技师待审核`,
      meta: '实名认证待处理，逾期将暂停接单',
      action: '去审核',
      to: '/therapist/list',
    })
  }
  return list
})

// ── 今日在岗（取在线技师前 4；距离无契约，显示累计单量）──────────────────
const staffOnDuty = computed(() => therapists.value.filter(t => t.onlineStatus !== 0).slice(0, 4))

function staffState(t: IMerchantTherapistResp) {
  if (t.onlineStatus === 2)
    return { cls: 'is-on', text: '服务中' }
  if (t.onlineStatus === 1)
    return { cls: 'is-on', text: '在线' }
  if (t.onlineStatus === 3)
    return { cls: 'is-wait', text: '忙碌' }
  return { cls: '', text: '离线' }
}

// ── 图表（近 7 日营收折线 / 订单柱状；皮肤对齐 pc.css .chart）──────────────
const CHART_W = 520
const CHART_H = 180
const PAD = { l: 36, r: 20, t: 20, b: 30 }

/** X 轴周几标签（原型：一 … 日） */
const WEEK_LABELS = ['日', '一', '二', '三', '四', '五', '六']
function weekLabel(date: string) {
  const d = new Date(date)
  return Number.isNaN(d.getTime()) ? date.slice(5) : WEEK_LABELS[d.getDay()]
}

/** Y 轴刻度（原型：3k / 2k / 1k / 0） */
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
  const values = trend.value.map(t => Number(t.income) / 100)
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
  return { points: pts, labels: trend.value.map(t => weekLabel(t.date)), line, area, ticks: chartTicks(max) }
})

const barChart = computed(() => {
  const values = trend.value.map(t => t.orders)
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
  return { bars, labels: trend.value.map(t => weekLabel(t.date)), ticks: chartTicks(max) }
})

function go(to: string) {
  router.push(to)
}
</script>

<template>
  <div v-loading="loading">
    <div class="page-head">
      <div>
        <h1>今日经营</h1>
        <p>{{ nowText }}</p>
      </div>
      <div class="actions">
        <button class="btn btn--sm" type="button" @click="loadData">
          <AppIcon name="i-38" :size="14" />
          刷新
        </button>
        <button class="btn btn--sm" type="button" disabled title="报表导出在后续版本接入">
          <AppIcon name="i-download" :size="14" />
          导出今日
        </button>
      </div>
    </div>

    <!-- 53 M-P1-11：接口全失败错误态 + 重试 -->
    <div v-if="loadError" class="load-error" role="alert">
      <p>数据加载失败，请检查网络后重试。</p>
      <button class="btn btn--sm" type="button" @click="loadData">重新加载</button>
    </div>

    <template v-else>
    <!-- ① KPI 带（39 §2.5：6 卡等高、左侧状态条） -->
    <section class="kpi-tape kpi-tape--6" aria-label="今日关键指标">
      <div v-for="c in kpis" :key="c.k" class="kpi" :class="`kpi--${c.tone}`">
        <p class="kpi__k">{{ c.k }}</p>
        <p class="kpi__v">{{ c.v }}<small v-if="c.unit"> {{ c.unit }}</small></p>
        <p class="kpi__d">{{ c.d }}</p>
      </div>
    </section>

    <!-- ② 订单流转带（signature） -->
    <section class="chart-panel" aria-labelledby="flow-title">
      <div class="panel-head">
        <h2 id="flow-title">订单流转</h2>
        <span>今日 {{ summary?.todayOrders ?? 0 }} 单 · 实时</span>
        <a href="#" @click.prevent="go('/order/list')">查看全部订单</a>
      </div>
      <div class="flow__rail" role="img" aria-label="待接单 / 待派单 / 服务中 / 待结算占比">
        <template v-if="flowTotal > 0">
          <span
            v-for="(s, i) in flowStages"
            :key="s.k"
            :class="`r${i + 1}`"
            :style="{ width: `${flowTotal ? (s.n / flowTotal) * 100 : 0}%` }"
          />
        </template>
        <span v-else class="r4" style="width: 100%" />
      </div>
      <div class="flow__stages">
        <div v-for="s in flowStages" :key="s.k" class="phase" :class="{ 'stage--alert': s.alert && s.n > 0 }">
          <p class="stage__k">{{ s.k }}</p>
          <p class="stage__n">{{ s.n }}</p>
          <p class="stage__meta">{{ s.meta }}</p>
          <a class="stage__link link-more" href="#" @click.prevent="go(s.to)">{{ s.link }}
            <AppIcon name="i-arrow-right" :size="12" />
          </a>
        </div>
      </div>
    </section>

    <!-- ③ 两栏：图表 + 待处理 / 在岗 + 动态 -->
    <div class="grid-main">
      <div>
        <div class="charts">
          <section class="panel chart" aria-labelledby="rev-title">
            <div class="panel-head">
              <h3 id="rev-title">近 7 日营收</h3>
              <span class="chart__legend">单位：元</span>
            </div>
            <svg viewBox="0 0 520 180" role="img" aria-label="近 7 日营收折线">
              <g stroke="var(--color-rule)" stroke-width="1">
                <line x1="36" y1="30" x2="500" y2="30" />
                <line x1="36" y1="80" x2="500" y2="80" />
                <line x1="36" y1="130" x2="500" y2="130" />
                <line x1="36" y1="150" x2="500" y2="150" />
              </g>
              <g class="chart__axis" text-anchor="end">
                <text v-for="(t, i) in lineChart.ticks" :key="i" :x="PAD.l - 6" :y="t.y + 4">{{ t.label }}</text>
              </g>
              <path v-if="lineChart.area" :d="lineChart.area" fill="var(--color-accent-soft)" />
              <path v-if="lineChart.line" :d="lineChart.line" fill="none" stroke="var(--color-accent-deep)" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" />
              <g fill="var(--color-accent-deep)">
                <circle v-for="(p, i) in lineChart.points" :key="i" :cx="p.x" :cy="p.y" r="3" />
              </g>
              <g class="chart__axis" text-anchor="middle">
                <text v-for="(l, i) in lineChart.labels" :key="i" :x="lineChart.points[i]?.x" y="170">{{ l }}</text>
              </g>
            </svg>
            <p v-if="trend.length === 0" class="chart__legend">暂无营收数据</p>
          </section>

          <section class="panel chart" aria-labelledby="order-title">
            <div class="panel-head">
              <h3 id="order-title">近 7 日订单</h3>
              <span class="chart__legend">单位：单</span>
            </div>
            <svg viewBox="0 0 520 180" role="img" aria-label="近 7 日订单柱状">
              <g stroke="var(--color-rule)" stroke-width="1">
                <line x1="36" y1="30" x2="500" y2="30" />
                <line x1="36" y1="80" x2="500" y2="80" />
                <line x1="36" y1="130" x2="500" y2="130" />
                <line x1="36" y1="150" x2="500" y2="150" />
              </g>
              <g class="chart__axis" text-anchor="end">
                <text v-for="(t, i) in barChart.ticks" :key="i" :x="PAD.l - 6" :y="t.y + 4">{{ t.label }}</text>
              </g>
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
                <text v-for="(l, i) in barChart.labels" :key="i" :x="PAD.l + (CHART_W - PAD.l - PAD.r) / barChart.bars.length * i + (CHART_W - PAD.l - PAD.r) / barChart.bars.length / 2" y="170">{{ l }}</text>
              </g>
            </svg>
            <p v-if="trend.length === 0" class="chart__legend">暂无订单数据</p>
          </section>
        </div>

        <section class="panel todo" aria-labelledby="todo-title">
          <div class="panel__body">
            <div class="panel-head">
              <h2 id="todo-title">待处理</h2>
              <span>{{ todos.length }} 项</span>
              <a href="#" @click.prevent="go('/dispatch/pending')">全部</a>
            </div>
            <template v-if="todos.length">
              <div v-for="t in todos" :key="t.title" class="todo-item">
                <span class="priority" :class="`priority--${t.p}`" aria-hidden="true" />
                <div class="todo-item__body">
                  <p class="todo-item__title">{{ t.title }}</p>
                  <p class="todo-item__meta">{{ t.meta }}</p>
                </div>
                <button class="btn btn--primary btn--sm" type="button" @click="go(t.to)">{{ t.action }}</button>
              </div>
            </template>
            <p v-else class="chart__legend">暂无待处理事项</p>
          </div>
        </section>
      </div>

      <aside>
        <section class="panel staff" aria-labelledby="staff-title">
          <div class="panel-head panel-head--pad">
            <h2 id="staff-title">今日在岗</h2>
            <span>{{ staffOnDuty.length }} 人在线</span>
          </div>
          <template v-if="staffOnDuty.length">
            <div v-for="t in staffOnDuty" :key="t.id" class="staff__row">
              <span class="avatar avatar--sm" aria-hidden="true">{{ t.name.charAt(0) }}</span>
              <div>
                <p class="staff__name">{{ t.name }}</p>
                <p class="staff__state" :class="staffState(t).cls"><i />{{ staffState(t).text }}</p>
              </div>
              <span class="staff__count">{{ t.totalOrders }} 单</span>
            </div>
          </template>
          <p v-else class="chart__legend">暂无在岗技师</p>
          <p class="staff__more">
            <a href="#" @click.prevent="go('/therapist/list')">查看全部技师</a>
          </p>
        </section>

        <section class="panel" aria-labelledby="feed-title">
          <div class="panel__body">
            <div class="panel-head">
              <h2 id="feed-title">实时动态</h2>
              <span>每 30 秒刷新</span>
            </div>
            <!-- 实时动态流无 08 契约（O-103）：先空态，不造假数据 -->
            <p class="chart__legend">暂无实时动态</p>
          </div>
        </section>
      </aside>
    </div>
    </template>
  </div>
</template>
