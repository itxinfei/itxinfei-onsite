<script setup lang="ts">
defineOptions({ name: 'TicketDetail' })
import { computed, onMounted, reactive, ref } from 'vue'
import type { FormInstance, FormItemRule, FormRules } from 'element-plus'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getTicketDetail,
  acceptTicket,
  evidenceTicket,
  judgeTicket,
  executeTicket,
  closeTicket,
} from '@/api/admin'
import type { ITicketDetailResp } from '@/api/admin'
import { formatTime, yuanToFen, TICKET_STATUS_MAP, RESOLUTION_TYPE_MAP } from '@/utils/format'

const route = useRoute()
const ticketNo = route.params.ticketNo as string

const loading = ref(false)
const detail = ref<ITicketDetailResp | null>(null)

async function loadData() {
  loading.value = true
  try {
    detail.value = await getTicketDetail(ticketNo)
  }
  finally {
    loading.value = false
  }
}

const status = computed(() => detail.value?.status ?? -1)

// ---- 各操作 ----
async function handleAccept() {
  await ElMessageBox.confirm('确认受理该工单？（90→91）', '受理确认')
  await acceptTicket(ticketNo)
  ElMessage.success('受理成功')
  loadData()
}

async function handleEvidence() {
  await ElMessageBox.confirm('确认发起举证？（91→92，48h 举证期）', '举证确认')
  await evidenceTicket(ticketNo)
  ElMessage.success('已发起举证')
  loadData()
}

// ---- 裁决弹窗 ----
const judgeVisible = ref(false)
const judgeLoading = ref(false)
const judgeForm = reactive({
  resolutionType: 6,
  resolutionNote: '',
})

function openJudge() {
  judgeForm.resolutionType = 6
  judgeForm.resolutionNote = ''
  judgeVisible.value = true
}

async function submitJudge() {
  judgeLoading.value = true
  try {
    await judgeTicket(ticketNo, {
      resolutionType: judgeForm.resolutionType,
      resolutionNote: judgeForm.resolutionNote || undefined,
    })
    ElMessage.success('裁决成功')
    judgeVisible.value = false
    loadData()
  }
  finally {
    judgeLoading.value = false
  }
}

// ---- 执行弹窗 ----
const executeVisible = ref(false)
const executeLoading = ref(false)
const executeFormRef = ref<FormInstance>()
const executeForm = reactive({
  refundYuan: '',
  compensationYuan: '',
  executeNote: '',
})

const moneyRule: FormItemRule = {
  required: true,
  validator: (_rule, value: string, callback) => {
    const text = String(value ?? '').trim()
    if (!/^\d+(\.\d{1,2})?$/.test(text) || Number(text) <= 0 || Number(text) > 1_000_000) {
      callback(new Error('请输入大于 0 且不超过 1,000,000 元的金额，最多两位小数'))
      return
    }
    callback()
  },
  trigger: 'blur',
}

const executeRules = computed<FormRules>(() => ({
  refundYuan: detail.value?.resolutionType === 1 ? [moneyRule] : [],
  compensationYuan: detail.value?.resolutionType === 2 ? [moneyRule] : [],
  executeNote: [{ max: 1024, message: '执行备注不能超过 1024 个字符', trigger: 'blur' }],
}))

function openExecute() {
  executeForm.refundYuan = ''
  executeForm.compensationYuan = ''
  executeForm.executeNote = ''
  executeFormRef.value?.clearValidate()
  executeVisible.value = true
}

async function submitExecute() {
  if (!await executeFormRef.value?.validate().catch(() => false))
    return
  executeLoading.value = true
  try {
    await executeTicket(ticketNo, {
      refundAmount: executeForm.refundYuan ? yuanToFen(executeForm.refundYuan) : undefined,
      compensationAmount: executeForm.compensationYuan ? yuanToFen(executeForm.compensationYuan) : undefined,
      executeNote: executeForm.executeNote || undefined,
    })
    ElMessage.success('执行成功')
    executeVisible.value = false
    loadData()
  }
  finally {
    executeLoading.value = false
  }
}

async function handleClose() {
  await ElMessageBox.confirm('确认关闭该工单？（归档）', '关闭确认')
  await closeTicket(ticketNo)
  ElMessage.success('工单已关闭')
  loadData()
}

function statusTagType(s: number) {
  if (s === 95)
    return 'info'
  if (s === 94)
    return 'success'
  if (s === 90)
    return 'danger'
  return 'warning'
}

onMounted(loadData)
</script>

