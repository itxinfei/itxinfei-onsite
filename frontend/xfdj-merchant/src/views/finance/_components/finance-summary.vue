<script setup lang="ts">
/** 用途：财务报表营收概览；props：数据、加载与失败状态；emits：retry。 */
import { computed } from 'vue'
import type { IMerchantFinanceSummaryResp } from '@/api/merchant'
import { fenToYuan } from '@/utils/format'
import LoadError from '@/components/load-error.vue'

const props = defineProps<{
  summary: IMerchantFinanceSummaryResp | null
  loading: boolean
  error: boolean
}>()
defineEmits<{ retry: [] }>()

const cards = computed(() => [
  { label: '今日收入', amount: props.summary?.todayIncome, detail: `${props.summary?.todayOrders ?? 0} 笔订单`, tone: '' },
  { label: '本月收入', amount: props.summary?.monthIncome, detail: `${props.summary?.monthOrders ?? 0} 笔订单`, tone: '' },
  { label: '累计收入', amount: props.summary?.totalIncome, detail: '含已结算与待结算', tone: '' },
  { label: '待结算', amount: props.summary?.pendingSettle, detail: 'T+1 自动结算', tone: 'kpi-value--warning' },
  { label: '已结算', amount: props.summary?.settledAmount, detail: '已入账商户余额', tone: 'kpi-value--success' },
])
</script>

<template>
  <LoadError
    v-if="error"
    message="营收概览加载失败，请检查网络后重试。"
    retry-label="重试营收概览"
    inline
    :loading="loading"
    @retry="$emit('retry')"
  />
  <el-row v-else v-loading="loading" :gutter="0" class="summary-row">
    <el-col v-for="card in cards" :key="card.label" :span="4" :xs="24">
      <el-card shadow="hover" class="kpi-card">
        <div class="kpi-label">{{ card.label }}</div>
        <div class="kpi-value" :class="card.tone">¥{{ fenToYuan(card.amount || '0') }}</div>
        <div class="kpi-sub">{{ card.detail }}</div>
      </el-card>
    </el-col>
  </el-row>
</template>

<style scoped>
.summary-row { margin-bottom: var(--space-md); gap: var(--space-md); }
.kpi-card { text-align: center; }
.kpi-label { margin-bottom: var(--space-xs); color: var(--color-ink-2); font-size: var(--text-sm); }
.kpi-value { color: var(--color-ink); font-size: var(--text-title-xl); font-weight: 700; font-variant-numeric: tabular-nums; }
.kpi-value--warning { color: var(--color-warn-text); }
.kpi-value--success { color: var(--color-success); }
.kpi-sub { margin-top: var(--space-tight); color: var(--color-muted); font-size: var(--text-xs); }
@media (max-width: 620px) {
  .summary-row { margin-inline: 0; }
  .kpi-card { min-width: 0; }
}
</style>
