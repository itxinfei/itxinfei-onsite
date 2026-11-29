<script setup lang="ts">
defineOptions({ name: 'ServiceListPage' })

import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  createMerchantService,
  deleteMerchantService,
  getMerchantServiceList,
  updateMerchantService,
} from '@/api/merchant'
import type { IMerchantServiceResp } from '@/api/merchant'
import LoadError from '@/components/load-error.vue'
import PageHead from '@/components/page-head.vue'
import { asArray, enumLabel, fenToYuan, formatTime, SERVICE_STATUS_MAP, TRAVEL_FEE_TYPE_MAP, yuanToFen } from '@/utils/format'

const loading = ref(false)
const loadError = ref(false)
const list = ref<IMerchantServiceResp[]>([])
let listRequestSeq = 0

async function loadList() {
  const seq = ++listRequestSeq
  loading.value = true
  loadError.value = false
  list.value = []
  try {
    const data = asArray<IMerchantServiceResp>(await getMerchantServiceList())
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

function statusTagType(status: number) {
  if (status === 1)
    return 'success'
  if (status === 0)
    return 'info'
  return 'warning'
}

/* ---------- 新增/编辑弹窗 ---------- */
const dialogVisible = ref(false)
const submitting = ref(false)
const dialogTitle = ref('新增服务')
const editingId = ref<string | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({
  categoryId: 1,
  cityId: 1,
  name: '',
  description: '',
  coverImage: '',
  durationMin: 60,
  price: '0',
  originalPrice: '',
  travelFeeType: 0,
  travelFeeRule: '',
  tagsInput: '',
})

function validatePrice(_rule: unknown, value: string, callback: (error?: Error) => void) {
  const text = String(value ?? '').trim()
  const amount = Number(text)
  if (!text) {
    callback()
    return
  }
  if (!/^(?:0|[1-9]\d*)(?:\.\d{1,2})?$/.test(text)
    || !Number.isFinite(amount)
    || amount <= 0
    || !Number.isSafeInteger(Math.round(amount * 100))) {
    callback(new Error('请输入大于 0 且最多两位小数的有效金额'))
    return
  }
  callback()
}

const rules: FormRules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入服务名称', trigger: 'blur' }],
  durationMin: [{ required: true, message: '请输入时长', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }, { validator: validatePrice, trigger: 'blur' }],
  originalPrice: [{ validator: validatePrice, trigger: 'blur' }],
}

function resetForm() {
  form.categoryId = 1
  form.cityId = 1
  form.name = ''
  form.description = ''
  form.coverImage = ''
  form.durationMin = 60
  form.price = '0'
  form.originalPrice = ''
  form.travelFeeType = 0
  form.travelFeeRule = ''
  form.tagsInput = ''
}

function openCreate() {
  editingId.value = null
  dialogTitle.value = '新增服务'
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: IMerchantServiceResp) {
  editingId.value = row.id
  dialogTitle.value = '编辑服务'
  form.categoryId = row.categoryId
  form.cityId = row.cityId
  form.name = row.name
  form.description = row.description
  form.coverImage = row.coverImage
  form.durationMin = row.durationMin
  form.price = fenToYuan(row.price)
  form.originalPrice = row.originalPrice ? fenToYuan(row.originalPrice) : ''
  form.travelFeeType = row.travelFeeType
  form.travelFeeRule = row.travelFeeRule
  form.tagsInput = (row.tags || []).join('，')
  dialogVisible.value = true
}

function parseTags(input: string): string[] {
  return input.split(/[,，]/).map(t => t.trim()).filter(Boolean)
}

async function submitForm() {
  if (submitting.value)
    return
  try {
    await formRef.value?.validate()
  }
  catch {
    return
  }
  const tags = parseTags(form.tagsInput)
  const priceFen = yuanToFen(form.price)
  const originalPriceFen = form.originalPrice ? yuanToFen(form.originalPrice) : undefined

  submitting.value = true
  try {
    if (editingId.value) {
      await updateMerchantService(editingId.value, {
        categoryId: form.categoryId,
        cityId: form.cityId,
        name: form.name,
        description: form.description || undefined,
        coverImage: form.coverImage || undefined,
        durationMin: form.durationMin,
        price: priceFen,
        originalPrice: originalPriceFen,
        travelFeeType: form.travelFeeType,
        travelFeeRule: form.travelFeeRule || undefined,
        tags: tags.length ? tags : undefined,
      })
      ElMessage.success('服务已更新')
    }
    else {
      await createMerchantService({
        categoryId: form.categoryId,
        cityId: form.cityId,
        name: form.name,
        description: form.description || undefined,
        coverImage: form.coverImage || undefined,
        durationMin: form.durationMin,
        price: priceFen,
        originalPrice: originalPriceFen,
        travelFeeType: form.travelFeeType,
        travelFeeRule: form.travelFeeRule || undefined,
        tags: tags.length ? tags : undefined,
      })
      ElMessage.success('服务已创建')
    }
    dialogVisible.value = false
    loadList()
  }
  finally {
    submitting.value = false
  }
}

/* ---------- 上下架 ---------- */
async function toggleStatus(row: IMerchantServiceResp) {
  const next = row.status === 1 ? 2 : 1
  const action = next === 1 ? '上架' : '下架'
  await ElMessageBox.confirm(`确认${action}服务「${row.name}」？`, action, { type: 'warning' })
  await updateMerchantService(row.id, { status: next })
  ElMessage.success(`已${action}`)
  loadList()
}

/* ---------- 删除 ---------- */
async function handleDelete(row: IMerchantServiceResp) {
  await ElMessageBox.confirm(
    `确认删除服务「${row.name}」？删除后不可恢复。`,
    '删除服务',
    { type: 'error', confirmButtonText: '确认删除', cancelButtonText: '取消' },
  )
  await deleteMerchantService(row.id)
  ElMessage.success('已删除')
  loadList()
}

onMounted(loadList)
</script>

<template>
  <div>
    <!-- 页头统一走 PageHead（39 §3.1）；原先这里是「服务项目 + 新增服务」的工具栏卡片，
         与页头标题重复，且 el-card 撞上共享 .filter-bar 的 display:flex 会塌成内容宽 -->
    <PageHead title="服务项目">
      管理门店在售服务、价格与出行费规则
      <template #actions>
        <button class="btn btn--primary btn--sm" type="button" @click="openCreate">
          新增服务
        </button>
      </template>
    </PageHead>

    <!-- 列表 -->
    <el-card shadow="never" class="list-card">
      <LoadError
        v-if="loadError"
        message="服务项目加载失败，请检查网络后重试。"
        retry-label="重新加载服务项目"
        :loading="loading"
        @retry="loadList"
      />
      <el-table v-else v-loading="loading" :data="list" stripe>
        <el-table-column label="封面" width="64">
          <template #default="{ row }">
            <el-image
              v-if="row.coverImage"
              :src="row.coverImage"
              :preview-src-list="[row.coverImage]"
              fit="cover"
              class="cover-img"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="服务名称" min-width="120" />
        <el-table-column label="价格" width="90" align="right">
          <template #default="{ row }">
            ¥{{ fenToYuan(row.price) }}
          </template>
        </el-table-column>
        <el-table-column prop="durationMin" label="时长(分)" width="80" align="right" />
        <el-table-column label="出行费" width="80">
          <template #default="{ row }">
            {{ enumLabel(TRAVEL_FEE_TYPE_MAP, row.travelFeeType) }}
          </template>
        </el-table-column>
        <el-table-column label="标签" min-width="110">
          <template #default="{ row }">
            <el-tag v-for="tag in (row.tags || [])" :key="tag" size="small" class="tag-item">
              {{ tag }}
            </el-tag>
            <span v-if="!row.tags?.length">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="72">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">
              {{ enumLabel(SERVICE_STATUS_MAP, row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.updatedAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="164">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">
              编辑
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="toggleStatus(row)"
            >
              下架
            </el-button>
            <el-button
              v-else-if="row.status === 2"
              type="success"
              link
              @click="toggleStatus(row)"
            >
              上架
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="分类 ID" prop="categoryId">
          <el-input-number v-model="form.categoryId" :min="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="城市 ID">
          <el-input-number v-model="form.cityId" :min="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="服务名称" prop="name">
          <el-input v-model="form.name" placeholder="如：中式推拿 60 分钟" />
        </el-form-item>
        <el-form-item label="服务描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="服务详细介绍" />
        </el-form-item>
        <el-form-item label="封面图 URL">
          <el-input v-model="form.coverImage" placeholder="图片地址" />
        </el-form-item>
        <el-form-item label="时长(分)" prop="durationMin">
          <el-input-number v-model="form.durationMin" :min="15" :step="15" controls-position="right" />
        </el-form-item>
        <el-form-item label="价格(元)" prop="price">
          <el-input v-model="form.price" placeholder="如 128.00" />
        </el-form-item>
        <el-form-item label="原价(元)">
          <el-input v-model="form.originalPrice" placeholder="选填，如 168.00" />
        </el-form-item>
        <el-form-item label="出行费类型">
          <el-select v-model="form.travelFeeType" style="width: 100%">
            <el-option
              v-for="(label, val) in TRAVEL_FEE_TYPE_MAP"
              :key="val"
              :label="label"
              :value="Number(val)"
            />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.travelFeeType !== 0" label="出行费规则">
          <el-input v-model="form.travelFeeRule" placeholder="如：3元/公里 或 固定20元" />
        </el-form-item>
        <el-form-item label="标签">
          <el-input v-model="form.tagsInput" placeholder="多个标签用逗号分隔，如：中式,养生,解乏" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="submitting" :disabled="submitting" @click="submitForm">
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.list-card {
  margin-top: var(--space-md);
}

.cover-img {
  width: 48px;
  height: 48px;
  border-radius: 4px;
}

.tag-item {
  margin-right: var(--space-2xs);
  margin-bottom: var(--space-tight);
}
</style>