<template>
  <div v-loading="loading">
    <el-page-header content="工单详情" @back="$router.back()" />

    <el-card v-if="detail" shadow="never" class="section">
      <template #header>
        <el-tag :type="statusTagType(detail.status)">
          {{ detail.statusLabel || TICKET_STATUS_MAP[detail.status] }}
        </el-tag>
        <span class="ticket-title">{{ detail.title }}</span>
      </template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="工单号">
          {{ detail.ticketNo }}
        </el-descriptions-item>
        <el-descriptions-item label="工单类型">
          {{ detail.ticketTypeLabel }}
        </el-descriptions-item>
        <el-descriptions-item label="优先级">
          <el-tag :type="detail.priority === 0 ? 'danger' : 'warning'" size="small">
            {{ detail.priorityLabel }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="关联订单">
          {{ detail.orderNo || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="处理人ID">
          {{ detail.assignedAgentId || '未分配' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatTime(detail.createdAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="关闭时间">
          {{ formatTime(detail.closedAt) }}
        </el-descriptions-item>
        <el-descriptions-item v-if="detail.resolutionType" label="裁决结果" :span="2">
          {{ RESOLUTION_TYPE_MAP[detail.resolutionType] ?? detail.resolutionType }}
          <span v-if="detail.resolutionNote" class="resolution-note">
            （{{ detail.resolutionNote }}）
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="问题描述" :span="3">
          {{ detail.description }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 状态机操作 -->
      <div class="actions">
        <el-button v-if="status === 90" type="primary" @click="handleAccept">
          受理工单
        </el-button>
        <template v-if="status === 91">
          <el-button type="warning" @click="handleEvidence">
            发起举证
          </el-button>
          <el-button type="primary" @click="openJudge">
            裁决
          </el-button>
        </template>
        <el-button v-if="status === 92" type="primary" @click="openJudge">
          裁决
        </el-button>
        <template v-if="status === 93">
          <el-button
            v-if="detail.resolutionType === 1 || detail.resolutionType === 2"
            type="danger"
            @click="openExecute"
          >
            执行裁决
          </el-button>
          <el-button @click="handleClose">
            关闭工单
          </el-button>
        </template>
        <el-button v-if="status === 94" @click="handleClose">
          关闭工单
        </el-button>
      </div>
    </el-card>

    <!-- 裁决弹窗 -->
    <el-dialog v-model="judgeVisible" title="工单裁决" width="480px">
      <el-form label-position="top">
        <el-form-item label="裁决结果" required>
          <el-select v-model="judgeForm.resolutionType" style="width: 100%">
            <el-option
              v-for="(label, value) in RESOLUTION_TYPE_MAP"
              :key="value"
              :label="label"
              :value="Number(value)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="裁决备注">
          <el-input
            v-model="judgeForm.resolutionNote"
            type="textarea"
            :rows="3"
            placeholder="裁决说明（可选）"
          />
        </el-form-item>
      </el-form>
      <el-alert
        title="退款/赔付需在执行环节填写金额；道歉/解释/处罚/无需/撤诉可直接关闭。"
        type="info"
        :closable="false"
      />
      <template #footer>
        <el-button @click="judgeVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="judgeLoading" @click="submitJudge">
          确认裁决
        </el-button>
      </template>
    </el-dialog>

    <!-- 执行弹窗 -->
    <el-dialog v-model="executeVisible" title="执行裁决" width="480px">
      <el-form id="ticket-execute-form" ref="executeFormRef" :model="executeForm" :rules="executeRules" label-position="top" @submit.prevent="submitExecute">
        <el-form-item v-if="detail?.resolutionType === 1" label="退款金额（元）" prop="refundYuan" required>
          <el-input v-model="executeForm.refundYuan" type="text" inputmode="decimal" placeholder="如 100.00" maxlength="16" />
        </el-form-item>
        <el-form-item v-if="detail?.resolutionType === 2" label="赔付金额（元）" prop="compensationYuan" required>
          <el-input v-model="executeForm.compensationYuan" type="text" inputmode="decimal" placeholder="如 50.00" maxlength="16" />
        </el-form-item>
        <p class="amount-hint">金额必须大于 0，最多两位小数，且不超过 1,000,000 元。</p>
        <el-form-item label="执行备注" prop="executeNote">
          <el-input
            v-model="executeForm.executeNote"
            type="textarea"
            :rows="3"
            maxlength="1024"
            show-word-limit
            placeholder="执行说明（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="executeVisible = false">
          取消
        </el-button>
        <el-button type="danger" native-type="submit" form="ticket-execute-form" :loading="executeLoading">
          确认执行
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.amount-hint {
  margin: 0 0 var(--space-md);
  color: var(--el-text-color-secondary);
  font-size: var(--text-xs);
}

.section {
  margin-top: 12px;
}

.ticket-title {
  margin-left: 12px;
  font-weight: 600;
  font-size: 15px;
}

.actions {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.resolution-note {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
</style>