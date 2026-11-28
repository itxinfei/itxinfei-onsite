<script setup lang="ts">
defineOptions({ name: 'DashboardIndex' })
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getFinanceDashboard, getTicketStats } from '@/api/admin'
import type { IAdminFinanceDashboardResp } from '@/api/admin'
import { fenToYuan, TICKET_STATUS_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const router = useRouter()

const dashboard = ref<IAdminFinanceDashboardResp | null>(null)
const ticketStats = ref<Record<string, number>>({})
const loading = ref(false)
const loadError = ref(false)
const ticketError = ref(false)
const pendingTicketCount = computed(() =>
  [90, 91, 92].reduce((total, status) => total + (ticketStats.value[String(status)] ?? 0), 0),
)

async function loadData() {
  if (loading.value)
    return
  loading.value = true
  loadError.value = false
  ticketError.value = false
  try {
    const [dash, stats] = await Promise.allSettled([
      getFinanceDashboard(),
      getTicketStats(),
    ])
    loadError.value = dash.status === 'rejected'
    ticketError.value = stats.status === 'rejected'
    if (dash.status === 'fulfilled')
      dashboard.value = dash.value
    if (stats.status === 'fulfilled')
      ticketStats.value = stats.value
  }
  finally {
    loading.value = false
  }
}

function goRefund() {
  router.push('/refund/list')
}

/** 分 → 千分位元（对齐原型 kpi__v 数字口径，如 ¥86,420.00） */
function yuan(fen: string | number | null | undefined): string {
  return Number(fenToYuan(fen)).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })
}

function goTicket() {
  router.push('/ticket/list')
}

onMounted(loadData)
</script>

<template>
  <PageHead title="经营看板">
    平台经营总览 · GMV / 订单 / 退款 / 工单核心指标
    <template #actions>
      <el-button class="dashboard__refresh" size="small" :loading="loading" @click="loadData">刷新</el-button>
    </template>
  </PageHead>
  <div v-loading="loading" class="dashboard">
    <div v-if="loading && !dashboard" class="dashboard__loading" role="status" aria-live="polite">
      正在加载经营数据…
    </div>
    <template v-else>
    <el-alert
      v-if="loadError"
      class="dashboard__alert"
      type="error"
      show-icon
      :closable="false"
      title="经营数据加载失败"
      description="请检查网络后刷新，当前不展示未经确认的指标。"
    />
    <el-alert
      v-else-if="ticketError"
      class="dashboard__alert"
      type="warning"
      show-icon
      :closable="false"
      title="工单统计加载失败"
      description="经营指标已更新，工单数据请刷新重试。"
    />

    <!-- 指标带（.kpi-tape 共享组件，样式见 styles/index.css；口径与原型 operator.html 同构） -->
    <section v-if="!loadError" class="kpi-tape" aria-label="平台关键指标">
      <div class="kpi">
        <p class="kpi__k">GMV</p>
        <p class="kpi__v">¥{{ yuan(dashboard?.gmv) }}</p>
      </div>
      <div class="kpi">
        <p class="kpi__k">订单总数</p>
        <p class="kpi__v">{{ dashboard?.orderCount ?? 0 }}<small> 单</small></p>
      </div>
      <button class="kpi kpi--alert dashboard__kpi--refund" type="button" @click="goRefund">
        <span class="kpi__k">待审核退款</span>
        <span class="kpi__v">{{ dashboard?.pendingRefundCount ?? 0 }}<small> 件</small></span>
      </button>
      <div class="kpi">
        <p class="kpi__k">平台收入</p>
        <p class="kpi__v">¥{{ yuan(dashboard?.platformIncome) }}</p>
      </div>
    </section>

    <section v-if="!loadError" class="dashboard__priorities" aria-label="优先处理事项">
      <button class="dashboard__priority" type="button" @click="goRefund">
        <span class="dashboard__priority-title">待审核退款</span>
        <strong class="dashboard__priority-count">{{ dashboard?.pendingRefundCount ?? 0 }}<small> 件</small></strong>
        <span class="dashboard__priority-action">去审核</span>
      </button>
      <button class="dashboard__priority" type="button" @click="goTicket">
        <span class="dashboard__priority-title">待处理工单</span>
        <strong class="dashboard__priority-count">{{ ticketError ? '—' : pendingTicketCount }}<small v-if="!ticketError"> 件</small></strong>
        <span class="dashboard__priority-action">{{ ticketError ? '查看列表' : '去处理' }}</span>
      </button>
    </section>

    <!-- 工单统计 -->
    <el-card shadow="never" class="dashboard__section">
      <template #header>
        <div class="dashboard__section-header">
          <span>工单状态分布</span>
          <el-link class="dashboard__ticket-link" type="primary" @click="goTicket">
            查看工单列表
          </el-link>
        </div>
      </template>
      <el-alert v-if="ticketError" type="error" show-icon :closable="false" title="工单统计加载失败" />
      <el-empty v-else-if="Object.keys(ticketStats).length === 0" description="暂无工单数据" />
      <el-row v-else :gutter="16">
        <el-col v-for="(count, status) in ticketStats" :key="status" :xs="24" :sm="12" :md="8" :lg="6">
          <el-statistic
            :title="TICKET_STATUS_MAP[Number(status)] ?? `状态${status}`"
            :value="count"
          />
        </el-col>
      </el-row>
    </el-card>

    <!-- 快捷入口 -->
    <el-card shadow="never" class="dashboard__section">
      <template #header>
        <span>快捷操作</span>
      </template>
      <el-collapse>
        <el-collapse-item title="全部功能入口" name="actions">
          <el-space wrap>
            <el-button @click="router.push('/order/list')">
              订单监控
            </el-button>
            <el-button @click="router.push('/dispatch')">
              强制派单
            </el-button>
            <el-button @click="router.push('/finance/payments')">
              支付流水
            </el-button>
            <el-button @click="router.push('/coupon/list')">
              优惠券管理
            </el-button>
            <el-button @click="router.push('/alert')">
              预警中心
            </el-button>
            <el-button @click="router.push('/sys/user')">
              运营账号
            </el-button>
          </el-space>
        </el-collapse-item>
      </el-collapse>
    </el-card>
    </template>
  </div>
