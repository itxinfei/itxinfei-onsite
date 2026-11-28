<script setup lang="ts">
defineOptions({ name: 'FinancePage' })

import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getMerchantFinanceEntries,
  getMerchantFinanceSummary,
  getMerchantSettlements,
} from '@/api/merchant'
import type {
  IMerchantFinanceEntryResp,
  IMerchantFinanceSummaryResp,
  IMerchantSettlementResp,
} from '@/api/merchant'
import { enumLabel, fenToYuan, formatTime, SETTLE_STATUS_MAP } from '@/utils/format'
import AppIcon from '@/components/AppIcon.vue'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const loadError = ref(false)
const summaryError = ref(false)
const summaryLoading = ref(false)
const summary = ref<IMerchantFinanceSummaryResp | null>(null)
const settlements = ref<IMerchantSettlementResp[]>([])
const entries = ref<IMerchantFinanceEntryResp[]>([])

const activeTab = ref<'settlements' | 'entries'>('settlements')

/** 收支流水筛选（39 §6.1 ③；08 finance/entries 无筛选参数 → M1 静态，O-100） */
const ENTRY_TYPES = ['服务收入', '出行费', '加钟收入', '平台抽佣', '退款', '罚款', '推荐奖励']
const entryFilter = ref<{ dateRange: string[], type: '' | string }>({ dateRange: [], type: '' })

function handleEntryQuery() {
  ElMessage.info('M1 未开放：08 收支流水无筛选参数（45 §8 O-100），筛选待契约补齐')
}

function handleEntryExport() {
  ElMessage.info('M1 未开放：导出无 08 契约（45 §8 O-100）')
}

async function loadData() {
  loading.value = true
  loadError.value = false
  summaryError.value = false
  try {
    const [s, st, e] = await Promise.allSettled([
      getMerchantFinanceSummary(),
      getMerchantSettlements(),
      getMerchantFinanceEntries(),
    ])
    if ([s, st, e].every(r => r.status === 'rejected'))
      loadError.value = true
    if (s.status === 'fulfilled') {
      summary.value = s.value
    }
    else {
      summary.value = null
      summaryError.value = true
    }
    if (st.status === 'fulfilled')
      settlements.value = st.value
    if (e.status === 'fulfilled')
      entries.value = e.value
  }
  finally {
    loading.value = false
  }
}

async function loadSummary() {
  summaryLoading.value = true
  try {
    summary.value = await getMerchantFinanceSummary()
    summaryError.value = false
  }
  catch {
    summary.value = null
    summaryError.value = true
  }
  finally {
    summaryLoading.value = false
  }
}

/** 流水金额正负着色 */
function entryAmountClass(amount: string) {
  return Number(amount) >= 0 ? 'amount-in' : 'amount-out'
}

function settleTagType(status: number) {
  return status === 1 ? 'success' : 'warning'
}

onMounted(loadData)
</script>

