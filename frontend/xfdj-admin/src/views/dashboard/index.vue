<script setup lang="ts">
defineOptions({ name: 'DashboardIndex' })
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getFinanceDashboard, getTicketStats } from '@/api/admin'
import type { IAdminFinanceDashboardResp } from '@/api/admin'
import { fenToYuan, TICKET_STATUS_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const router = useRouter()

const dashboard = ref<IAdminFinanceDashboardResp | null>(null)
const ticketStats = ref<Record<string, number>>({})
const loading = ref(false)

async function loadData() {
  loading.value = true
  try {
    const [dash, stats] = await Promise.all([
      getFinanceDashboard(),
      getTicketStats().catch(() => ({})),
    ])
    dashboard.value = dash
    ticketStats.value = stats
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
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div v-loading="loading" class="dashboard">
    <!-- 指标带（.kpi-tape 共享组件，样式见 styles/index.css；口径与原型 operator.html 同构） -->
    <section class="kpi-tape" aria-label="平台关键指标">
      <div class="kpi">
        <p class="kpi__k">GMV</p>
        <p class="kpi__v">¥{{ yuan(dashboard?.gmv) }}</p>
      </div>
      <div class="kpi">
        <p class="kpi__k">订单总数</p>
        <p class="kpi__v">{{ dashboard?.orderCount ?? 0 }}<small> 单</small></p>
      </div>
      <div class="kpi kpi--alert dashboard__kpi--refund" @click="goRefund">
        <p class="kpi__k">待审核退款</p>
        <p class="kpi__v">{{ dashboard?.pendingRefundCount ?? 0 }}<small> 件</small></p>
      </div>
      <div class="kpi">
        <p class="kpi__k">平台收入</p>
        <p class="kpi__v">¥{{ yuan(dashboard?.platformIncome) }}</p>
      </div>
    </section>

    <!-- 工单统计 -->
    <el-card shadow="hover" class="dashboard__section">
      <template #header>
        <div class="dashboard__section-header">
          <span>工单状态分布</span>
          <el-link type="primary" @click="goTicket">
            查看工单列表
          </el-link>
        </div>
      </template>
      <el-empty v-if="Object.keys(ticketStats).length === 0" description="暂无工单数据" />
      <el-row v-else :gutter="16">
        <el-col v-for="(count, status) in ticketStats" :key="status" :span="4">
          <el-statistic
            :title="TICKET_STATUS_MAP[Number(status)] ?? `状态${status}`"
            :value="count"
          />
        </el-col>
      </el-row>
    </el-card>

    <!-- 快捷入口 -->
    <el-card shadow="hover" class="dashboard__section">
      <template #header>
        <span>快捷操作</span>
      </template>
      <el-space wrap>
        <el-button @click="router.push('/order/list')">
          订单监控
        </el-button>
        <el-button @click="router.push('/refund/list')">
          退款审核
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
        <el-button @click="router.push('/ticket/list')">
          客服工单
        </el-button>
        <el-button @click="router.push('/alert')">
          预警中心
        </el-button>
        <el-button @click="router.push('/sys/user')">
          运营账号
        </el-button>
      </el-space>
    </el-card>
  </div>
</template>

<style scoped>
/* 待审核退款指标可点进退款审核（语义色由 .kpi--alert 承担） */
.dashboard__kpi--refund {
  cursor: pointer;
}

.dashboard__section {
  margin-bottom: 16px;
}

.dashboard__section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>