</template>

<style scoped>
/* 待审核退款指标可点进退款审核（语义色由 .kpi--alert 承担） */
.dashboard__alert {
  margin-bottom: var(--space-md);
}

.dashboard__priorities {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-md);
  margin-bottom: var(--space-md);
}

.dashboard__priority {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: var(--space-2xs) var(--space-sm);
  min-width: 0;
  min-height: var(--control-h-touch);
  padding: var(--space-md);
  border: 1px solid var(--color-rule);
  border-radius: var(--radius-card);
  background: var(--color-paper);
  color: var(--color-ink);
  font: inherit;
  text-align: left;
  cursor: pointer;
}

.dashboard__priority-title {
  min-width: 0;
  color: var(--color-ink-2);
  font-size: var(--text-sm);
}

.dashboard__priority-count {
  grid-column: 2;
  grid-row: 1 / 3;
  align-self: center;
  font-family: var(--font-num);
  font-size: var(--text-2xl);
  font-variant-numeric: tabular-nums;
}

.dashboard__priority-count small {
  font-size: var(--text-xs);
  font-weight: 400;
}

.dashboard__priority-action {
  color: var(--color-accent-deep);
  font-size: var(--text-sm);
  font-weight: 600;
}

.dashboard__priority:focus-visible,
.dashboard__ticket-link:focus-visible {
  outline: 2px solid var(--color-focus);
  outline-offset: 2px;
}

.dashboard__ticket-link {
  display: inline-flex;
  align-items: center;
  min-height: var(--control-h-touch);
}

.dashboard__refresh {
  min-height: var(--control-h-touch);
}

.dashboard__loading {
  padding: var(--space-3xl) 0;
  color: var(--color-muted);
  text-align: center;
}

.dashboard__kpi--refund {
  width: 100%;
  border-top: 0;
  border-right: 0;
  border-bottom: 0;
  background: transparent;
  color: inherit;
  font: inherit;
  text-align: left;
  cursor: pointer;
}

.dashboard__kpi--refund .kpi__v {
  display: block;
}

.dashboard__kpi--refund:focus-visible {
  outline: 2px solid var(--color-focus);
  outline-offset: -2px;
}

.dashboard__section {
  margin-bottom: var(--space-md);
}

.dashboard__section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>