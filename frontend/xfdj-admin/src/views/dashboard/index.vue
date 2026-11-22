<script setup lang="ts">
defineOptions({ name: 'DashboardIndex' })
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getFinanceDashboard, getTicketStats } from '@/api/admin'
import type { IAdminFinanceDashboardResp } from '@/api/admin'
import { fenToYuan, TICKET_STATUS_MAP } from '@/utils/format'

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

function goTicket() {
  router.push('/ticket/list')
}

onMounted(loadData)
</script>

<template>
  <div class="page-head">
    <div>
      <h1>经营看板</h1>
      <p>平台经营总览 · GMV / 订单 / 退款 / 工单核心指标</p>
    </div>
    <div class="actions">
      <el-button size="small" @click="loadData">
        刷新
      </el-button>
    </div>
  </div>
  <div v-loading="loading" class="dashboard">
    <!-- KPI 卡片 -->
    <el-row :gutter="16" class="dashboard__row">
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="GMV（元）" :value="Number(fenToYuan(dashboard?.gmv))" :precision="2" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="订单总数" :value="dashboard?.orderCount ?? 0" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="dashboard__card--warning">
          <el-statistic
            title="待审核退款"
            :value="dashboard?.pendingRefundCount ?? 0"
            @click="goRefund"
          />
          <template #suffix>
            <el-link v-if="(dashboard?.pendingRefundCount ?? 0) > 0" type="danger" @click="goRefund">
              去处理
            </el-link>
          </template>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="平台收入（元）" :value="Number(fenToYuan(dashboard?.platformIncome))" :precision="2" />
        </el-card>
      </el-col>
    </el-row>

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
.dashboard__row {
  margin-bottom: 16px;
}

.dashboard__card--warning :deep(.el-statistic__number) {
  color: var(--el-color-danger);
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