<script setup lang="ts">
/**
 * 技师管理（商户端）—— 39 §4 / 原型 m-technician.html 的装配页：
 * 筛选条 + 列表（左 14 栏）、技师详情（右 10 栏）、两个弹窗。
 *
 * 页面只留数据拉取、筛选计算与跨组件流程；视觉与表单结构拆进 _components：
 * - therapist-table.vue        列表（序号/姓名/等级/评分/接单数/状态/操作，选中行走原生高亮）
 * - therapist-detail-card.vue  右侧详情卡（点击「详情」后才出现）
 * - therapist-audit-dialog.vue 入驻审核（通过/驳回 + 驳回原因）
 * - therapist-hire-dialog.vue  招募技师（姓名/手机号校验）
 * - therapist-utils.ts         筛选 chips、状态口径与标签色，四处共用一份
 *
 * 筛选条用共享 .filter-bar（pc.css 的卡片式筛选外壳，m-orders / m-technician 共用），
 * 不在页面里另写一套 padding/border，避免再出现「同一筛选条两种高度」。
 */
defineOptions({ name: 'TherapistListPage' })

import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  auditTherapist,
  fireTherapist,
  getMerchantTherapistDetail,
  getMerchantTherapistList,
  hireTherapist,
} from '@/api/merchant'
import type { IMerchantTherapistResp } from '@/api/merchant'
import { asArray } from '@/utils/format'
import AppIcon from '@/components/AppIcon.vue'
import LoadError from '@/components/load-error.vue'
import PageHead from '@/components/page-head.vue'
import type { ChipKey } from './_components/therapist-utils'
import { isOnline, isPending, matchChip, STATUS_CHIPS } from './_components/therapist-utils'
import TherapistTable from './_components/therapist-table.vue'
import TherapistDetailCard from './_components/therapist-detail-card.vue'
import TherapistAuditDialog from './_components/therapist-audit-dialog.vue'
import TherapistHireDialog from './_components/therapist-hire-dialog.vue'

const loading = ref(false)
const loadError = ref(false)
const list = ref<IMerchantTherapistResp[]>([])
let listRequestSeq = 0
const statusFilter = ref<ChipKey>('')
const keyword = ref('')

const filteredList = computed(() => {
  const kw = keyword.value.trim()
  return list.value.filter((t) => {
    if (!matchChip(t, statusFilter.value))
      return false
    if (!kw)
      return true
    return t.name.includes(kw) || t.mobile.includes(kw)
  })
})

// 页头统计（原型 m-technician：共 N 位技师 · 在线 X 人 · 待审核 Y 人）
const onlineCount = computed(() => list.value.filter(t => !isPending(t) && isOnline(t)).length)
const pendingCount = computed(() => list.value.filter(t => isPending(t)).length)

async function loadList() {
  const seq = ++listRequestSeq
  loading.value = true
  loadError.value = false
  list.value = []
  try {
    const data = asArray<IMerchantTherapistResp>(await getMerchantTherapistList())
    if (seq !== listRequestSeq)
      return
    list.value = data
  }
  catch {
    if (seq === listRequestSeq)
      loadError.value = true
  }
  finally {
    if (seq === listRequestSeq)
      loading.value = false
  }
}

/* ---------- 右侧详情 ---------- */
const selectedId = ref<string | null>(null)
const detailLoading = ref(false)
const detailError = ref(false)
const detail = ref<IMerchantTherapistResp | null>(null)
let detailRequestSeq = 0

async function loadDetail(id: string) {
  const seq = ++detailRequestSeq
  detailLoading.value = true
  detailError.value = false
  detail.value = null
  try {
    const data = await getMerchantTherapistDetail(id)
    if (seq !== detailRequestSeq)
      return
    detail.value = data
  }
  catch {
    if (seq === detailRequestSeq)
      detailError.value = true
  }
  finally {
    if (seq === detailRequestSeq)
      detailLoading.value = false
  }
}

