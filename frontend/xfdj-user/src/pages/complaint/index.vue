<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { createTicket } from '@/api/ticket'
import EmptyState from '@/components/empty-state.vue'
import LinkedOrderCard from './_components/linked-order-card.vue'
import TypePicker from './_components/type-picker.vue'
import DescField from './_components/desc-field.vue'
import UploadGrid from './_components/upload-grid.vue'

defineOptions({ name: 'ComplaintPage' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '我要投诉',
  },
})

/* ============================================================
 * 心飞到家 · 我要投诉（工单创建 / 关联订单 / IM 占位）
 * 1:1 复刻 docs/prototypes/c-complaint.html（结构 / 文案 / 素材）
 * 关联订单 / 类型单选 / 描述 / 附件已拆到 ./_components/，
 * 页面只留校验、提交与工单数据；IM 通道尚未开放。
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

const selectedType = ref('')
const TICKET_TYPES = [
  { key: '1', name: '投诉工单' },
  { key: '2', name: '退款工单' },
  { key: '3', name: '紧急工单（安全/报警关联）' },
  { key: '4', name: '咨询工单' },
  { key: '5', name: '建议工单' },
]
const desc = ref('')
const orderNo = ref('')
const createdTicketNo = ref('')
const submitDisabled = computed(() => !(selectedType.value && desc.value.trim().length > 0))
// 防重复提交：工单接口调用期间锁定（54 报告 U-P1-10）
const submitting = ref(false)

/* 举证附件：08 已定义上传接口，但前端表单字段契约未落地，不预置或伪造附件 */
const uploads = ref<{ src: string }[]>([])

function handleAddUpload() {
  say('附件上传暂未开放')
}

function removeUpload(index: number) {
  uploads.value.splice(index, 1)
  say('已删除该附件')
}

function handleChangeOrder() {
  say('请从需要投诉的订单详情进入，以自动关联订单')
}

async function handleSubmit() {
  if (submitDisabled.value) {
    say('请选择投诉类型并填写问题描述')
    return
  }
  if (submitting.value)
    return
  const t = TICKET_TYPES.find(x => x.key === selectedType.value)
  submitting.value = true
  try {
    // 08 §5.27：关联订单由页面入参注入，未选择时不伪造示例订单
    const ticketNo = await createTicket({
      ticketType: Number(selectedType.value),
      title: t?.name || '投诉工单',
      description: desc.value.trim(),
      ...(orderNo.value ? { orderNo: orderNo.value } : {}),
    })
    createdTicketNo.value = ticketNo
    say('投诉工单已提交，客服将尽快受理')
  }
  catch (e) {
    console.error('提交工单失败:', e)
    say('提交失败，请稍后重试')
  }
  finally {
    submitting.value = false
  }
}

onLoad((options) => {
  orderNo.value = options?.orderNo || ''
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">我要投诉</text>

    <app-page-head title="我要投诉" />

    <EmptyState
      v-if="createdTicketNo"
      icon="check"
      text="投诉工单已提交"
      :subtext="`工单号 ${createdTicketNo}，客服将尽快受理；IM 会话通道尚未开放。`"
    />
    <template v-else>
    <LinkedOrderCard :order-no="orderNo" @change="handleChangeOrder" />

    <TypePicker v-model="selectedType" />

    <DescField v-model="desc" />

    <UploadGrid :uploads="uploads" @add="handleAddUpload" @remove="removeUpload" />

    <!-- 提交区 -->
    <view class="submit-bar">
      <view class="btn btn--primary" :aria-disabled="submitDisabled || submitting" @tap="handleSubmit" hover-class="press-hover" :hover-stay-time="80">
        <text>{{ submitting ? '提交中...' : '提交投诉' }}</text>
      </view>
    </view>
    </template>

    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 口径：docs/prototypes/c-complaint.html <style>
 * 六个区块（关联订单 / 类型 / 描述 / 附件 / 进度 / 会话）已拆到 ./_components/，
 * 页面只留「工单进度」分隔标题与提交条。 */

/* 分隔标题 */
.divider {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin: var(--space-sm) var(--page-gutter) 0;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-muted);

  &::before,
  &::after {
    content: '';
    flex: 1;
    height: 1px;
    background: var(--color-rule);
  }
}


</style>
