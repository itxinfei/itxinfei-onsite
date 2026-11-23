<script setup lang="ts">
defineOptions({ name: 'ActivityList' })
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getActivityList, createActivity, updateActivity, onlineActivity, offlineActivity } from '@/api/admin'
import type { IActivityResp, IActivityReq } from '@/api/admin'
import { formatTime } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const list = ref<IActivityResp[]>([])
const total = ref(0)

const query = reactive({
  status: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getActivityList(query)
    list.value = resp.list
    total.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

// ---- 创建/编辑弹窗 ----
const dialogVisible = ref(false)
const dialogTitle = ref('创建营销活动')
const editingId = ref<string | null>(null)
const submitLoading = ref(false)

const ACTIVITY_STATUS_MAP: Record<number, string> = { 0: '未上线', 1: '进行中', 2: '已下线' }
const ACTIVITY_TYPE_MAP: Record<number, string> = { 1: '满减', 2: '折扣', 3: '秒杀', 4: '拼团' }

const form = reactive({
  name: '',
  type: 1,
  banner: '',
  ruleJson: '',
  startTime: '',
  endTime: '',
  status: 0,
})

function resetForm() {
  form.name = ''
  form.type = 1
  form.banner = ''
  form.ruleJson = ''
  form.startTime = ''
  form.endTime = ''
  form.status = 0
}

function openCreate() {
  editingId.value = null
  dialogTitle.value = '创建营销活动'
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: IActivityResp) {
  editingId.value = row.id
  dialogTitle.value = '编辑营销活动'
  form.name = row.name
  form.type = row.type
  form.banner = row.banner || ''
  form.ruleJson = row.ruleJson || ''
  form.startTime = row.startTime
  form.endTime = row.endTime
  form.status = row.status
  dialogVisible.value = true
}

function buildReq(): IActivityReq {
  return {
    name: form.name,
    type: form.type,
    banner: form.banner || undefined,
    ruleJson: form.ruleJson || undefined,
    startTime: form.startTime,
    endTime: form.endTime,
    status: form.status,
  }
}

async function handleSubmit() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写活动名称')
    return
  }
  submitLoading.value = true
  try {
    if (editingId.value) {
      await updateActivity(editingId.value, buildReq())
      ElMessage.success('修改成功')
    }
    else {
      await createActivity(buildReq())
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  }
  finally {
    submitLoading.value = false
  }
}

async function handleOnline(row: IActivityResp) {
  await ElMessageBox.confirm(`确认上线活动「${row.name}」？`, '上线确认')
  await onlineActivity(row.id)
  ElMessage.success('活动已上线')
  loadData()
}

async function handleOffline(row: IActivityResp) {
  await ElMessageBox.confirm(`确认下线活动「${row.name}」？`, '下线确认')
  await offlineActivity(row.id)
  ElMessage.success('活动已下线')
  loadData()
}

function statusTagType(status: number) {
  if (status === 1)
    return 'success'
  if (status === 2)
    return 'info'
  return 'warning'
}

onMounted(loadData)
</script>

<template>
  <PageHead title="营销活动">
    活动创建与上下架 · 状态管理
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never" class="filter-bar">
      <el-form inline @submit.prevent="() => { query.page = 1; loadData() }">
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option
              v-for="(label, value) in ACTIVITY_STATUS_MAP"
              :key="value"
              :label="label"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="() => { query.page = 1; loadData() }">
            查询
          </el-button>
          <el-button type="success" @click="openCreate">
            新建活动
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="name" label="活动名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="80">
          <template #default="{ row }">
            {{ ACTIVITY_TYPE_MAP[row.type] ?? row.type }}
          </template>
        </el-table-column>
        <el-table-column prop="banner" label="Banner" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.banner || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ ACTIVITY_STATUS_MAP[row.status] ?? row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">
              编辑
            </el-button>
            <el-button v-if="row.status !== 1" link type="success" @click="handleOnline(row)">
              上线
            </el-button>
            <el-button v-if="row.status === 1" link type="danger" @click="handleOffline(row)">
              下线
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

    <!-- 创建/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="活动名称" required>
          <el-input v-model="form.name" placeholder="如：618大促" />
        </el-form-item>
        <el-form-item label="活动类型">
          <el-select v-model="form.type" style="width: 160px">
            <el-option
              v-for="(label, value) in ACTIVITY_TYPE_MAP"
              :key="value"
              :label="label"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="Banner">
          <el-input v-model="form.banner" placeholder="Banner 图片 URL（可选）" />
        </el-form-item>
        <el-form-item label="活动规则">
          <el-input
            v-model="form.ruleJson"
            type="textarea"
            :rows="3"
            placeholder='规则 JSON（可选），如 {"threshold":100,"discount":20}'
          />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 160px">
            <el-option label="未上线" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已下线" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.filter-bar {
  margin-bottom: 12px;
}

.filter-bar :deep(.el-form-item) {
  margin-bottom: 0;
}

.page-bar {
  margin-top: 12px;
  justify-content: flex-end;
}
</style>