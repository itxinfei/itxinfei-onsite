<script setup lang="ts">
/**
 * 订单列表 · 订单表格（39 §3.3 列表列位、§3.6 行内入口）。
 *
 * 行内按钮按 25 状态机前置态显隐：详情/派单=1、改派=2、催技师∈[2,3]、审批∈[9,10]。
 * 组件只发事件，接口调用与状态判定留在页面（跨模块只走接口，13 §2）。
 *
 * props
 * - list / loading / loadError：数据、加载态与首屏错误态
 * emits
 * - retry / detail / reassign / urge / refund：重试与四类行内操作
 */
import { enumLabel, fenToYuan, formatTime, ORDER_STATUS_MAP } from '@/utils/format'
import type { IDispatchOrderResp } from '@/api/merchant'
import { statusTagType } from './order-utils'

defineOptions({ name: 'OrderTable' })

const props = defineProps<{
  list: IDispatchOrderResp[]
  loading: boolean
  loadError: boolean
}>()

const emit = defineEmits<{
  retry: []
  detail: [row: IDispatchOrderResp]
  reassign: [row: IDispatchOrderResp]
  urge: [row: IDispatchOrderResp]
  refund: [row: IDispatchOrderResp]
}>()
</script>

<template>
  <el-card shadow="never">
    <el-table v-loading="props.loading" :data="props.list" stripe>
      <el-table-column prop="orderNo" label="订单号" min-width="170" show-overflow-tooltip />
      <el-table-column prop="serviceName" label="服务项目" min-width="110">
        <template #default="{ row }">
          {{ row.serviceName || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusTagType(row.status)">
            {{ row.statusLabel || enumLabel(ORDER_STATUS_MAP, row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="服务地址" min-width="140" show-overflow-tooltip />
      <el-table-column prop="payAmount" label="实付金额" width="100" align="right">
        <template #default="{ row }">
          ¥{{ fenToYuan(row.payAmount) }}
        </template>
      </el-table-column>
      <el-table-column prop="appointTime" label="预约时间" width="150">
        <template #default="{ row }">
          {{ formatTime(row.appointTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="emit('detail', row)">
            详情
          </el-button>
          <el-button v-if="row.status === 1" link type="primary" @click="emit('detail', row)">
            派单
          </el-button>
          <el-button v-if="row.status === 2" link type="warning" @click="emit('reassign', row)">
            改派
          </el-button>
          <el-button v-if="row.status === 2 || row.status === 3" link type="success" @click="emit('urge', row)">
            催技师
          </el-button>
          <el-button v-if="row.status === 9 || row.status === 10" link type="danger" @click="emit('refund', row)">
            审批
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!props.loading && props.list.length === 0" :description="props.loadError ? '订单加载失败' : '暂无订单'">
      <el-button v-if="props.loadError" type="primary" plain @click="emit('retry')">重新加载</el-button>
    </el-empty>
  </el-card>
</template>
