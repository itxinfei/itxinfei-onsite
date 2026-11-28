<script setup lang="ts">
/**
 * 技师管理 · 技师表格（39 §4 / 原型 m-technician.html 表格区）。
 *
 * 列口径对齐原型：序号 / 姓名(头像) / 等级 / 评分 / 接单数 / 状态(圆点) / 操作。
 * 状态列把「待审核」与在线状态合成一个口径（见 therapist-utils.statusOf），
 * 操作列按所处状态显隐：待审核=去审核，其余=解绑。
 * 组件只发事件，接口与提示文案留在页面。
 *
 * props
 * - list / loading：当前筛选后的数据与加载态
 * - selectedId：当前选中行（el-table 原生高亮：row-key + current-row-key）
 * emits
 * - rowClick(row) / detail(row) / audit(row) / fire(row)
 */
import { enumLabel, THERAPIST_LEVEL_MAP } from '@/utils/format'
import type { IMerchantTherapistResp } from '@/api/merchant'
import { levelTagClass, statusOf } from './therapist-utils'

defineOptions({ name: 'TherapistTable' })

const props = defineProps<{
  list: IMerchantTherapistResp[]
  loading: boolean
  selectedId: string | null
}>()

const emit = defineEmits<{
  rowClick: [row: IMerchantTherapistResp]
  detail: [row: IMerchantTherapistResp]
  audit: [row: IMerchantTherapistResp]
  fire: [row: IMerchantTherapistResp]
}>()
</script>

<template>
  <el-table
    v-loading="props.loading"
    class="therapist-table"
    :data="props.list"
    row-key="id"
    highlight-current-row
    :current-row-key="props.selectedId ?? undefined"
    @row-click="(row: IMerchantTherapistResp) => emit('rowClick', row)"
  >
    <el-table-column type="index" label="序号" width="56" align="center" />
    <el-table-column label="姓名" min-width="100">
      <template #default="{ row }">
        <span class="therapist-name">
          <span class="therapist-name__avatar" aria-hidden="true">{{ row.name?.slice(0, 1) }}</span>
          {{ row.name }}
        </span>
      </template>
    </el-table-column>
    <el-table-column label="等级" width="70">
      <template #default="{ row }">
        <span :class="levelTagClass(row.level)">{{ enumLabel(THERAPIST_LEVEL_MAP, row.level) }}</span>
      </template>
    </el-table-column>
    <el-table-column label="评分" width="64" align="right">
      <template #default="{ row }">
        {{ row.rating || '—' }}
      </template>
    </el-table-column>
    <el-table-column prop="totalOrders" label="接单数" width="76" align="right" />
    <el-table-column label="状态" width="86">
      <template #default="{ row }">
        <span class="status-dot" :class="statusOf(row).dot">
          <i aria-hidden="true" />{{ statusOf(row).label }}
        </span>
      </template>
    </el-table-column>
    <el-table-column label="操作" width="120">
      <template #default="{ row }">
        <el-button type="primary" link @click.stop="emit('detail', row)">
          详情
        </el-button>
        <el-button
          v-if="row.status === 0"
          type="primary"
          link
          @click.stop="emit('audit', row)"
        >
          去审核
        </el-button>
        <el-button
          v-else
          type="danger"
          link
          @click.stop="emit('fire', row)"
        >
          解绑
        </el-button>
      </template>
    </el-table-column>
  </el-table>
</template>

<style scoped>
.therapist-name {
  display: inline-flex;
  align-items: center;
  gap: var(--space-xs);
}

.therapist-name__avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: var(--radius-pill);
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
  font-size: var(--text-2xs);
}

.status-dot {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-xs);
}

.status-dot i {
  width: 7px;
  height: 7px;
  border-radius: var(--radius-pill);
  background: var(--color-muted);
}

.status-dot.is-on i {
  background: var(--color-success);
}

.status-dot.is-rest i {
  background: var(--color-alert-strong);
}

.status-dot.is-off i {
  background: var(--color-rule-strong);
}
</style>

<style>
/* 选中行底色（39 §4 左列表）：行节点由 el-table 内部渲染，scoped 样式落不到；
 * 走组件库自己的变量改名（不新增穿透、不用 !important）。 */
.therapist-table {
  --el-table-current-row-bg: var(--color-accent-mid);
}
</style>
