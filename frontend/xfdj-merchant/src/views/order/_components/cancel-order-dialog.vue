<script setup lang="ts">
/**
 * 订单列表 · 取消订单确认（39 §3.5，态 1 待接单可取消）。
 *
 * M1 静态终态：08 只有 C 端 POST /api/v1/user/order/{orderNo}/cancel，无商户端取消契约
 * （45 §8 O-100），本弹窗只说明真实能力边界，不承诺退款或伪造接口调用。
 *
 * props modelValue / orderNo
 * emits update:modelValue
 */
defineOptions({ name: 'CancelOrderDialog' })

const props = defineProps<{
  modelValue: boolean
  orderNo: string
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()
</script>

<template>
  <el-dialog :model-value="props.modelValue" title="取消订单" width="440px" @update:model-value="emit('update:modelValue', $event)">
    <el-alert
      title="商户端暂不支持取消订单"
      description="请引导用户在 C 端自助取消。本页不会执行取消，也不会触发退款。"
      type="info"
      show-icon
      :closable="false"
    />
    <p class="order-no">订单号：{{ props.orderNo }}</p>
    <template #footer>
      <el-button type="primary" @click="emit('update:modelValue', false)">我知道了</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.order-no {
  margin: var(--space-sm) 0 0;
  color: var(--color-muted);
  font-size: var(--text-sm);
}
</style>
