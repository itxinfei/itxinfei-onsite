<script setup lang="ts">
defineOptions({ name: 'SysRole' })
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getSysRoleList, assignRolePermissions, getAdminPermissions } from '@/api/admin'
import type { ISysRoleListResp, IAdminPermissionResp } from '@/api/admin'
import { formatTime } from '@/utils/format'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const list = ref<ISysRoleListResp[]>([])
const permTree = ref<IAdminPermissionResp[]>([])

async function loadData() {
  loading.value = true
  try {
    list.value = await getSysRoleList()
  }
  finally {
    loading.value = false
  }
}

async function loadPermTree() {
  permTree.value = await getAdminPermissions()
}

// ---- 分配权限弹窗 ----
const dialogVisible = ref(false)
const submitLoading = ref(false)
const targetRole = ref<ISysRoleListResp | null>(null)
const checkedPermIds = ref<string[]>([])

const treeProps = {
  children: 'children',
  label: 'permName',
}

function openAssign(row: ISysRoleListResp) {
  targetRole.value = row
  checkedPermIds.value = [...row.permissionIds]
  dialogVisible.value = true
}

function handleCheckChange(_data: unknown, { checkedKeys }: { checkedKeys: (string | number)[] }) {
  checkedPermIds.value = checkedKeys.map(String)
}

async function submitAssign() {
  if (!targetRole.value)
    return
  submitLoading.value = true
  try {
    await assignRolePermissions(targetRole.value.id, checkedPermIds.value)
    ElMessage.success('权限分配成功')
    dialogVisible.value = false
    loadData()
  }
  finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadData()
  loadPermTree()
})
</script>

<template>
  <PageHead title="角色权限">
    7 角色 × 48 功能点权限矩阵 · 前后端双校验
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column prop="roleCode" label="角色编码" width="160" />
        <el-table-column prop="roleName" label="角色名称" width="160" />
        <el-table-column prop="isSystem" label="系统内置" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isSystem === 1 ? 'danger' : 'info'" size="small">
              {{ row.isSystem === 1 ? '内置' : '自定义' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="permissionIds" label="已绑权限数" width="110" align="right">
          <template #default="{ row }">
            {{ row.permissionIds?.length ?? 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openAssign(row)">
              分配权限
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 分配权限弹窗 -->
    <el-dialog v-model="dialogVisible" :title="`分配权限 - ${targetRole?.roleName ?? ''}`" width="560px">
      <el-alert
        title="全量覆盖语义：勾选的权限集即该角色的完整权限，保存时先清后插。空选＝清空权限。"
        type="warning"
        :closable="false"
        class="assign-alert"
      />
      <el-tree
        :data="permTree"
        :props="treeProps"
        node-key="id"
        show-checkbox
        default-expand-all
        :default-checked-keys="checkedPermIds"
        @check="handleCheckChange"
      />
      <el-empty v-if="permTree.length === 0" description="暂无权限数据" />
      <template #footer>
        <el-button @click="dialogVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitAssign">
          确认分配
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.assign-alert {
  margin-bottom: 16px;
}
</style>