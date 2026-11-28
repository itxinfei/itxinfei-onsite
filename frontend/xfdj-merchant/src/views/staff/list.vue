<script setup lang="ts">
defineOptions({ name: 'StaffListPage' })

import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { createStaff, deleteStaff, getStaffList, updateStaff } from '@/api/merchant'
import type { IStaffResp } from '@/api/merchant'
import PageHead from '@/components/page-head.vue'
import { asArray, enumLabel, formatTime, STAFF_ROLE_MAP } from '@/utils/format'

const loading = ref(false)
const loadError = ref(false)
const list = ref<IStaffResp[]>([])

async function loadList() {
  loading.value = true
  loadError.value = false
  try {
    list.value = asArray(await getStaffList())
  }
  catch (error) {
    console.error('加载子账号失败', error)
    list.value = []
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

function roleTagType(role: number) {
  if (role === 1)
    return 'danger'
  if (role === 3)
    return 'warning'
  return 'primary'
}

/* ---------- 新增/编辑弹窗 ---------- */
const dialogVisible = ref(false)
const submitting = ref(false)
const dialogTitle = ref('新增子账号')
const editingId = ref<string | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({
  name: '',
  mobile: '',
  role: 2,
  password: '',
  status: 1,
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  mobile: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
}

function resetForm() {
  form.name = ''
  form.mobile = ''
  form.role = 2
  form.password = ''
  form.status = 1
}

function openCreate() {
  editingId.value = null
  dialogTitle.value = '新增子账号'
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: IStaffResp) {
  editingId.value = row.id
  dialogTitle.value = '编辑子账号'
  form.name = row.name
  form.mobile = row.mobile.includes('*') ? '' : row.mobile
  form.role = row.role
  form.password = ''
  form.status = row.status
  dialogVisible.value = true
}

async function submitForm() {
  try {
    await formRef.value?.validate()
  }
  catch {
    return
  }

  if (!editingId.value && !form.password) {
    ElMessage.warning('新增子账号必须设置密码')
    return
  }

  const payload = {
    name: form.name,
    mobile: form.mobile,
    role: form.role,
    password: form.password || undefined,
    status: form.status,
  }

  submitting.value = true
  try {
    if (editingId.value) {
      await updateStaff(editingId.value, payload)
      ElMessage.success('子账号已更新')
    }
    else {
      await createStaff(payload)
      ElMessage.success('子账号已创建')
    }
    dialogVisible.value = false
    loadList()
  }
  finally {
    submitting.value = false
  }
}

/* ---------- 启用/禁用 ---------- */
async function toggleStatus(row: IStaffResp) {
  if (row.mobile.includes('*')) {
    openEdit(row)
    ElMessage.info('列表手机号已脱敏，请补全完整手机号后保存')
    return
  }
  const next = row.status === 1 ? 0 : 1
  const action = next === 1 ? '启用' : '禁用'
  await ElMessageBox.confirm(`确认${action}子账号「${row.name}」？`, action, { type: 'warning' })
  await updateStaff(row.id, {
    name: row.name,
    mobile: row.mobile,
    role: row.role,
    status: next,
  })
  ElMessage.success(`已${action}`)
  loadList()
}

/* ---------- 删除 ---------- */
async function handleDelete(row: IStaffResp) {
  await ElMessageBox.confirm(
    `确认删除子账号「${row.name}」？删除后该账号无法登录。`,
    '删除子账号',
    { type: 'error', confirmButtonText: '确认删除', cancelButtonText: '取消' },
  )
  await deleteStaff(row.id)
  ElMessage.success('已删除')
  loadList()
}

onMounted(loadList)
</script>

<template>
  <div>
    <!-- 页头统一走 PageHead（39 §3.1）；原先这里是「子账号管理 + 新增」的工具栏卡片，
         与页头标题重复，且 el-card 撞上共享 .filter-bar 的 display:flex 会塌成内容宽 -->
    <PageHead title="子账号">
      管理后台子账号、角色与登录状态
      <template #actions>
        <button class="btn btn--primary btn--sm" type="button" @click="openCreate">
          新增子账号
        </button>
      </template>
    </PageHead>

    <el-alert
      v-if="loadError"
      class="list-error"
      title="子账号加载失败，请检查网络后重试"
      type="error"
      show-icon
      :closable="false"
    >
      <el-button link type="primary" @click="loadList">重新加载</el-button>
    </el-alert>

    <!-- 列表 -->
    <el-card shadow="never" class="list-card">
      <el-table v-loading="loading" :data="list" stripe :empty-text="loadError ? '子账号加载失败' : '暂无子账号'">
        <el-table-column prop="name" label="姓名" min-width="100" />
        <el-table-column prop="mobile" label="手机号" min-width="130" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="roleTagType(row.role)" size="small">
              {{ enumLabel(STAFF_ROLE_MAP, row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最近登录" width="170">
          <template #default="{ row }">
            {{ row.lastLoginAt ? formatTime(row.lastLoginAt) : '从未登录' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">
              编辑
            </el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="460px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="子账号姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="mobile">
          <el-input v-model="form.mobile" placeholder="登录手机号" maxlength="11" />
          <div v-if="editingId" class="form-tip">列表手机号已脱敏，请填写完整手机号后保存</div>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" style="width: 100%">
            <el-option
              v-for="(label, val) in STAFF_ROLE_MAP"
              :key="val"
              :label="label"
              :value="Number(val)"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            :placeholder="editingId ? '留空则不修改密码' : '请设置登录密码'"
          />
        </el-form-item>
        <el-form-item v-if="editingId" label="状态">
          <el-switch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            active-text="正常"
            inactive-text="禁用"
          />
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

.list-error {
  margin-top: var(--space-md);
}

.form-tip {
  color: var(--color-muted);
  font-size: var(--text-xs);
  line-height: var(--leading-normal);
}
</style>