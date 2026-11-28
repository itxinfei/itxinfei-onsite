<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getFinancePlatformIncome } from '@/api/admin'
import type { IAdminPlatformIncomeResp } from '@/api/admin'
import { fenToYuan } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const loadError = ref(false)
const list = ref<IAdminPlatformIncomeResp[]>([])

async function loadData() {
  loading.value = true
  loadError.value = false
  try {
    list.value = await getFinancePlatformIncome()
  }
  catch {
    list.value = []
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <PageHead title="平台收入">
    按日聚合 · 平台收入与商户分账报表
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never">
      <el-alert
        v-if="loadError"
        type="error"
        show-icon
        :closable="false"
        title="平台收入加载失败"
        description="请检查网络后重试，当前不展示未经确认的收入结果。"
      >
        <el-button link type="primary" @click="loadData">重试</el-button>
      </el-alert>
      <el-table v-else v-loading="loading" :data="list" stripe>
        <el-table-column prop="statDate" label="日期" width="130" />
        <el-table-column prop="platformAmount" label="平台收入" width="130" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.platformAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="merchantAmount" label="商户分账" width="130" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.merchantAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="therapistAmount" label="技师分账" width="130" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.therapistAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="orderCount" label="订单数" width="110" align="right" />
      </el-table>
      <el-empty v-if="!loadError && !loading && list.length === 0" description="暂无收入数据" />
    </el-card>
  </div>
</template>