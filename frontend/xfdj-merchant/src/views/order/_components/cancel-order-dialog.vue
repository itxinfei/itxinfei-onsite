<script setup lang="ts">
/**
 * 订单列表 · 取消订单确认（39 §3.5，态 1 待接单可取消）。
 *
 * M1 静态终态：08 只有 C 端 POST /api/v1/user/order/{orderNo}/cancel，无商户端取消契约
 * （45 §8 O-100），页面侧只弹提示并关闭，不伪造接口调用。
 *
 * props modelValue / loading / orderNo
 * emits update:modelValue / confirm
 */
defineOptions({ name: 'CancelOrderDialog' })

const props = defineProps<{
  modelValue: boolean
  loading: boolean
  orderNo: string
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  confirm: [orderNo: string]
}>()
</script>

<template>
  <el-dialog :model-value="props.modelValue" title="取消订单" width="440px" @update:model-value="emit('update:modelValue', $event)">
    <p>确认取消订单将触发退款流程（按 07 refund_rule 档位试算）。</p>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">
        再想想
      </el-button>
      <el-button type="danger" :loading="props.loading" @click="emit('confirm', props.orderNo)">
        确认取消
      </el-button>
    </template>
  </el-dialog>
</template>