<template>
  <div v-loading="loading">
    <!-- 页头（39 §6.1：标题 + 结算说明 + 导出） -->
    <PageHead title="财务报表">
      结算概览 · 阶梯抽佣 · 收支流水 · T+1 自动结算
      <template #actions>

        <button class="btn btn--sm" type="button" disabled title="报表导出在后续版本接入">
        <AppIcon name="i-download" :size="14" />
        导出
        </button>
      </template>
    </PageHead>

    <!-- 53 M-P1-11：接口全失败错误态 + 重试 -->
    <div v-if="loadError" class="load-error" role="alert">
      <p>财务数据加载失败，请检查网络后重试。</p>
      <button class="btn btn--sm" type="button" @click="loadData">重新加载</button>
    </div>

    <template v-else>
    <!-- 营收概览卡片 -->
    <div v-if="summaryError" class="summary-error" role="alert">
      <p>营收概览加载失败，下方结算单和收支流水仍可查看。</p>
      <button class="btn btn--sm" type="button" :disabled="summaryLoading" @click="loadSummary">
        {{ summaryLoading ? '正在重试…' : '重试营收概览' }}
      </button>
    </div>
    <el-row v-else v-loading="summaryLoading" :gutter="16" class="summary-row">
      <el-col :span="4">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-label">
            今日收入
          </div>
          <div class="kpi-value">
            ¥{{ fenToYuan(summary?.todayIncome || '0') }}
          </div>
          <div class="kpi-sub">
            {{ summary?.todayOrders ?? 0 }} 笔订单
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-label">
            本月收入
          </div>
          <div class="kpi-value">
            ¥{{ fenToYuan(summary?.monthIncome || '0') }}
          </div>
          <div class="kpi-sub">
            {{ summary?.monthOrders ?? 0 }} 笔订单
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-label">
            累计收入
          </div>
          <div class="kpi-value">
            ¥{{ fenToYuan(summary?.totalIncome || '0') }}
          </div>
          <div class="kpi-sub">
            含已结算与待结算
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-label">
            待结算
          </div>
          <div class="kpi-value kpi-value--warning">
            ¥{{ fenToYuan(summary?.pendingSettle || '0') }}
          </div>
          <div class="kpi-sub">
            T+1 自动结算
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-label">
            已结算
          </div>
          <div class="kpi-value kpi-value--success">
            ¥{{ fenToYuan(summary?.settledAmount || '0') }}
          </div>
          <div class="kpi-sub">
            已入账商户余额
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 结算单 / 流水 明细 -->
    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <!-- 结算单 -->
        <el-tab-pane label="结算单" name="settlements">
          <el-table :data="settlements" stripe>
            <el-table-column label="关联信息" min-width="200">
              <template #default="{ row }">
                <div class="cell-stack">
                  <span class="cell-primary">{{ row.settlementId || '-' }}</span>
                  <span class="cell-secondary">订单 {{ row.orderNo || '-' }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="serviceName" label="服务项目" min-width="120" />
            <el-table-column label="实付金额" width="110" align="right">
              <template #default="{ row }">
                ¥{{ fenToYuan(row.payAmount) }}
              </template>
            </el-table-column>
            <el-table-column label="平台抽佣" width="110" align="right">
              <template #default="{ row }">
                <span class="amount-out">-¥{{ fenToYuan(row.commission) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="商户应得" width="110" align="right">
              <template #default="{ row }">
                <span class="amount-in">¥{{ fenToYuan(row.merchantIncome) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="结算状态" width="100">
              <template #default="{ row }">
                <el-tag :type="settleTagType(row.settleStatus)" size="small">
                  {{ enumLabel(SETTLE_STATUS_MAP, row.settleStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="结算时间" width="170">
              <template #default="{ row }">
                {{ row.settledAt ? formatTime(row.settledAt) : '-' }}
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="settlements.length === 0" description="暂无结算单" :image-size="60" />
        </el-tab-pane>

        <!-- 收支流水 -->
        <el-tab-pane label="收支流水" name="entries">
          <!-- 筛选行（39 §6.1 ③） -->
          <div class="entry-filter">
            <el-date-picker
              v-model="entryFilter.dateRange"
              type="daterange"
              value-format="YYYY-MM-DD"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 240px"
            />
            <el-select v-model="entryFilter.type" placeholder="全部类型" clearable style="width: 140px">
              <el-option v-for="t in ENTRY_TYPES" :key="t" :value="t" :label="t" />
            </el-select>
            <el-button type="primary" @click="handleEntryQuery">
              查询
            </el-button>
            <el-button @click="handleEntryExport">
              导出
            </el-button>
          </div>
          <el-table :data="entries" stripe>
            <el-table-column prop="id" label="流水号" min-width="180" />
            <el-table-column label="类型" width="110">
              <template #default="{ row }">
                {{ row.typeLabel || '' }}
              </template>
            </el-table-column>
            <el-table-column label="金额" width="120" align="right">
              <template #default="{ row }">
                <span :class="entryAmountClass(row.amount)">
                  {{ Number(row.amount) >= 0 ? '+' : '' }}¥{{ fenToYuan(row.amount) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="orderNo" label="关联订单" min-width="180" />
            <el-table-column prop="remark" label="备注" min-width="160">
              <template #default="{ row }">
                {{ row.remark || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="时间" width="170">
              <template #default="{ row }">
                {{ formatTime(row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="entries.length === 0" description="暂无流水记录" :image-size="60" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
    </template>
  </div>
</template>

<style scoped>
.summary-error {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  margin-bottom: var(--space-md);
  padding: var(--space-md);
  border: 1px solid var(--color-alert-strong);
  border-radius: var(--radius-sm);
  color: var(--color-alert-text);
  background: var(--color-alert-soft);
}

.summary-error p {
  flex: 1;
  min-width: 0;
  margin: 0;
}

.summary-row {
  margin-bottom: var(--space-md);
}

.kpi-card {
  text-align: center;
}

.kpi-label {
  font-size: var(--text-sm);
  color: var(--color-ink-2);
  margin-bottom: var(--space-xs);
}

.kpi-value {
  font-size: var(--text-title-xl);
  font-weight: 700;
  color: var(--color-ink);
}

/* 53 M-P0-6：Element 默认色 → 品牌语义令牌（金额红绿走品牌族） */
.kpi-value--warning {
  color: var(--color-warn-text);
}

.kpi-value--success {
  color: var(--color-success);
}

.kpi-sub {
  font-size: var(--text-xs);
  color: var(--color-muted);
  margin-top: var(--space-tight);
}

.entry-filter {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-bottom: var(--space-sm);
}

.cell-stack {
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
  min-width: 0;
}

.cell-primary,
.cell-secondary {
  min-width: 0;
  overflow-wrap: anywhere;
}

.cell-primary {
  color: var(--color-ink);
}

.cell-secondary {
  color: var(--color-muted);
  font-size: var(--text-xs);
}

.amount-in {
  color: var(--color-success);
  font-weight: 600;
}

.amount-out {
  color: var(--color-alert-text);
  font-weight: 600;
}
</style>