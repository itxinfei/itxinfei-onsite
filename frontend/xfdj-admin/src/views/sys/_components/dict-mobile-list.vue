<script setup lang="ts">
import type { IDictItemReq } from '@/api/admin'

defineOptions({ name: 'SysDictMobileList' })

const props = defineProps<{
  items: IDictItemReq[]
  editing: boolean
  disabled?: boolean
}>()
const emit = defineEmits<{ remove: [index: number] }>()
</script>

<template>
  <div v-if="!props.editing" class="dict-mobile-list">
    <article v-for="item in props.items" :key="item.dictCode" class="dict-mobile-item">
      <div class="dict-mobile-item__head">
        <strong class="dict-code">{{ item.dictCode }}</strong>
        <el-tag :type="item.isActive === 1 ? 'success' : 'info'" size="small">
          {{ item.isActive === 1 ? '启用' : '停用' }}
        </el-tag>
      </div>
      <p class="dict-value">{{ item.dictValue }}</p>
      <span class="dict-sort">排序 {{ item.sortOrder ?? 0 }}</span>
    </article>
  </div>

  <div v-else class="dict-mobile-list">
    <article v-for="(item, index) in props.items" :key="index" class="dict-mobile-item dict-mobile-item--edit">
      <el-input
        v-model="item.dictCode"
        placeholder="编码（唯一）"
        aria-label="字典编码"
        :disabled="props.disabled"
      />
      <el-input
        v-model="item.dictValue"
        placeholder="显示值"
        aria-label="字典值"
        :disabled="props.disabled"
      />
      <div class="dict-mobile-item__tools">
        <el-input-number
          v-model="item.sortOrder"
          :min="0"
          :max="999"
          size="small"
          aria-label="排序"
          :disabled="props.disabled"
        />
        <el-switch
          v-model="item.isActive"
          :active-value="1"
          :inactive-value="0"
          aria-label="启用"
          :disabled="props.disabled"
        />
        <el-button link type="danger" :disabled="props.disabled" @click="emit('remove', index)">移除</el-button>
      </div>
    </article>
  </div>
</template>

<style scoped>
.dict-mobile-list {
  display: grid;
  gap: var(--space-sm);
  min-width: 0;
}

.dict-mobile-item {
  min-width: 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--color-rule);
  border-radius: var(--radius-md);
}

.dict-mobile-item__head,
.dict-mobile-item__tools {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-sm);
  min-width: 0;
}

.dict-code,
.dict-value,
.dict-sort {
  min-width: 0;
  overflow-wrap: anywhere;
}

.dict-code {
  font-family: var(--font-num);
}

.dict-value {
  margin: var(--space-sm) 0 var(--space-xs);
  color: var(--color-ink);
}

.dict-sort {
  color: var(--color-muted);
  font-size: var(--text-xs);
}

.dict-mobile-item--edit {
  display: grid;
  gap: var(--space-sm);
}

.dict-mobile-item__tools .el-button {
  margin-left: auto;
}
</style>
