<script lang="ts" setup>
import { computed, ref } from 'vue'
import { createTicket } from '@/api/ticket'
import LinkedOrderCard from './_components/linked-order-card.vue'
import TypePicker from './_components/type-picker.vue'
import DescField from './_components/desc-field.vue'
import UploadGrid from './_components/upload-grid.vue'
import ProgressCard from './_components/progress-card.vue'
import ImCard from './_components/im-card.vue'

defineOptions({ name: 'ComplaintPage' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '我要投诉',
  },
})

/* ============================================================
 * 心飞到家 · 我要投诉（投诉工单创建 / 六态进度 / IM 占位）
 * 1:1 复刻 docs/prototypes/c-complaint.html（结构 / 文案 / 素材）
 * 关联订单 / 类型单选 / 描述 / 附件 / 进度 / 会话流已拆到 ./_components/，
 * 页面只留校验、提交与工单数据。
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  // 原型 data-tip="返回上一页"（无 data-page）
  say('返回上一页')
}

const selectedType = ref('')
const desc = ref('')
const submitDisabled = computed(() => !(selectedType.value && desc.value.trim().length > 0))
// 防重复提交：工单接口调用期间锁定（54 报告 U-P1-10）
const submitting = ref(false)

/* 举证附件：初始一张，最多 9 张 */
const uploads = ref<{ src: string }[]>([{ src: '/static/proto/deals/deal-spine.jpg' }])

function handleAddUpload() {
  say('图片上传（演示流程）')
}

function removeUpload(index: number) {
  uploads.value.splice(index, 1)
  say('已删除该附件')
}

function handleChangeOrder() {
  say('更换关联订单')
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
    // 08 §5.27：title 必填，原型无独立标题输入 → 取所选类型名；关联订单为原型占位，不传
    await createTicket({
      ticketType: Number(selectedType.value),
      title: t?.name || '投诉工单',
      description: desc.value.trim(),
    })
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

function handleSend() {
  say('IM 会话暂未开放，后续版本接入')
}

/** 工单类型（提交时按 key 反查名称作为 title） */
const TICKET_TYPES = [
  { key: '1', name: '投诉工单' },
  { key: '2', name: '退款工单' },
  { key: '3', name: '紧急工单（安全/报警关联）' },
  { key: '4', name: '咨询工单' },
  { key: '5', name: '建议工单' },
]

/** 工单六态进度（演示态固定数据；接工单详情接口后由接口驱动） */
const progressNodes = [
  { state: 'done' as const, label: '投诉提交', time: '90 · 10-26 10:12' },
  { state: 'done' as const, label: '客服受理', time: '91 · 10-26 10:18' },
  { state: 'now' as const, label: '双方举证', time: '92 · 进行中' },
  { state: 'pending' as const, label: '运营裁决', time: '93' },
  { state: 'pending' as const, label: '执行中', time: '94' },
  { state: 'pending' as const, label: '已关闭', time: '95' },
]

const imMessages = [
  { dir: 'in' as const, text: '您好，已收到您的投诉工单，正在核实相关情况，请稍候。' },
  { dir: 'out' as const, text: '好的，我这边补充几张现场照片，稍等。' },
  { dir: 'in' as const, text: '收到，证据已记录。取证完成后会进入裁决，结果将通过站内信通知您。' },
]
</script>

<template>
  <view class="app">
    <text class="visually-hidden">我要投诉</text>

    <app-page-head title="我要投诉" @back="handleBack" />

    <LinkedOrderCard @change="handleChangeOrder" />

    <TypePicker v-model="selectedType" />

    <DescField v-model="desc" />

    <UploadGrid :uploads="uploads" @add="handleAddUpload" @remove="removeUpload" />

    <!-- 提交区 -->
    <view class="submit-bar">
      <view class="btn btn--primary" :aria-disabled="submitDisabled || submitting" @tap="handleSubmit" hover-class="press-hover" :hover-stay-time="80">
        <text>{{ submitting ? '提交中...' : '提交投诉' }}</text>
      </view>
    </view>

    <text class="divider">工单进度</text>

    <ProgressCard no="TK202610260001" status="双方举证" :nodes="progressNodes" />

    <ImCard :messages="imMessages" @send="handleSend" />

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

/* 提交按钮按压反馈（.btn 基类与交互口径由 controls.scss 唯一承载） */
.btn--primary:active {
  box-shadow: var(--shadow-btn-press);
}

@media (hover: hover) {
  .btn--primary:hover {
    box-shadow: var(--shadow-btn);
  }
}
</style>
