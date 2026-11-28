<script setup lang="ts">
defineOptions({ name: 'ReviewList' })
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReviewList, auditReview } from '@/api/admin'
import type { IAdminReviewResp } from '@/api/admin'
import { formatTime } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const list = ref<IAdminReviewResp[]>([])
const total = ref(0)

const query = reactive({
  isVisible: undefined as number | undefined,
  therapistId: '',
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getReviewList({
      isVisible: query.isVisible,
      therapistId: query.therapistId || undefined,
      page: query.page,
      pageSize: query.pageSize,
    })
    list.value = resp.list
    total.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

async function handleAudit(row: IAdminReviewResp, visible: boolean) {
  await ElMessageBox.confirm(
    visible ? `确认显示该评价？` : `确认隐藏该评价？（隐藏不物理删除）`,
    visible ? '显示评价' : '隐藏评价',
  )
  await auditReview(row.id, visible)
  ElMessage.success(visible ? '已显示' : '已隐藏')
  loadData()
}

function ratingType(rating: number) {
  if (rating >= 4)
    return 'success'
  if (rating >= 3)
    return 'warning'
  return 'danger'
}

onMounted(loadData)
</script>

<template>
  <PageHead title="评价管理">
    用户评价审核 · 可见性控制
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never" class="filter-bar">
      <el-form inline @submit.prevent="() => { query.page = 1; loadData() }">
        <el-form-item label="可见状态">
          <el-select v-model="query.isVisible" placeholder="全部" clearable style="width: 120px">
            <el-option label="可见" :value="1" />
            <el-option label="已隐藏" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="技师ID">
          <el-input
            v-model="query.therapistId"
            placeholder="按技师ID筛选"
            clearable
            style="width: 200px"
            @keyup.enter="() => { query.page = 1; loadData() }"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="() => { query.page = 1; loadData() }">
            查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column label="关联信息" min-width="220">
          <template #default="{ row }">
            <div class="cell-stack">
              <span class="cell-primary">订单 {{ row.orderId }}</span>
              <span class="cell-secondary">用户 {{ row.userId }} · 技师 {{ row.therapistId }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="160">
          <template #default="{ row }">
            <div class="rating-cell">
              <el-tag :type="ratingType(row.overallRating)">
                {{ row.overallRating }}
              </el-tag>
              <span class="rating-detail">技能 {{ row.skillRating }} · 服务 {{ row.serviceRating }} · 守时 {{ row.punctualRating }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.isAnonymous === 1 ? '[匿名] ' : '' }}{{ row.content }}
          </template>
        </el-table-column>
        <el-table-column prop="tags" label="标签" width="90" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.tags || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="isVisible" label="状态" width="70">
          <template #default="{ row }">
            <el-tag :type="row.isVisible === 1 ? 'success' : 'info'">
              {{ row.isVisible === 1 ? '可见' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="评价时间" width="140">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button v-if="row.isVisible === 1" link type="danger" @click="handleAudit(row, false)">
              隐藏
            </el-button>
            <el-button v-else link type="success" @click="handleAudit(row, true)">
              显示
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="page-bar"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>
  </div>
</template>

<style scoped>
.filter-bar {
  margin-bottom: var(--space-md);
}

.filter-bar :deep(.el-form-item) {
  margin-bottom: 0;
}

.page-bar {
  margin-top: var(--space-md);
  justify-content: flex-end;
}

.cell-stack {
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
  min-width: 0;
}

.cell-primary,
.cell-secondary,
.rating-detail {
  overflow-wrap: anywhere;
}

.cell-primary {
  color: var(--el-text-color-primary);
}

.cell-secondary,
.rating-detail {
  color: var(--el-text-color-secondary);
  font-size: var(--text-xs);
}

.rating-cell {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  min-width: 0;
}

.rating-detail {
  min-width: 0;
}
</style>