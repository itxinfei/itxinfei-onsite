<script setup lang="ts">
import type { IAdminOrderListResp } from '@/api/admin'
import { fenToYuan, formatTime, ORDER_STATUS_MAP } from '@/utils/format'

defineOptions({ name: 'AdminOrderMobileCard' })

const props = defineProps<{ order: IAdminOrderListResp }>()
const emit = defineEmits<{ detail: [orderNo: string] }>()

function statusTagType(status: number) {
  if (status === 6)
    return 'success'
  if (status === 7 || status === 13)
    return 'info'
  if (status >= 8 && status <= 11)
    return 'warning'
  return 'primary'
}
</script>

<template>
  <article class="order-mobile-item">
    <div class="order-card__head">
      <button class="order-number" type="button" @click="emit('detail', props.order.orderNo)">
        {{ props.order.orderNo }}
      </button>
      <el-tag :type="statusTagType(props.order.status)">
        {{ props.order.statusLabel || ORDER_STATUS_MAP[props.order.status] }}
      </el-tag>
    </div>
    <dl class="order-facts">
      <div>
        <dt>用户 ID</dt>
        <dd>{{ props.order.userId }}</dd>
      </div>
      <div>
        <dt>技师 ID</dt>
        <dd>{{ props.order.therapistId || '-' }}</dd>
      </div>
      <div>
        <dt>商户 ID</dt>
        <dd>{{ props.order.merchantId }}</dd>
      </div>
      <div>
        <dt>预约时间</dt>
        <dd>{{ formatTime(props.order.appointTime) }}</dd>
      </div>
      <div>
        <dt>创建时间</dt>
        <dd>{{ formatTime(props.order.createdAt) }}</dd>
      </div>
    </dl>
    <div class="order-card__foot">
      <span class="order-amount">实付 ¥{{ fenToYuan(props.order.payAmount) }}</span>
      <el-button size="small" type="primary" @click="emit('detail', props.order.orderNo)">详情</el-button>
    </div>
  </article>
</template>

<style scoped>
.order-mobile-item {
  min-width: 0;
  max-width: 100%;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--color-rule);
  border-radius: var(--radius-md);
}

.order-card__head,
.order-card__foot {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-sm);
}

.order-number {
  max-width: 100%;
  min-width: 0;
  padding: 0;
  overflow-wrap: anywhere;
  color: var(--color-accent-ink);
  background: transparent;
  border: 0;
  font: inherit;
  cursor: pointer;
}

.order-number:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}

.order-facts {
  display: grid;
  gap: var(--space-sm);
  min-width: 0;
  margin: var(--space-md) 0;
}

.order-facts > div {
  display: grid;
  grid-template-columns: minmax(0, var(--space-4xl)) minmax(0, 1fr);
  gap: var(--space-xs);
  min-width: 0;
}

.order-facts dt {
  color: var(--el-text-color-secondary);
  font-size: var(--text-xs);
}

.order-facts dd {
  min-width: 0;
  margin: 0;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  overflow-wrap: anywhere;
}

.order-amount {
  color: var(--color-alert-strong);
  font-family: var(--font-num);
  font-weight: 600;
}
</style>
