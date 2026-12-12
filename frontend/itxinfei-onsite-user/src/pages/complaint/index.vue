<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { createTicket } from '@/api/ticket'
import DemoBadge from '@/components/demo-badge.vue'
import EmptyState from '@/components/empty-state.vue'
import TicketImCard from '@/components/ticket-im-card.vue'
import TicketProgress from '@/components/ticket-progress.vue'
import type { TicketStep } from '@/utils/ticket'
import DescField from './_components/desc-field.vue'
import LinkedOrderCard from './_components/linked-order-card.vue'
import TypePicker from './_components/type-picker.vue'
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

/** 原型「工单进度示意」静态节点（c-complaint.html .progress-track；未提交时展示） */
const DEMO_STEPS: TicketStep[] = [
  { state: 'done', label: '投诉提交', time: '10-26 10:12' },
  { state: 'done', label: '客服受理', time: '10-26 10:18' },
  { state: 'now', label: '双方举证', time: '进行中' },
  { state: 'pending', label: '运营裁决', time: '' },
  { state: 'pending', label: '执行中', time: '' },
  { state: 'pending', label: '已关闭', time: '' },
]

/** 原型 IM 会话演示消息（IM 通道 M1 STUB，35 #23） */
const DEMO_MESSAGES = [
  { dir: 'in' as const, text: '您好，已收到您的投诉工单，正在核实相关情况，请稍候。' },
  { dir: 'out' as const, text: '好的，我这边补充几张现场照片，稍等。' },
  { dir: 'in' as const, text: '收到，证据已记录。取证完成后会进入裁决，结果将通过站内信通知您。' },
]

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

/** 跳转工单详情（C 端工单详情页，真实接口） */
function goDetail() {
  if (!createdTicketNo.value)
    return
  uni.navigateTo({ url: `/pages/ticket/detail?ticketNo=${createdTicketNo.value}` })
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

    <!-- 演示标注：进度六态与 IM 会话为原型示意（c-complaint.html），真实数据在工单详情页 -->
    <view class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">下方进度与会话为原型示意，提交后可到「工单详情」查看真实进度</text>
    </view>

    <EmptyState
      v-if="createdTicketNo"
      icon="check"
      text="投诉工单已提交"
      :subtext="`工单号 ${createdTicketNo}，客服将尽快受理；IM 会话通道尚未开放。`"
    >
      <template #action>
        <view class="empty-state__btn" hover-class="press-hover" :hover-stay-time="80" @tap="goDetail">
          <text>查看工单详情</text>
        </view>
      </template>
    </EmptyState>
    <template v-else>
      <LinkedOrderCard :order-no="orderNo" @change="handleChangeOrder" />

      <TypePicker v-model="selectedType" />

      <DescField v-model="desc" />

      <UploadGrid :uploads="uploads" @add="handleAddUpload" @remove="removeUpload" />

      <!-- 提交区 -->
      <view class="submit-bar">
        <view class="btn btn--primary" :aria-disabled="submitDisabled || submitting" hover-class="press-hover" :hover-stay-time="80" @tap="handleSubmit">
          <text>{{ submitting ? '提交中...' : '提交投诉' }}</text>
        </view>
      </view>

      <!-- 工单进度示意（六态 90-95）+ IM 会话流占位：原型静态区块 1:1（c-complaint.html） -->
      <template v-if="!createdTicketNo">
        <view class="divider">
          <text>工单进度示意（六态 90-95）</text>
        </view>
        <TicketProgress no="TK202610260001" status-label="双方举证" :nodes="DEMO_STEPS" />
        <TicketImCard :messages="DEMO_MESSAGES" @send="say('IM 会话 M1 为 STUB，后续版本接入')" />
      </template>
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

/* 演示角标条：与列表型页一致（favorites/footprint 等同款） */
.demo-bar {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-2xs) var(--space-sm);
  background: var(--color-paper-2);
  border-radius: var(--radius-2xs);
}

.demo-bar__tip {
  font-size: var(--text-2xs);
  color: var(--color-ink-2);
}
</style>
