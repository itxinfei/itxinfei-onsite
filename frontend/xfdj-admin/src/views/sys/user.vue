<script setup lang="ts">
defineOptions({ name: 'SysUser' })
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getSysUserList, createSysUser, getSysRoleList } from '@/api/admin'
import type { ISysUserListResp, ISysRoleListResp } from '@/api/admin'
import { formatTime, USER_STATUS_MAP } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const list = ref<ISysUserListResp[]>([])
const total = ref(0)
const roles = ref<ISysRoleListResp[]>([])

const query = reactive({
  keyword: '',
  status: undefined as number | undefined,
  page: 1,
  pageSize: 20,
})

async function loadData() {
  loading.value = true
  try {
    const resp = await getSysUserList(query)
    list.value = resp.list
    total.value = Number(resp.total)
  }
  finally {
    loading.value = false
  }
}

async function loadRoles() {
  roles.value = await getSysRoleList()
}

// ---- 创建弹窗 ----
const createVisible = ref(false)
const createLoading = ref(false)
const form = reactive({
  username: '',
  password: '',
  realName: '',
  mobile: '',
  email: '',
  roleIds: [] as string[],
  status: 1,
})

function openCreate() {
  form.username = ''
  form.password = ''
  form.realName = ''
  form.mobile = ''
  form.email = ''
  form.roleIds = []
  form.status = 1
  createVisible.value = true
}

async function submitCreate() {
  if (!form.username.trim() || !form.password.trim()) {
    ElMessage.warning('账号和密码不能为空')
    return
  }
  createLoading.value = true
  try {
    await createSysUser({
      username: form.username,
      password: form.password,
      realName: form.realName,
      mobile: form.mobile,
      email: form.email,
      roleIds: form.roleIds,
      status: form.status,
    })
    ElMessage.success('创建成功')
    createVisible.value = false
    loadData()
  }
  finally {
    createLoading.value = false
  }
}

onMounted(() => {
  loadData()
  loadRoles()
})
</script>

<template>
  <PageHead title="运营账号">
    后台账号创建 · 状态与角色分配
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never" class="filter-bar">
      <el-form inline @submit.prevent="() => { query.page = 1; loadData() }">
        <el-form-item label="关键词">
          <el-input
            v-model="query.keyword"
            placeholder="账号 / 姓名 / 手机号"
            clearable
            style="width: 220px"
            @keyup.enter="() => { query.page = 1; loadData() }"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="() => { query.page = 1; loadData() }">
            查询
          </el-button>
          <el-button type="success" @click="openCreate">
            新建账号
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="username" label="账号" width="140" />
        <el-table-column prop="realName" label="姓名" width="120">
          <template #default="{ row }">
            {{ row.realName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="mobile" label="手机号" width="130">
          <template #default="{ row }">
            {{ row.mobile || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.email || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="roles" label="角色" min-width="160">
          <template #default="{ row }">
            <el-tag v-for="r in row.roles" :key="r" size="small" class="role-tag">
              {{ r }}
            </el-tag>
            <span v-if="!row.roles?.length">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ USER_STATUS_MAP[row.status] ?? row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginAt" label="最后登录" width="170">
          <template #default="{ row }">
            {{ formatTime(row.lastLoginAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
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

    <!-- 创建弹窗 -->
    <el-dialog v-model="createVisible" title="新建运营账号" width="520px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="账号" required>
          <el-input v-model="form.username" placeholder="登录账号" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="form.password" type="password" show-password placeholder="初始密码" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.mobile" placeholder="手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="邮箱" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleIds" multiple placeholder="选择角色" style="width: 100%">
            <el-option
              v-for="r in roles"
              :key="r.id"
              :label="r.roleName"
              :value="r.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="正常" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="createLoading" @click="submitCreate">
          确认创建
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

.role-tag {
  margin-right: 4px;
}

.page-bar {
  margin-top: 12px;
  justify-content: flex-end;
}
</style>