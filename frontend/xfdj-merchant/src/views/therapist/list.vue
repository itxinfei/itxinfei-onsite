<script setup lang="ts">
defineOptions({ name: 'TherapistListPage' })

import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  auditTherapist,
  fireTherapist,
  getMerchantTherapistDetail,
  getMerchantTherapistList,
  hireTherapist,
} from '@/api/merchant'
import type { IMerchantTherapistResp } from '@/api/merchant'
import AppIcon from '@/components/AppIcon.vue'
import { enumLabel, formatTime, ONLINE_STATUS_MAP, THERAPIST_LEVEL_MAP, THERAPIST_STATUS_MAP } from '@/utils/format'

const loading = ref(false)
const list = ref<IMerchantTherapistResp[]>([])

/** 筛选 chips（与原型 m-technician.html 一致：全部/待审核/在线/休息/离线） */
const STATUS_CHIPS = [
  { label: '全部', value: '' },
  { label: '待审核', value: 'pending' },
  { label: '在线', value: 'online' },
  { label: '休息', value: 'rest' },
  { label: '离线', value: 'offline' },
] as const
const statusFilter = ref<string>('')

const filteredList = computed(() => {
  switch (statusFilter.value) {
    case 'pending':
      return list.value.filter(t => t.status === 0)
    case 'online':
      return list.value.filter(t => t.onlineStatus === 1 || t.onlineStatus === 2)
    case 'rest':
      return list.value.filter(t => t.status === 2 || t.onlineStatus === 3)
    case 'offline':
      return list.value.filter(t => t.onlineStatus === 0)
    default:
      return list.value
  }
})

// 页头统计（39 §4：共 N 位技师 · 在线 X 人 · 待审核 Y 人）
const onlineCount = computed(() => list.value.filter(t => t.onlineStatus === 1 || t.onlineStatus === 2).length)
const pendingCount = computed(() => list.value.filter(t => t.status === 0).length)

async function loadList() {
  loading.value = true
  try {
    list.value = await getMerchantTherapistList()
  }
  finally {
    loading.value = false
  }
}

/* ---------- 状态样式 ---------- */
function statusTagType(status: number) {
  if (status === 1)
    return 'success'
  if (status === 0)
    return 'warning'
  if (status === 4)
    return 'danger'
  return 'info'
}

function onlineTagType(online: number) {
  if (online === 1)
    return 'success'
  if (online === 2)
    return 'primary'
  if (online === 3)
    return 'warning'
  return 'info'
}

/* ---------- 右侧详情（39 §4 左列表 + 右详情） ---------- */
const selectedId = ref<string | null>(null)
const detailLoading = ref(false)
const detail = ref<IMerchantTherapistResp | null>(null)

async function onRowClick(row: IMerchantTherapistResp) {
  selectedId.value = row.id
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await getMerchantTherapistDetail(row.id)
  }
  catch {
    detail.value = null
  }
  finally {
    detailLoading.value = false
  }
}

/* ---------- 审核弹窗 ---------- */
const auditVisible = ref(false)
const submitting = ref(false)
const auditTarget = ref<IMerchantTherapistResp | null>(null)
const auditForm = reactive({ approved: true, auditRemark: '' })

function openAudit(row: IMerchantTherapistResp) {
  auditTarget.value = row
  auditForm.approved = true
  auditForm.auditRemark = ''
  auditVisible.value = true
}

async function submitAudit() {
  if (!auditTarget.value)
    return
  submitting.value = true
  try {
    await auditTherapist(auditTarget.value.id, {
      approved: auditForm.approved,
      auditRemark: auditForm.auditRemark || undefined,
    })
    ElMessage.success(auditForm.approved ? '已通过审核' : '已驳回')
    auditVisible.value = false
    loadList()
  }
  finally {
    submitting.value = false
  }
}

/* ---------- 新增技师弹窗 ---------- */
const hireVisible = ref(false)
const hireFormRef = ref<FormInstance>()
const hireForm = reactive({ name: '', mobile: '' })
const hireRules: FormRules = {
  name: [{ required: true, message: '请输入技师姓名', trigger: 'blur' }],
  mobile: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
}

function openHire() {
  hireForm.name = ''
  hireForm.mobile = ''
  hireVisible.value = true
}

async function submitHire() {
  await hireFormRef.value?.validate()
  submitting.value = true
  try {
    await hireTherapist({ ...hireForm })
    ElMessage.success('招募申请已提交，技师确认后即可绑定')
    hireVisible.value = false
    loadList()
  }
  finally {
    submitting.value = false
  }
}

/* ---------- 解除绑定 ---------- */
async function handleFire(row: IMerchantTherapistResp) {
  await ElMessageBox.confirm(
    `确认与技师「${row.name}」解除绑定关系？该技师将不再出现在您的技师列表中。`,
    '解除绑定',
    { type: 'warning', confirmButtonText: '确认解绑', cancelButtonText: '取消' },
  )
  await fireTherapist(row.id)
  ElMessage.success('已解除绑定')
  loadList()
}

onMounted(loadList)
</script>

