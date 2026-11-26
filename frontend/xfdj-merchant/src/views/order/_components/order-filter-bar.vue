<script setup lang="ts">
/**
 * 订单列表 · 筛选栏（39 §3.2 ① 折叠区）。
 *
 * 08 §4.4 order/list 仅支持 status 筛选，其余条件（订单号/手机/技师/服务/日期）
 * 是 M1 静态占位（45 §8 O-100），查询时由页面判定并提示，组件只负责采集与回传。
 *
 * props
 * - form：筛选表单对象（父级持有，子组件直接改字段，同一 reactive 引用）
 * - expanded：是否展开高级筛选
 * - therapists / services：下拉选项（父级并行拉取）
 * - statusTabs：状态下拉选项（来自 order-utils 的 ORDER_STATUS_TABS）
 * emits
 * - toggle / query / reset：折叠、查询、重置，业务处理留在页面
 */
import type { IMerchantServiceResp, IMerchantTherapistResp } from '@/api/merchant'
import type { OrderStatusTab } from './order-utils'

defineOptions({ name: 'OrderFilterBar' })

const props = defineProps<{
  form: {
    orderNo: string
    contactMobile: string
    therapistId: string
    status: number | undefined
    serviceId: string
    dateRange: string[]
  }
  expanded: boolean
  therapists: IMerchantTherapistResp[]
  services: IMerchantServiceResp[]
  statusTabs: OrderStatusTab[]
}>()

const emit = defineEmits<{
  toggle: []
  query: []
  reset: []
}>()
</script>

<template>
  <!-- 用共享 .filter-bar 外壳（pc.css）；套 el-card 时 display:flex 会让 body 收缩成内容宽并居中 -->
  <div class="filter-bar">
    <el-form :inline="true" class="filter-form">
      <el-form-item label="订单号">
        <el-input v-model="props.form.orderNo" placeholder="订单号" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="用户手机">
        <el-input v-model="props.form.contactMobile" placeholder="用户手机" clearable style="width: 150px" />
      </el-form-item>
      <el-form-item v-if="props.expanded" label="技师">
        <el-select v-model="props.form.therapistId" placeholder="全部技师" clearable style="width: 140px">
          <el-option v-for="t in props.therapists" :key="t.id" :value="t.id" :label="t.name" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="props.expanded" label="订单状态">
        <el-select v-model="props.form.status" placeholder="全部" clearable style="width: 130px">
          <el-option
            v-for="tab in props.statusTabs.filter(t => t.value !== undefined)"
            :key="String(tab.value)"
            :value="tab.value"
            :label="tab.label"
          />
        </el-select>
      </el-form-item>
      <el-form-item v-if="props.expanded" label="服务类型">
        <el-select v-model="props.form.serviceId" placeholder="全部" clearable style="width: 140px">
          <el-option v-for="s in props.services" :key="s.id" :value="s.id" :label="s.name" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="props.expanded" label="日期">
        <el-date-picker
          v-model="props.form.dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          start-placeholder="开始"
          end-placeholder="结束"
          style="width: 240px"
        />
      </el-form-item>
      <el-form-item>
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
}

/* el-form 是 .filter-bar 的 flex 子项，必须自己吃掉剩余宽度，否则整行会缩成一团 */
.filter-bar .filter-form {
  flex: 1;
  min-width: 0;
  row-gap: var(--space-2xs);
}
</style>
