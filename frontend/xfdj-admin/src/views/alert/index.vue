<script setup lang="ts">
defineOptions({ name: 'AlertIndex' })
import { onMounted, ref } from 'vue'
import { getAlertList } from '@/api/admin'
import type { IAlertItemResp } from '@/api/admin'
import { formatTime } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const loadError = ref(false)
const list = ref<IAlertItemResp[]>([])

const ALERT_TYPE_MAP: Record<string, string> = {
  THERAPIST_OFFLINE: '技师离线',
  CITY_BAD_REVIEW: '城市差评率',
  MERCHANT_REFUND_RATE: '商户退款率',
}

async function loadData() {
  loading.value = true
  loadError.value = false
  try {
    list.value = await getAlertList()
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
  <PageHead title="预警中心">
    技师离线 / 城市差评率 / 商户退款率实时告警
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never">
      <el-alert
        title="M1 为查询型看板，实时计算 3 类告警规则（技师离线 / 城市差评率 / 商户退款率），不持久化告警记录。"
        type="info"
        :closable="false"
        class="alert-tip"
      />
      <el-alert
        v-if="loadError"
        type="error"
        show-icon
        :closable="false"
        title="告警加载失败"
        description="请检查网络后重试，当前不展示未经确认的告警结果。"
      >
        <el-button link type="primary" @click="loadData">重试</el-button>
      </el-alert>
      <el-table v-else v-loading="loading" :data="list" stripe>
        <el-table-column prop="alertType" label="告警类型" width="140">
          <template #default="{ row }">
            {{ ALERT_TYPE_MAP[row.alertType] ?? row.alertType }}
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="90">
          <template #default="{ row }">
            <el-tag :type="row.priority === 0 ? 'danger' : 'warning'" size="small">
              {{ row.priority === 0 ? 'P0' : 'P1' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetName" label="告警目标" min-width="160" show-overflow-tooltip />
        <el-table-column prop="targetId" label="目标ID" min-width="140" show-overflow-tooltip />
        <el-table-column prop="metricValue" label="当前指标" width="120" align="right" />
        <el-table-column prop="threshold" label="告警阈值" width="120" align="right" />
        <el-table-column prop="triggeredAt" label="触发时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.triggeredAt) }}
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loadError && !loading && list.length === 0" description="当前无告警" />
    </el-card>
  </div>
</template>

<style scoped>
.alert-tip {
  margin-bottom: 16px;
}
</style>