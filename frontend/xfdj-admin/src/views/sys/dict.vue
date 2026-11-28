<script setup lang="ts">
defineOptions({ name: 'SysDict' })
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getSysDictList, batchUpdateSysDict } from '@/api/admin'
import type { ISysDictResp, IDictItemReq } from '@/api/admin'
import PageHead from '@/components/page-head.vue'

const loading = ref(false)
const loadError = ref(false)
const dictType = ref('order_cancel_reason')
const items = ref<ISysDictResp[]>([])

// 常用字典类型（与 07 sys_dict 表初始化数据对齐）
const DICT_TYPES = [
  { value: 'order_cancel_reason', label: '订单取消原因' },
  { value: 'refund_reason', label: '退款原因' },
  { value: 'complaint_type', label: '投诉类型' },
  { value: 'service_category', label: '服务类目' },
]

async function loadData() {
  loading.value = true
  loadError.value = false
  try {
    items.value = await getSysDictList(dictType.value)
  }
  catch {
    items.value = []
    editing.value = false
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

// ---- 编辑模式 ----
const editing = ref(false)
const editItems = reactive<{ list: IDictItemReq[] }>({ list: [] })

function startEdit() {
  if (loadError.value)
    return
  editItems.list = items.value.map(item => ({
    dictCode: item.dictCode,
    dictValue: item.dictValue,
    sortOrder: item.sortOrder,
    isActive: item.isActive,
  }))
  editing.value = true
}

function addItem() {
  editItems.list.push({
    dictCode: '',
    dictValue: '',
    sortOrder: editItems.list.length + 1,
    isActive: 1,
  })
}

function removeItem(index: number) {
  editItems.list.splice(index, 1)
}

async function saveBatch() {
  if (loadError.value)
    return
  for (const item of editItems.list) {
    if (!item.dictCode.trim() || !item.dictValue.trim()) {
      ElMessage.warning('字典编码和值不能为空')
      return
    }
  }
  loading.value = true
  try {
    await batchUpdateSysDict(dictType.value, editItems.list)
    ElMessage.success('保存成功')
    editing.value = false
    loadData()
  }
  finally {
    loading.value = false
  }
}

function cancelEdit() {
  editing.value = false
}

onMounted(loadData)
</script>

<template>
  <PageHead title="字典管理">
    系统字典项维护 · 按类型分组
    <template #actions>
      <el-button size="small" @click="loadData">
      刷新
      </el-button>
    </template>
  </PageHead>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="dict-header">
          <span>字典管理</span>
          <div>
            <el-select v-model="dictType" style="width: 200px" @change="loadData">
              <el-option
                v-for="t in DICT_TYPES"
                :key="t.value"
                :label="t.label"
                :value="t.value"
              />
            </el-select>
          </div>
        </div>
      </template>

      <!-- 查看模式 -->
      <template v-if="!editing">
        <div class="dict-toolbar">
          <el-button type="primary" :disabled="loadError" @click="startEdit">
            编辑字典项
          </el-button>
        </div>
        <el-alert
          v-if="loadError"
          type="error"
          show-icon
          :closable="false"
          title="字典项加载失败"
          description="请检查网络后重试，加载失败时不可编辑。"
        >
          <el-button link type="primary" @click="loadData">重试</el-button>
        </el-alert>
        <el-table v-else v-loading="loading" :data="items" stripe>
          <el-table-column prop="dictCode" label="字典编码" min-width="160" />
          <el-table-column prop="dictValue" label="字典值" min-width="200" />
          <el-table-column prop="sortOrder" label="排序" width="80" align="right" />
          <el-table-column prop="isActive" label="启用" width="80">
            <template #default="{ row }">
              <el-tag :type="row.isActive === 1 ? 'success' : 'info'" size="small">
                {{ row.isActive === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!loadError && !loading && items.length === 0" description="该类型暂无字典项" />
      </template>

      <!-- 编辑模式 -->
      <template v-else>
        <el-alert
          title="批量更新为 upsert 语义：按 (类型+编码) 新增或改值；未列出的既有项不会被删除。"
          type="info"
          :closable="false"
          class="dict-alert"
        />
        <div class="dict-toolbar">
          <el-button type="success" @click="addItem">
            新增项
          </el-button>
          <el-button type="primary" :loading="loading" @click="saveBatch">
            保存
          </el-button>
          <el-button @click="cancelEdit">
            取消
          </el-button>
        </div>
        <el-table :data="editItems.list" stripe>
          <el-table-column label="字典编码" min-width="160">
            <template #default="{ row }">
              <el-input v-model="row.dictCode" placeholder="编码（唯一）" />
            </template>
          </el-table-column>
          <el-table-column label="字典值" min-width="200">
            <template #default="{ row }">
              <el-input v-model="row.dictValue" placeholder="显示值" />
            </template>
          </el-table-column>
          <el-table-column label="排序" width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.sortOrder" :min="0" :max="999" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="启用" width="100">
            <template #default="{ row }">
              <el-switch v-model="row.isActive" :active-value="1" :inactive-value="0" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ $index }">
              <el-button link type="danger" @click="removeItem($index)">
                移除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.dict-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.dict-toolbar {
  margin-bottom: 12px;
}

.dict-alert {
  margin-bottom: 12px;
}
</style>