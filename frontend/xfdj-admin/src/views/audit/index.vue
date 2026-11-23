<script setup lang="ts">
defineOptions({ name: 'AuditIndex' })
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getMerchantAuditQueue,
  auditMerchant,
  getTherapistAuditQueue,
  auditTherapist,
} from '@/api/admin'
import type { IAdminMerchantAuditResp, IAdminTherapistAuditResp } from '@/api/admin'
import { formatTime, enumLabel } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const MERCHANT_TYPE_MAP: Record<number, string> = { 1: '个体', 2: '企业' }
const THERAPIST_LEVEL_MAP: Record<number, string> = { 1: '新人', 2: '资深', 3: '专家', 4: '金牌' }
const GENDER_MAP: Record<number, string> = { 0: '未知', 1: '男', 2: '女' }

const activeTab = ref<'merchant' | 'therapist'>('merchant')
const loading = ref(false)
const merchantList = ref<IAdminMerchantAuditResp[]>([])
const therapistList = ref<IAdminTherapistAuditResp[]>([])
const merchantTotal = ref(0)
const therapistTotal = ref(0)

const query = reactive({ page: 1, pageSize: 20 })

async function loadMerchants() {
  loading.value = true
  try {
    const resp = await getMerchantAuditQueue(query)
    merchantList.value = resp.list
    merchantTotal.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

async function loadTherapists() {
  loading.value = true
  try {
    const resp = await getTherapistAuditQueue(query)
    therapistList.value = resp.list
    therapistTotal.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

function loadData() {
  if (activeTab.value === 'merchant') loadMerchants()
  else loadTherapists()
}

function onTabChange() {
  query.page = 1
  loadData()
}

// ---- 审核弹窗 ----
const auditVisible = ref(false)
const auditSubmitting = ref(false)
const auditTarget = ref<IAdminMerchantAuditResp | IAdminTherapistAuditResp | null>(null)
const auditForm = reactive({ approved: true, auditRemark: '' })

function openAudit(row: IAdminMerchantAuditResp | IAdminTherapistAuditResp) {
  auditTarget.value = row
  auditForm.approved = true
  auditForm.auditRemark = ''
  auditVisible.value = true
}

async function submitAudit() {
  if (!auditTarget.value) return
  if (!auditForm.approved && !auditForm.auditRemark.trim()) {
    ElMessage.warning('驳回时请填写审核备注')
    return
  }
  auditSubmitting.value = true
  try {
    if (activeTab.value === 'merchant') {
      await auditMerchant((auditTarget.value as IAdminMerchantAuditResp).id, {
        approved: auditForm.approved,
        auditRemark: auditForm.auditRemark,
      })
    }
    else {
      await auditTherapist((auditTarget.value as IAdminTherapistAuditResp).id, {
        approved: auditForm.approved,
        auditRemark: auditForm.auditRemark,
      })
    }
    ElMessage.success(auditForm.approved ? '审核通过' : '已驳回')
    auditVisible.value = false
    loadData()
  }
  finally {
    auditSubmitting.value = false
  }
}

onMounted(loadMerchants)
</script>

<template>
  <PageHead title="商户审核">
    商户入驻审核队列 · 资质校验与审批
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never">
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <!-- 商户审核队列 -->
        <el-tab-pane label="商户入驻审核" name="merchant">
          <el-table v-loading="loading" :data="merchantList" stripe>
            <el-table-column prop="merchantName" label="商户名称" min-width="160" />
            <el-table-column prop="merchantType" label="类型" width="80">
              <template #default="{ row }">
                {{ enumLabel(MERCHANT_TYPE_MAP, row.merchantType) }}
              </template>
            </el-table-column>
            <el-table-column prop="contactName" label="联系人" width="110">
              <template #default="{ row }">{{ row.contactName || '-' }}</template>
            </el-table-column>
            <el-table-column prop="mobile" label="联系电话" width="130" />
            <el-table-column prop="cityId" label="城市ID" width="90" />
            <el-table-column prop="pendingQualificationCount" label="待审资质" width="100">
              <template #default="{ row }">
                <el-tag :type="row.pendingQualificationCount > 0 ? 'warning' : 'info'" size="small">
                  {{ row.pendingQualificationCount }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="注册时间" width="170">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openAudit(row)">审核</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="query.page"
            v-model:page-size="query.pageSize"
            :total="merchantTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            class="page-bar"
            @size-change="loadMerchants"
            @current-change="loadMerchants"
          />
        </el-tab-pane>

        <!-- 技师审核队列 -->
        <el-tab-pane label="技师入驻审核" name="therapist">
          <el-table v-loading="loading" :data="therapistList" stripe>
            <el-table-column prop="name" label="技师姓名" width="120" />
            <el-table-column prop="gender" label="性别" width="70">
              <template #default="{ row }">{{ enumLabel(GENDER_MAP, row.gender) }}</template>
            </el-table-column>
            <el-table-column prop="mobile" label="联系电话" width="130">
              <template #default="{ row }">{{ row.mobile || '-' }}</template>
            </el-table-column>
            <el-table-column prop="level" label="等级" width="80">
              <template #default="{ row }">{{ enumLabel(THERAPIST_LEVEL_MAP, row.level) }}</template>
            </el-table-column>
            <el-table-column prop="merchantId" label="所属商户" width="100">
              <template #default="{ row }">{{ row.merchantId ?? '个体' }}</template>
            </el-table-column>
            <el-table-column prop="pendingQualificationCount" label="待审资质" width="100">
              <template #default="{ row }">
                <el-tag :type="row.pendingQualificationCount > 0 ? 'warning' : 'info'" size="small">
                  {{ row.pendingQualificationCount }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="注册时间" width="170">
              <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openAudit(row)">审核</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="query.page"
            v-model:page-size="query.pageSize"
            :total="therapistTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            class="page-bar"
            @size-change="loadTherapists"
            @current-change="loadTherapists"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" title="入驻审核" width="480px">
      <div v-if="auditTarget">
        <p class="audit-tip">
          审核对象：{{ 'merchantName' in auditTarget ? auditTarget.merchantName : auditTarget.name }}
        </p>
        <el-form label-width="80px">
          <el-form-item label="审核结论">
            <el-radio-group v-model="auditForm.approved">
              <el-radio :value="true">通过</el-radio>
              <el-radio :value="false">驳回</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="审核备注">
            <el-input
              v-model="auditForm.auditRemark"
              type="textarea"
              :rows="3"
              maxlength="200"
              show-word-limit
              :placeholder="auditForm.approved ? '可选' : '驳回原因（必填）'"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="primary" :loading="auditSubmitting" @click="submitAudit">
          提交审核
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-bar {
  margin-top: 12px;
  justify-content: flex-end;
}

.audit-tip {
  margin: 0 0 var(--space-md);
  color: var(--el-text-color-regular);
  font-size: var(--text-md);
}
</style>
