<script setup lang="ts">
defineOptions({ name: 'SysDict' })
import { onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getSysDictList, batchUpdateSysDict } from '@/api/admin'
import type { ISysDictResp, IDictItemReq } from '@/api/admin'
import PageHead from '@/components/page-head.vue'
import DictMobileList from './_components/dict-mobile-list.vue'

const loading = ref(false)
const loadError = ref(false)
const saving = ref(false)
const isMobile = ref(false)
const dictType = ref('order_cancel_reason')
const items = ref<ISysDictResp[]>([])
let viewportQuery: MediaQueryList | undefined
let loadSequence = 0

// 常用字典类型（与 07 sys_dict 表初始化数据对齐）
const DICT_TYPES = [
  { value: 'order_cancel_reason', label: '订单取消原因' },
  { value: 'refund_reason', label: '退款原因' },
  { value: 'complaint_type', label: '投诉类型' },
  { value: 'service_category', label: '服务类目' },
]

async function loadData() {
  const requestId = ++loadSequence
  const type = dictType.value
  loading.value = true
  loadError.value = false
  try {
    const result = await getSysDictList(type, { hideErrorToast: true })
    if (requestId !== loadSequence)
      return
    items.value = result
  }
  catch {
    if (requestId !== loadSequence)
      return
    items.value = []
    editing.value = false
    loadError.value = true
  }
  finally {
    if (requestId === loadSequence)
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
  if (!saving.value)
    editItems.list.push({
      dictCode: '',
      dictValue: '',
      sortOrder: editItems.list.length + 1,
      isActive: 1,
    })
}

function removeItem(index: number) {
  if (!saving.value)
    editItems.list.splice(index, 1)
}

async function saveBatch() {
  if (saving.value || loading.value || loadError.value)
    return
  for (const item of editItems.list) {
    if (!item.dictCode.trim() || !item.dictValue.trim()) {
      ElMessage.warning('字典编码和值不能为空')
      return
    }
  }
  saving.value = true
  try {
    await batchUpdateSysDict(dictType.value, editItems.list)
    ElMessage.success('保存成功')
    editing.value = false
    await loadData()
  }
  finally {
    saving.value = false
  }
}

function cancelEdit() {
  if (!saving.value)
    editing.value = false
}

function syncViewport() {
  isMobile.value = viewportQuery?.matches ?? window.innerWidth < 1280
}

onMounted(() => {
  viewportQuery = window.matchMedia('(max-width: 1279px)')
  syncViewport()
  viewportQuery.addEventListener('change', syncViewport)
  loadData()
})

onBeforeUnmount(() => {
  loadSequence++
  viewportQuery?.removeEventListener('change', syncViewport)
})
</script>

<template>
  <PageHead title="字典管理">
    系统字典项维护 · 按类型分组
    <template #actions>
      <el-button size="small" :disabled="loading || saving" @click="loadData">
        刷新
      </el-button>
    </template>
  </PageHead>
  <div class="dict-page">
    <el-card shadow="never">
      <template #header>
        <div class="dict-header">
          <span>字典管理</span>
          <div>
            <el-select v-model="dictType" class="dict-type-select" :disabled="editing" @change="loadData">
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
          <el-button type="primary" :disabled="loadError || loading" @click="startEdit">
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
        <el-table v-else-if="!isMobile" v-loading="loading" :data="items" stripe>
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
        <DictMobileList v-else v-loading="loading" :items="items" :editing="false" />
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
          <el-button type="success" :disabled="saving" @click="addItem">
            新增项
          </el-button>
          <el-button type="primary" :loading="saving" @click="saveBatch">
            保存
          </el-button>
          <el-button :disabled="saving" @click="cancelEdit">
            取消
          </el-button>
        </div>
        <el-table v-if="!isMobile" :data="editItems.list" stripe>
          <el-table-column label="字典编码" min-width="160">
            <template #default="{ row }">
              <el-input v-model="row.dictCode" placeholder="编码（唯一）" :disabled="saving" />
            </template>
          </el-table-column>
          <el-table-column label="字典值" min-width="200">
            <template #default="{ row }">
              <el-input v-model="row.dictValue" placeholder="显示值" :disabled="saving" />
            </template>
          </el-table-column>
          <el-table-column label="排序" width="100">
            <template #default="{ row }">
              <el-input-number v-model="row.sortOrder" :min="0" :max="999" size="small" :disabled="saving" />
            </template>
          </el-table-column>
          <el-table-column label="启用" width="100">
            <template #default="{ row }">
              <el-switch v-model="row.isActive" :active-value="1" :inactive-value="0" :disabled="saving" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ $index }">
              <el-button link type="danger" :disabled="saving" @click="removeItem($index)">
                移除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <DictMobileList v-else :items="editItems.list" editing :disabled="saving" @remove="removeItem" />
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.dict-page {
  width: 100%;
  max-width: 100%;
  min-width: 0;
}

.dict-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-sm);
  min-width: 0;
}

.dict-type-select {
  inline-size: calc(var(--space-4xl) + var(--space-4xl) + var(--space-2xs));
  max-inline-size: 100%;
}

.dict-toolbar {
  margin-bottom: var(--space-sm);
}

.dict-alert {
  margin-bottom: var(--space-sm);
}
</style>