<template>
  <div>
    <!-- 页头（39 §4：标题 + 技师统计 + 导出/新增） -->
    <div class="page-head">
      <div>
        <h1>技师管理</h1>
        <p>共 {{ list.length }} 位技师 · 在线 {{ onlineCount }} 人 · 待审核 {{ pendingCount }} 人</p>
      </div>
      <div class="actions">
        <button class="btn btn--sm" type="button" disabled title="报表导出在后续版本接入">
          <AppIcon name="i-download" :size="14" />
          导出
        </button>
        <button class="btn btn--primary btn--sm" type="button" @click="openHire">
          <AppIcon name="i-28" :size="14" />
          新增技师
        </button>
      </div>
    </div>

    <el-row :gutter="16">
      <!-- 左：筛选 + 列表 -->
      <el-col :span="14">
        <el-card shadow="never" class="filter-bar">
          <div class="filter-bar__inner">
            <el-radio-group v-model="statusFilter" size="small" class="status-chips">
              <el-radio-button v-for="chip in STATUS_CHIPS" :key="chip.value" :value="chip.value">
                {{ chip.label }}
              </el-radio-button>
            </el-radio-group>
            <el-button type="primary" @click="openHire">
              招募技师
            </el-button>
          </div>
        </el-card>

        <el-card shadow="never">
          <el-table
            v-loading="loading"
            :data="filteredList"
            stripe
            highlight-current-row
            :row-class-name="({ row }: { row: IMerchantTherapistResp }) => (row.id === selectedId ? 'row-selected' : '')"
            @row-click="onRowClick"
          >
            <el-table-column prop="name" label="技师姓名" min-width="100" />
            <el-table-column prop="mobile" label="手机号" min-width="120" />
            <el-table-column label="入驻状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusTagType(row.status)" size="small">
                  {{ enumLabel(THERAPIST_STATUS_MAP, row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="在线状态" width="100">
              <template #default="{ row }">
                <el-tag :type="onlineTagType(row.onlineStatus)" size="small" effect="plain">
                  {{ enumLabel(ONLINE_STATUS_MAP, row.onlineStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="等级" width="80">
              <template #default="{ row }">
                {{ enumLabel(THERAPIST_LEVEL_MAP, row.level) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalOrders" label="累计接单" width="90" align="right" />
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click.stop="onRowClick(row)">
                  详情
                </el-button>
                <el-button
                  v-if="row.status === 0"
                  type="primary"
                  link
                  @click.stop="openAudit(row)"
                >
                  审核
                </el-button>
                <el-button
                  v-if="row.status !== 0"
                  type="danger"
                  link
                  @click.stop="handleFire(row)"
                >
                  解绑
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 右：详情（39 §4 · 点击「详情」后才显示，原型默认不展示） -->
      <el-col v-if="detail" :span="10">
        <el-card shadow="never" class="detail-card">
          <template #header>
            <span>技师详情</span>
          </template>
          <div v-loading="detailLoading">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="技师姓名">
                {{ detail?.name }}
              </el-descriptions-item>
              <el-descriptions-item label="手机号">
                {{ detail?.mobile }}
              </el-descriptions-item>
              <el-descriptions-item label="入驻状态">
                <el-tag :type="detail ? statusTagType(detail.status) : 'info'" size="small">
                  {{ detail ? enumLabel(THERAPIST_STATUS_MAP, detail.status) : '' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="在线状态">
                <el-tag v-if="detail" :type="onlineTagType(detail.onlineStatus)" size="small" effect="plain">
                  {{ enumLabel(ONLINE_STATUS_MAP, detail.onlineStatus) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="等级">
                {{ detail ? enumLabel(THERAPIST_LEVEL_MAP, detail.level) : '' }}
              </el-descriptions-item>
              <el-descriptions-item label="累计接单">
                {{ detail?.totalOrders ?? '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="评分">
                {{ detail?.rating || '-' }}
              </el-descriptions-item>
              <el-descriptions-item label="入驻时间">
                {{ detail ? formatTime(detail.createdAt) : '' }}
              </el-descriptions-item>
            </el-descriptions>
            <div v-if="detail" class="detail-actions">
              <el-button
                v-if="detail.status === 0"
                type="primary"
                @click="openAudit(detail)"
              >
                审核
              </el-button>
              <el-button
                v-if="detail.status !== 0"
                type="danger"
                plain
                @click="handleFire(detail)"
              >
                解除绑定
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" title="技师入驻审核" width="440px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="技师姓名">
          {{ auditTarget?.name }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ auditTarget?.mobile }}
        </el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" class="audit-form">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.approved">
            <el-radio-button :value="true">
              通过
            </el-radio-button>
            <el-radio-button :value="false">
              驳回
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="!auditForm.approved" label="驳回原因">
          <el-input v-model="auditForm.auditRemark" type="textarea" :rows="2" placeholder="请填写驳回原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="submitting" :disabled="submitting" @click="submitAudit">
          确认
        </el-button>
      </template>
    </el-dialog>

    <!-- 招募技师弹窗 -->
    <el-dialog v-model="hireVisible" title="招募技师" width="440px">
      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="填写技师姓名与手机号发起招募，技师确认后绑定至本商户。"
        class="hire-tip"
      />
      <el-form ref="hireFormRef" :model="hireForm" :rules="hireRules" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="hireForm.name" placeholder="技师真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="mobile">
          <el-input v-model="hireForm.mobile" placeholder="技师手机号" maxlength="11" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="hireVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="submitting" :disabled="submitting" @click="submitHire">
          发起招募
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.filter-bar {
  margin-bottom: var(--space-md);
}

.filter-bar__inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.detail-card {
  min-height: 320px;
}

.detail-actions {
  margin-top: var(--space-md);
  display: flex;
  gap: var(--space-sm);
}

.audit-form {
  margin-top: var(--space-md);
}

.hire-tip {
  margin-bottom: var(--space-md);
}

:deep(.row-selected) {
  background: var(--color-accent-mid);
}
</style>
