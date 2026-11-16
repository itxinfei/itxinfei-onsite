<script lang="ts" setup>
/**
 * 运营后台标准 CRUD 页骨架：筛选卡 + 表格卡 + 分页。
 * 用法：
 *   <CrudPage :page="query.page" :page-size="query.pageSize" :total="total"
 *             @update:page="onPage" @update:page-size="onSize">
 *     <template #filter>…el-form…</template>
 *     <template #table>…el-table…</template>
 *   </CrudPage>
 * 弹窗等页内其余区块放在组件外，保持骨架单一职责。
 */
defineOptions({ name: 'CrudPage' })

defineProps<{
  total?: number
  page?: number
  pageSize?: number
  pageSizes?: number[]
}>()

const emit = defineEmits<{
  (e: 'update:page', v: number): void
  (e: 'update:pageSize', v: number): void
}>()
</script>

<template>
  <div class="crud-page">
    <el-card shadow="never" class="filter-bar">
      <slot name="filter" />
    </el-card>

    <el-card shadow="never">
      <slot name="table" />
      <el-pagination
        :current-page="page"
        :page-size="pageSize"
        :total="total"
        :page-sizes="pageSizes || [10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        class="page-bar"
        @size-change="(v: number) => emit('update:pageSize', v)"
        @current-change="(v: number) => emit('update:page', v)"
      />
    </el-card>
  </div>
</template>

<style scoped>
.crud-page {
  --crud-gap: 12px;
}

.filter-bar {
  margin-bottom: var(--crud-gap);
}

.filter-bar :deep(.el-form-item) {
  margin-bottom: 0;
}

.page-bar {
  margin-top: var(--crud-gap);
  justify-content: flex-end;
}
</style>