async function onRowClick(row: IMerchantTherapistResp) {
  selectedId.value = row.id
  await loadDetail(row.id)
}

async function retryDetail() {
  if (selectedId.value)
    await loadDetail(selectedId.value)
}

/* ---------- 审核弹窗 ---------- */
const auditVisible = ref(false)
const submitting = ref(false)
const auditTarget = ref<IMerchantTherapistResp | null>(null)

function openAudit(row: IMerchantTherapistResp) {
  auditTarget.value = row
  auditVisible.value = true
}

async function submitAudit(payload: { approved: boolean, auditRemark?: string }) {
  if (!auditTarget.value)
    return
  submitting.value = true
  try {
    await auditTherapist(auditTarget.value.id, payload)
    ElMessage.success(payload.approved ? '已通过审核' : '已驳回')
    auditVisible.value = false
    loadList()
  }
  finally {
    submitting.value = false
  }
}

/* ---------- 招募技师弹窗 ---------- */
const hireVisible = ref(false)

function openHire() {
  hireVisible.value = true
}

async function submitHire(payload: { name: string, mobile: string }) {
  submitting.value = true
  try {
    await hireTherapist(payload)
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
    <!-- 页头（原型 m-technician：标题 + 技师统计 + 导出/新增技师） -->
    <PageHead title="技师管理">
      {{ loadError ? '技师列表加载失败，请重试' : `共 ${list.length} 位技师 · 在线 ${onlineCount} 人 · 待审核 ${pendingCount} 人` }}
      <template #actions>
        <button class="btn btn--sm" type="button" disabled title="报表导出在后续版本接入">
          <AppIcon name="i-download" :size="14" />
          导出
        </button>
        <button class="btn btn--primary btn--sm" type="button" @click="openHire">
          <AppIcon name="i-28" :size="14" />
          新增技师
        </button>
      </template>
    </PageHead>

    <!-- 筛选条：共享外壳 + 原型同款搜索框与 chips -->
    <div class="filter-bar">
      <label class="filters__search">
        <AppIcon name="i-search" :size="14" />
        <input v-model="keyword" type="text" placeholder="搜索技师姓名 / 手机号">
      </label>
      <div class="chips">
        <button
          v-for="chip in STATUS_CHIPS"
          :key="chip.value"
          class="chip"
          :class="{ 'is-on': statusFilter === chip.value }"
          type="button"
          :aria-pressed="statusFilter === chip.value"
          @click="statusFilter = chip.value"
        >
          {{ chip.label }}
        </button>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :span="14">
        <div class="panel table-wrap">
          <LoadError
            v-if="loadError"
            message="技师列表加载失败，请检查网络后重试。"
            retry-label="重新加载技师列表"
            :loading="loading"
            @retry="loadList"
          />
          <TherapistTable
            v-else
            :list="filteredList"
            :loading="loading"
            :selected-id="selectedId"
            @row-click="onRowClick"
            @detail="onRowClick"
            @audit="openAudit"
            @fire="handleFire"
          />
        </div>
      </el-col>

      <el-col v-if="selectedId" :span="10">
        <LoadError
          v-if="detailError"
          message="技师详情加载失败，请检查网络后重试。"
          retry-label="重新加载技师详情"
          :loading="detailLoading"
          @retry="retryDetail"
        />
        <TherapistDetailCard
          v-else
          :detail="detail"
          :loading="detailLoading"
          @audit="openAudit"
          @fire="handleFire"
        />
      </el-col>
    </el-row>

    <TherapistAuditDialog
      v-model:model-value="auditVisible"
      :submitting="submitting"
      :target="auditTarget"
      @submit="submitAudit"
    />

    <TherapistHireDialog
      v-model:model-value="hireVisible"
      :submitting="submitting"
      @submit="submitHire"
    />
  </div>
</template>

<style scoped>
.filter-bar {
  padding-block: var(--space-2xs);
}
</style>
