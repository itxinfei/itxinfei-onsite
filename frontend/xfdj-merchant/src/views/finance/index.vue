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
import LoadError from '@/components/load-error.vue'
import PageHead from '@/components/page-head.vue'
import FinanceSummary from './_components/finance-summary.vue'

const loading = ref(false)
let loadDataRequestSeq = 0
const summaryError = ref(false)
const summaryLoading = ref(false)
const summary = ref<IMerchantFinanceSummaryResp | null>(null)
const settlementsError = ref(false)
const settlementsLoading = ref(false)
const settlements = ref<IMerchantSettlementResp[]>([])
const entriesError = ref(false)
const entriesLoading = ref(false)
const entries = ref<IMerchantFinanceEntryResp[]>([])
let summaryRequestSeq = 0
let settlementsRequestSeq = 0
let entriesRequestSeq = 0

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

async function loadSummary() {
  const seq = ++summaryRequestSeq
  summaryLoading.value = true
  summaryError.value = false
  summary.value = null
  try {
    const data = await getMerchantFinanceSummary()
    if (seq !== summaryRequestSeq)
      return
    summary.value = data
  }
  catch {
    if (seq === summaryRequestSeq)
      summaryError.value = true
  }
  finally {
    if (seq === summaryRequestSeq)
      summaryLoading.value = false
  }
}

async function loadSettlements() {
  const seq = ++settlementsRequestSeq
  settlementsLoading.value = true
  settlementsError.value = false
  settlements.value = []
  try {
    const data = await getMerchantSettlements()
    if (seq !== settlementsRequestSeq)
      return
    settlements.value = data
  }
  catch {
    if (seq === settlementsRequestSeq)
      settlementsError.value = true
  }
  finally {
    if (seq === settlementsRequestSeq)
      settlementsLoading.value = false
  }
}

async function loadEntries() {
  const seq = ++entriesRequestSeq
  entriesLoading.value = true
  entriesError.value = false
  entries.value = []
  try {
    const data = await getMerchantFinanceEntries()
    if (seq !== entriesRequestSeq)
      return
    entries.value = data
  }
  catch {
    if (seq === entriesRequestSeq)
      entriesError.value = true
  }
  finally {
    if (seq === entriesRequestSeq)
      entriesLoading.value = false
  }
}

async function loadData() {
  const seq = ++loadDataRequestSeq
  loading.value = true
  await Promise.all([loadSummary(), loadSettlements(), loadEntries()])
  if (seq === loadDataRequestSeq)
    loading.value = false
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

    <FinanceSummary
      :summary="summary"
      :loading="summaryLoading"
      :error="summaryError"
      @retry="loadSummary"
    />

    <!-- 结算单 / 流水 明细 -->
    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <!-- 结算单 -->
        <el-tab-pane label="结算单" name="settlements">
          <LoadError
            v-if="settlementsError"
            message="结算单加载失败，请检查网络后重试。"
            retry-label="重新加载结算单"
            :loading="settlementsLoading"
            @retry="loadSettlements"
          />
          <template v-else>
          <el-table v-loading="settlementsLoading" :data="settlements" stripe>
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
          <el-empty v-if="!settlementsLoading && settlements.length === 0" description="暂无结算单" :image-size="60" />
          </template>
        </el-tab-pane>

        <!-- 收支流水 -->
        <el-tab-pane label="收支流水" name="entries">
          <LoadError
            v-if="entriesError"
            message="收支流水加载失败，请检查网络后重试。"
            retry-label="重新加载收支流水"
            :loading="entriesLoading"
            @retry="loadEntries"
          />
          <template v-else>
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
          <el-table v-loading="entriesLoading" :data="entries" stripe>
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
          <el-empty v-if="!entriesLoading && entries.length === 0" description="暂无流水记录" :image-size="60" />
          </template>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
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