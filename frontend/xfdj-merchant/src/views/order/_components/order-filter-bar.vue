<script setup lang="ts">
/**
 * 订单列表 · 筛选栏（39 §3.2 ① 折叠区）。
 *
 * 08 §4.4 order/list 仅支持 status 筛选，其余条件（订单号/手机/技师/服务/日期）
 * 是 M1 静态占位（45 §8 O-100），查询时由页面判定并提示，组件只负责采集与回传。
 *
 * props
 * - form：筛选表单对象（父级持有，通过 update:form 回传变更）
 * - expanded：是否展开高级筛选
 * - therapists / services：下拉选项（父级并行拉取）
 * - statusTabs：状态下拉选项（来自 order-utils 的 ORDER_STATUS_TABS）
 * emits
 * - update:form / toggle / query / reset：表单变更、折叠、查询、重置
 */
import type { IMerchantServiceResp, IMerchantTherapistResp } from '@/api/merchant'
import type { OrderStatusTab } from './order-utils'

type OrderFilterForm = {
  orderNo: string
  contactMobile: string
  therapistId: string
  status: number | undefined
  serviceId: string
  dateRange: string[]
}

defineOptions({ name: 'OrderFilterBar' })

const props = defineProps<{
  form: OrderFilterForm
  expanded: boolean
  therapists: IMerchantTherapistResp[]
  services: IMerchantServiceResp[]
  statusTabs: OrderStatusTab[]
}>()

const emit = defineEmits<{
  'update:form': [form: OrderFilterForm]
  toggle: []
  query: []
  reset: []
}>()

function updateForm<K extends keyof OrderFilterForm>(key: K, value: OrderFilterForm[K]) {
  emit('update:form', { ...props.form, [key]: value })
}
</script>

<template>
  <!-- 用共享 .filter-bar 外壳（pc.css）；套 el-card 时 display:flex 会让 body 收缩成内容宽并居中 -->
  <div class="filter-bar order-filter-bar">
    <el-form :inline="true" class="filter-form">
      <el-form-item v-if="props.expanded" class="order-filter-bar__order-no" label="订单号">
        <el-input :model-value="props.form.orderNo" placeholder="订单号" clearable @update:model-value="(value: string) => updateForm('orderNo', value)" />
      </el-form-item>
      <el-form-item v-if="props.expanded" class="order-filter-bar__mobile" label="用户手机">
        <el-input :model-value="props.form.contactMobile" placeholder="用户手机" clearable @update:model-value="(value: string) => updateForm('contactMobile', value)" />
      </el-form-item>
      <el-form-item v-if="props.expanded" class="order-filter-bar__therapist" label="技师">
        <el-select :model-value="props.form.therapistId" placeholder="全部技师" clearable @update:model-value="(value: string) => updateForm('therapistId', value)">
          <el-option v-for="t in props.therapists" :key="t.id" :value="t.id" :label="t.name" />
        </el-select>
      </el-form-item>
      <el-form-item class="order-filter-bar__status" label="订单状态">
        <el-select :model-value="props.form.status" placeholder="全部" clearable @update:model-value="(value: number | undefined) => updateForm('status', value)">
          <el-option
            v-for="tab in props.statusTabs.filter(t => t.value !== undefined)"
            :key="String(tab.value)"
            :value="tab.value"
            :label="tab.label"
          />
        </el-select>
      </el-form-item>
      <el-form-item v-if="props.expanded" class="order-filter-bar__service" label="服务类型">
        <el-select :model-value="props.form.serviceId" placeholder="全部" clearable @update:model-value="(value: string) => updateForm('serviceId', value)">
          <el-option v-for="s in props.services" :key="s.id" :value="s.id" :label="s.name" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="props.expanded" class="order-filter-bar__date" label="日期">
        <el-date-picker
          :model-value="props.form.dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始"
          end-placeholder="结束"
          @update:model-value="(value: string[] | null) => updateForm('dateRange', value || [])"
        />
      </el-form-item>
      <el-form-item class="order-filter-bar__actions">
        <el-button @click="emit('toggle')">
          {{ props.expanded ? '收起筛选' : '展开筛选' }}
        </el-button>
        <el-button @click="emit('reset')">
          重置
        </el-button>
        <el-button type="primary" @click="emit('query')">
          查询
        </el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<style scoped>
.filter-bar {
  margin-bottom: var(--space-sm);
  padding-block: var(--space-2xs);
  flex-wrap: wrap;
}

/* el-form 是 .filter-bar 的 flex 子项，必须自己吃掉剩余宽度，否则整行会缩成一团 */
.filter-bar .filter-form {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-wrap: wrap;
  row-gap: var(--space-2xs);
}
</style>

<style>
.order-filter-bar .el-form-item {
  margin-bottom: 0;
  min-width: 0;
  flex: 1 1 calc(var(--space-2xl) * 3);
}

.order-filter-bar .el-form-item__content {
  min-width: 0;
}

.order-filter-bar .el-input,
.order-filter-bar .el-select,
.order-filter-bar .el-date-editor {
  width: 100%;
}

.order-filter-bar__date {
  flex-basis: calc(var(--space-2xl) * 5);
}

.order-filter-bar__actions {
  flex: 0 0 auto;
  margin-left: auto;
}
</style>
