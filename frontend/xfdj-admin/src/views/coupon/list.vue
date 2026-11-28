<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getCouponTemplates, createCouponTemplate, updateCouponTemplate } from '@/api/admin'
import type { ICouponTemplateResp, ICouponTemplateReq } from '@/api/admin'
import { fenToYuan, yuanToFen, formatTime } from '@/utils/format'
import CrudPage from '@/components/crud-page.vue'
import PageHead from '@/components/page-head.vue'

defineOptions({ name: 'CouponList' })

const loading = ref(false)
const list = ref<ICouponTemplateResp[]>([])
const total = ref(0)

const query = reactive({
  status: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getCouponTemplates(query)
    list.value = resp.list
    total.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

// ---- 创建/编辑弹窗 ----
const dialogVisible = ref(false)
const dialogTitle = ref('创建优惠券模板')
const editingId = ref<string | null>(null)
const submitLoading = ref(false)

const COUPON_TYPE_MAP: Record<number, string> = { 1: '满减券', 2: '折扣券', 3: '代金券' }
const SCOPE_TYPE_MAP: Record<number, string> = { 1: '全场通用', 2: '指定项目', 3: '指定商户' }
const SPONSOR_TYPE_MAP: Record<number, string> = { 1: '平台', 2: '商户' }

const form = reactive({
  name: '',
  type: 1,
  valueYuan: '',
  minAmountYuan: '',
  scopeType: 1,
  scopeId: '',
  totalCount: 100,
  perUserLimit: 1,
  validDays: 30,
  validFrom: '',
  validUntil: '',
  sponsorType: 1,
  status: 1,
})

function resetForm() {
  form.name = ''
  form.type = 1
  form.valueYuan = ''
  form.minAmountYuan = ''
  form.scopeType = 1
  form.scopeId = ''
  form.totalCount = 100
  form.perUserLimit = 1
  form.validDays = 30
  form.validFrom = ''
  form.validUntil = ''
  form.sponsorType = 1
  form.status = 1
}

function openCreate() {
  editingId.value = null
  dialogTitle.value = '创建优惠券模板'
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: ICouponTemplateResp) {
  editingId.value = row.id
  dialogTitle.value = '编辑优惠券模板'
  form.name = row.name
  form.type = row.type
  form.valueYuan = row.type === 2 ? String(row.value) : fenToYuan(row.value)
  form.minAmountYuan = fenToYuan(row.minAmount)
  form.scopeType = row.scopeType
  form.scopeId = row.scopeId || ''
  form.totalCount = row.totalCount
  form.perUserLimit = row.perUserLimit
  form.validDays = row.validDays
  form.validFrom = row.validFrom || ''
  form.validUntil = row.validUntil || ''
  form.sponsorType = row.sponsorType
  form.status = row.status
  dialogVisible.value = true
}

function buildReq(): ICouponTemplateReq {
  return {
    name: form.name,
    type: form.type,
    value: form.type === 2 ? Number(form.valueYuan) : yuanToFen(form.valueYuan),
    minAmount: yuanToFen(form.minAmountYuan),
    scopeType: form.scopeType,
    scopeId: form.scopeType === 1 ? undefined : form.scopeId || undefined,
    totalCount: form.totalCount,
    perUserLimit: form.perUserLimit,
    validDays: form.validDays,
    validFrom: form.validFrom || undefined,
    validUntil: form.validUntil || undefined,
    sponsorType: form.sponsorType,
    status: form.status,
  }
}

async function handleSubmit() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写券名称')
    return
  }
  submitLoading.value = true
  try {
    if (editingId.value) {
      await updateCouponTemplate(editingId.value, buildReq())
      ElMessage.success('修改成功')
    }
    else {
      await createCouponTemplate(buildReq())
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  }
  finally {
    submitLoading.value = false
  }
}

function onPageChange(p: number) {
  query.page = p
  loadData()
}

function onPageSizeChange(size: number) {
  query.pageSize = size
  loadData()
}

onMounted(loadData)
</script>

<template>
  <PageHead title="优惠券模板">
    满减 / 折扣 / 立减 / 免单四类券模板
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <CrudPage
      :page="query.page"
      :page-size="query.pageSize"
      :total="total"
      @update:page="onPageChange"
      @update:page-size="onPageSizeChange"
    >
      <template #filter>
        <el-form inline @submit.prevent="() => { query.page = 1; loadData() }">
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="() => { query.page = 1; loadData() }">
            查询
          </el-button>
          <el-button type="success" @click="openCreate">
            新建模板
          </el-button>
        </el-form-item>
      </el-form>
      </template>

      <template #table>
        <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="name" label="券名称" min-width="160" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="90">
          <template #default="{ row }">
            {{ COUPON_TYPE_MAP[row.type] ?? row.type }}
          </template>
        </el-table-column>
        <el-table-column prop="value" label="面额/折扣" width="100" align="right">
          <template #default="{ row }">
            {{ row.type === 2 ? row.value : `¥${fenToYuan(row.value)}` }}
          </template>
        </el-table-column>
        <el-table-column prop="minAmount" label="门槛" width="100" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.minAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="scopeType" label="适用范围" width="100">
          <template #default="{ row }">
            {{ SCOPE_TYPE_MAP[row.scopeType] ?? row.scopeType }}
          </template>
        </el-table-column>
        <el-table-column prop="sponsorType" label="出资方" width="80">
          <template #default="{ row }">
            {{ SPONSOR_TYPE_MAP[row.sponsorType] ?? row.sponsorType }}
          </template>
        </el-table-column>
        <el-table-column label="领取/总量" width="100" align="right">
          <template #default="{ row }">
            {{ row.claimedCount }} / {{ row.totalCount }}
          </template>
        </el-table-column>
        <el-table-column prop="perUserLimit" label="每人限领" width="90" align="right" />
        <el-table-column prop="validDays" label="有效期(天)" width="100" align="right" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">
              编辑
            </el-button>
          </template>
        </el-table-column>
        </el-table>
      </template>
    </CrudPage>

    <!-- 创建/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="券名称" required>
          <el-input v-model="form.name" placeholder="如：新客立减20元" />
        </el-form-item>
        <el-form-item label="券类型">
          <el-radio-group v-model="form.type">
            <el-radio :value="1">
              满减券
            </el-radio>
            <el-radio :value="2">
              折扣券
            </el-radio>
            <el-radio :value="3">
              代金券
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="form.type === 2 ? '折扣(％)' : '面额(元)'" required>
          <el-input v-model="form.valueYuan" :placeholder="form.type === 2 ? '如 85 表示85折' : '如 20.00'" />
        </el-form-item>
        <el-form-item label="使用门槛(元)">
          <el-input v-model="form.minAmountYuan" placeholder="如 100.00，0 表示无门槛" />
        </el-form-item>
        <el-form-item label="适用范围">
          <el-radio-group v-model="form.scopeType">
            <el-radio :value="1">
              全场通用
            </el-radio>
            <el-radio :value="2">
              指定项目
            </el-radio>
            <el-radio :value="3">
              指定商户
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.scopeType !== 1" label="范围ID">
          <el-input v-model="form.scopeId" placeholder="项目ID / 商户ID" />
        </el-form-item>
        <el-form-item label="发放总量">
          <el-input-number v-model="form.totalCount" :min="1" :max="999999" />
        </el-form-item>
        <el-form-item label="每人限领">
          <el-input-number v-model="form.perUserLimit" :min="1" :max="99" />
        </el-form-item>
        <el-form-item label="有效期(天)">
          <el-input-number v-model="form.validDays" :min="1" :max="365" />
        </el-form-item>
        <el-form-item label="出资方">
          <el-radio-group v-model="form.sponsorType">
            <el-radio :value="1">
              平台
            </el-radio>
            <el-radio :value="2">
              商户
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" />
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
/* 筛选栏 / 表格卡 / 分页样式已收敛到 components/crud-page.vue */
</style>