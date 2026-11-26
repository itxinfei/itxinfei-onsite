<script lang="ts" setup>
import { computed, ref } from 'vue'
import { createTicket } from '@/api/ticket'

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
 * 交互：类型单选 + 描述校验 + 举证上传/删除 + 提交 + 工单进度 + IM 占位
 * ============================================================ */

interface IType {
  key: string
  name: string
}

interface IUpload {
  src: string
}

interface IPgNode {
  state: 'done' | 'now' | 'pending'
  label: string
  time: string
}

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  // 原型 data-tip="返回上一页"（无 data-page）
  say('返回上一页')
}

const types: IType[] = [
  { key: '1', name: '投诉工单' },
  { key: '2', name: '退款工单' },
  { key: '3', name: '紧急工单（安全/报警关联）' },
  { key: '4', name: '咨询工单' },
  { key: '5', name: '建议工单' },
]

const selectedType = ref('')
const desc = ref('')

const descCount = computed(() => `${desc.value.length} 字`)
const descWarn = computed(() => desc.value.trim().length === 0)
const submitDisabled = computed(() => !(selectedType.value && desc.value.trim().length > 0))
// 防重复提交：工单接口调用期间锁定（54 报告 U-P1-10）
const submitting = ref(false)

function selectType(key: string) {
  selectedType.value = key
}

function onDescInput(e: any) {
  desc.value = e.detail?.value ?? ''
}

/* 举证附件：初始一张，最多 9 张 */
const uploads = ref<IUpload[]>([{ src: '/static/proto/deals/deal-spine.jpg' }])
const addVisible = computed(() => uploads.value.length < 9)

function handleAddUpload() {
  if (!addVisible.value) {
    say('举证附件最多 9 张')
    return
  }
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
  const t = types.find(x => x.key === selectedType.value)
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

const progressNodes: IPgNode[] = [
  { state: 'done', label: '投诉提交', time: '90 · 10-26 10:12' },
  { state: 'done', label: '客服受理', time: '91 · 10-26 10:18' },
  { state: 'now', label: '双方举证', time: '92 · 进行中' },
  { state: 'pending', label: '运营裁决', time: '93' },
  { state: 'pending', label: '执行中', time: '94' },
  { state: 'pending', label: '已关闭', time: '95' },
]

const imMessages = [
  { dir: 'in', text: '您好，已收到您的投诉工单，正在核实相关情况，请稍候。' },
  { dir: 'out', text: '好的，我这边补充几张现场照片，稍等。' },
  { dir: 'in', text: '收到，证据已记录。取证完成后会进入裁决，结果将通过站内信通知您。' },
]
</script>

<template>
  <view class="app">
    <text class="visually-hidden">我要投诉</text>

    <app-page-head title="我要投诉" @back="handleBack" />

    <!-- 关联订单卡 -->
    <section class="section section--panel" aria-label="关联订单">
      <view class="sec-label">
        <text>关联订单</text>
        <text class="sec-hint">自动带入</text>
      </view>
      <view class="linked-order">
        <view class="linked-order__cover">
          <image class="linked-order__cover-img" src="/static/proto/deals/deal-spine.jpg" mode="aspectFill" />
        </view>
        <view class="linked-order__body">
          <text class="linked-order__name">脊柱舒压 · 60 分钟</text>
          <text class="linked-order__no">XF202610210032</text>
        </view>
        <view class="icon-btn linked-order__arrow" aria-label="更换关联订单" @tap="handleChangeOrder" hover-class="press-hover" hover-stay-time="80">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="m9 6 6 6-6 6" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </view>
      </view>
    </section>

    <!-- 投诉类型单选 -->
    <section class="section section--panel" aria-label="投诉类型">
      <view class="sec-label">
        <text>投诉类型</text>
        <text class="req">*</text>
      </view>
      <view class="type-list" data-types>
        <view class="type-row" :aria-pressed="selectedType === '1'" @tap="selectType('1')" hover-class="press-hover" hover-stay-time="80">
          <view class="type-radio" aria-hidden="true" />
          <text class="type-row__name">投诉工单</text>
          <view class="type-row__icon">
            <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path d="M12 3l7 3v5c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6l7-3Z" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round" />
            </svg>
          </view>
        </view>
        <view class="type-row" :aria-pressed="selectedType === '2'" @tap="selectType('2')" hover-class="press-hover" hover-stay-time="80">
          <view class="type-radio" aria-hidden="true" />
          <text class="type-row__name">退款工单</text>
          <view class="type-row__icon">
            <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="1.6" />
              <path d="M12 7v10M9.5 9.5h4a1.5 1.5 0 0 1 0 3h-3a1.5 1.5 0 0 0 0 3h4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </view>
        </view>
        <view class="type-row" :aria-pressed="selectedType === '3'" @tap="selectType('3')" hover-class="press-hover" hover-stay-time="80">
          <view class="type-radio" aria-hidden="true" />
          <text class="type-row__name">紧急工单（安全/报警关联）</text>
          <view class="type-row__icon">
            <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path d="M12 8v5m0 3h.01M10.3 4.3 2.6 18a2 2 0 0 0 1.7 3h15.4a2 2 0 0 0 1.7-3L13.7 4.3a2 2 0 0 0-3.4 0Z" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </view>
        </view>
        <view class="type-row" :aria-pressed="selectedType === '4'" @tap="selectType('4')" hover-class="press-hover" hover-stay-time="80">
          <view class="type-radio" aria-hidden="true" />
          <text class="type-row__name">咨询工单</text>
          <view class="type-row__icon">
            <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="1.6" />
              <path d="M9.5 10a2.5 2.5 0 0 1 5 0c0 1.5-2.5 2-2.5 3.5M12 17h.01" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </view>
        </view>
        <view class="type-row" :aria-pressed="selectedType === '5'" @tap="selectType('5')" hover-class="press-hover" hover-stay-time="80">
          <view class="type-radio" aria-hidden="true" />
          <text class="type-row__name">建议工单</text>
          <view class="type-row__icon">
            <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path d="M4 7h16M4 7l1.5 13h13L20 7M9 11h6M9 14h4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </view>
        </view>
      </view>
    </section>

    <!-- 问题描述 -->
    <section class="section section--panel" aria-label="问题描述">
      <view class="sec-label">
        <text>问题描述</text>
        <text class="req">*</text>
      </view>
      <view class="desc-area">
        <textarea class="input" placeholder="请描述具体情况，便于我们更快定位并处理您的问题…" :value="desc" @input="onDescInput" />
        <view class="desc-count">
          <text :class="{ 'is-warn': descWarn }">{{ descCount }}</text>
          <text>请如实描述，勿包含个人隐私信息</text>
        </view>
      </view>
    </section>

    <!-- 举证附件 -->
    <section class="section section--panel" aria-label="举证附件">
      <view class="sec-label">
        <text>举证附件</text>
        <text class="sec-hint">最多 9 张 · JPG/PNG ≤10MB</text>
      </view>
      <view class="upload-grid" data-uploads>
        <view v-for="(upload, index) in uploads" :key="index" class="upload-tile">
          <image class="upload-tile__img" :src="upload.src" mode="aspectFill" />
          <view class="upload-tile__del" aria-label="删除该附件" @tap="removeUpload(index)" hover-class="press-hover" hover-stay-time="80">
            <image class="icon" src="/static/proto/icons/i-close-w.svg" mode="aspectFit" />
          </view>
        </view>
        <view v-if="addVisible" class="upload-tile upload-tile--add" aria-label="上传举证图片（JPG/PNG，单张 ≤10MB）" @tap="handleAddUpload" hover-class="press-hover" hover-stay-time="80">
          <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <rect x="3" y="5" width="18" height="14" rx="2" stroke="currentColor" stroke-width="1.6" />
            <circle cx="9" cy="10" r="1.6" stroke="currentColor" stroke-width="1.6" />
            <path d="M4 17l4.5-4 3 2.5L15 12l5 5" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </view>
      </view>
    </section>

    <!-- 提交区 -->
    <view class="submit-bar">
      <view class="btn btn--primary" :aria-disabled="submitDisabled || submitting" @tap="handleSubmit" hover-class="press-hover" hover-stay-time="80">
        <text>{{ submitting ? '提交中...' : '提交投诉' }}</text>
      </view>
    </view>

    <!-- 工单详情六态进度示意 -->
    <text class="divider">工单进度</text>
    <section class="progress-card" aria-label="工单进度">
      <view class="progress-head">
        <text class="progress-head__title">工单 #TK202610260001</text>
        <text class="tag tag--warn">双方举证</text>
      </view>
      <view class="progress-track">
        <view
          v-for="(node, index) in progressNodes"
          :key="index"
          class="pg-node"
          :class="`is-${node.state}`"
        >
          <view v-if="index < progressNodes.length - 1" class="pg-node__rail" aria-hidden="true" />
          <view class="pg-dot">
            <image v-if="node.state === 'done'" class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
          </view>
          <view class="pg-body">
            <text class="pg-body__label">{{ node.label }}</text>
            <text class="pg-body__time">{{ node.time }}</text>
          </view>
        </view>
      </view>
    </section>

    <!-- IM 会话流占位 -->
    <section class="im-card" aria-label="IM 会话流">
      <view class="im-head">
        <view class="avatar" aria-hidden="true">
          <image src="/static/proto/avatars/avatar-w1.jpg" mode="aspectFill" />
        </view>
        <view>
          <text class="im-head__name">心飞客服 · 工单专员</text>
          <text class="im-head__meta">首响 SLA 内 · 在线</text>
        </view>
      </view>
      <view class="im-flow">
        <view
          v-for="(msg, index) in imMessages"
          :key="index"
          class="im-bubble"
          :class="msg.dir === 'out' ? 'im-bubble--out' : 'im-bubble--in'"
        >
          <text>{{ msg.text }}</text>
        </view>
      </view>
      <view class="im-foot">
        <input class="input" type="text" placeholder="输入消息…" aria-label="会话输入">
        <view class="btn btn--primary" aria-disabled="true" @tap="handleSend" hover-class="press-hover" hover-stay-time="80">
          <text>发送</text>
        </view>
      </view>
    </section>

    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · 我要投诉 · 口径来源 docs/prototypes/c-complaint.html <style> 21-90 行
 * 共享类（.section--panel / .sec-label / .req / .sec-hint / .icon-btn / .input /
 * textarea.input / .upload-grid / .upload-tile / .upload-tile--add / .upload-tile__img /
 * .upload-tile__del / .submit-bar / .btn--primary / .tag--warn / .avatar）见全局样式。 */

/* 共享层顺序缺陷：.section（style/app-shell.scss:1090）在 .section--panel（:210）之后，
 * 同优先级下 .section 的 padding-inline: --page-gutter(12) 覆盖 .section--panel 简写的 16；
 * 原型 app.css 中 .section--panel 定义在后（379/380 行），内容为 16。此处按原型口径补回。 */
.section--panel {
  padding-inline: var(--space-md);
}

/* 关联订单卡 */
.linked-order {
  margin-top: var(--space-sm);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.linked-order__cover {
  position: relative;
  flex: none;
  width: var(--geo-linked-order-cover);
  height: var(--geo-linked-order-cover);
  border-radius: var(--radius-sm);
  overflow: hidden;
  background: var(--color-accent-soft);
}

.linked-order__cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.linked-order__body {
  flex: 1;
  min-width: 0;
}

.linked-order__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.linked-order__no {
  display: block;
  margin-top: var(--space-3xs);
  font-family: var(--font-num);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.linked-order__arrow {
  color: var(--color-muted);
}

/* 投诉类型单选 */
.type-list {
  margin-top: var(--space-sm);
  display: flex;
  flex-direction: column;
}

.type-row {
  position: relative;
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--space-sm);
  border: 0;
  background: transparent;
  cursor: pointer;
}

.type-row + .type-row {
  border-top: 1px solid var(--color-rule);
}

.type-row::before {
  content: '';
  position: absolute;
  left: 0;
  top: var(--space-xs);
  bottom: var(--space-xs);
  width: 3px;
  border-radius: var(--radius-pill);
  background: transparent;
  transition: background-color var(--dur-micro) var(--ease-out);
}

.type-row[aria-pressed='true']::before {
  background: var(--color-accent);
}

.type-radio {
  flex: none;
  display: grid;
  place-items: center;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 1.6px solid var(--color-rule-strong);
  background: var(--color-paper);
  transition: border-color var(--dur-micro) var(--ease-out);
}

.type-row[aria-pressed='true'] .type-radio {
  border-color: var(--color-accent);
}

.type-row[aria-pressed='true'] .type-radio::after {
  content: '';
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: var(--color-accent);
}

.type-row__name {
  flex: 1;
  min-width: 0;
  font-size: var(--text-md);
  color: var(--color-ink);
}

.type-row[aria-pressed='true'] .type-row__name {
  color: var(--color-accent-deep);
  font-weight: 600;
}

.type-row__icon {
  color: var(--color-muted);
}

.type-row__icon svg {
  /* 原型 base.css 全局 svg{display:block}；项目未引入该条，内联 svg 会占行盒高度 */
  display: block;
  width: 18px;
  height: 18px;
}

/* 问题描述 */
.desc-area {
  margin-top: var(--space-sm);
}

.desc-area .input {
  /* uni-textarea 框架默认 height:150px，按原型 min-height:96px 显式收敛 */
  height: 96px;
  min-height: 96px;
  padding: var(--space-sm);
  resize: none;
}

/* 原型 textarea 为浏览器默认 inline-block：与下方 .desc-count 之间多出 strut 基线间隙（约 6px），
 * uni-textarea 框架的 display:block 会吃掉这段间隙，此处还原 inline-block 基准。 */
.desc-area :deep(uni-textarea) {
  display: inline-block;
  /* 组件内部为块级包裹，inline-block 基线会落到内部行盒；置 hidden 使基线回落到
   * 下外边距边缘（同浏览器原生 textarea），复现原型 strut 基线间隙 */
  overflow: hidden;
}

.desc-count {
  margin-top: var(--space-2xs);
  display: flex;
  justify-content: space-between;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.desc-count .is-warn {
  color: var(--color-warn-text);
}

/* 举证附件加号图标 */
.upload-tile--add svg {
  width: 26px;
  height: 26px;
}

/* 分隔标题 */
.divider {
  margin: var(--space-sm) var(--page-gutter) 0;
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  color: var(--color-muted);
  font-size: var(--text-sm);
  font-weight: 600;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--color-rule);
}

/* 工单六态进度 */
.progress-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.progress-head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.progress-head__title {
  /* 原型为 h2，走 base.css 标题行高/字距；text 不继承，显式补齐 */
  line-height: var(--leading-tight);
  letter-spacing: var(--tracking-display);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.progress-head .tag--warn {
  margin-left: auto;
}

.progress-track {
  margin-top: var(--space-lg);
  display: flex;
  flex-direction: column;
  gap: 0;
}

.pg-node {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: var(--space-sm);
}

.pg-node__rail {
  position: absolute;
  left: 11px;
  top: 24px;
  bottom: -20px;
  width: 2px;
  background: var(--color-rule);
}

.pg-dot {
  position: relative;
  z-index: 1;
  flex: none;
  display: grid;
  place-items: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: var(--color-paper-3);
  border: 2px solid var(--color-rule-strong);
  color: var(--color-muted);
}

.pg-dot .icon {
  width: 11px;
  height: 11px;
}

.pg-node.is-done .pg-dot {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: var(--color-on-accent);
}

.pg-node.is-now .pg-dot {
  background: var(--color-accent);
  border-color: var(--color-accent);
  color: var(--color-on-accent);
  box-shadow: 0 0 0 4px var(--color-accent-soft);
}

.pg-body {
  flex: 1;
  min-width: 0;
  padding-top: 1px;
}

.pg-body__label {
  display: block;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-deep);
}

.pg-node.is-pending .pg-body__label {
  color: var(--color-muted);
  font-weight: 500;
}

.pg-body__time {
  /* 原型为行内 span：行盒高度取父级 strut（body 1.6×16=25.6），非 2xs 行高 */
  font-family: var(--font-num);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

/* IM 会话流 */
.im-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.im-head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.im-head .avatar {
  width: 36px;
  height: 36px;
}

.im-head__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.im-head__meta {
  /* 原型为行内 span：行盒高度取父级 strut（body 1.6×16=25.6），非 xs 行高 */
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.im-flow {
  margin-top: var(--space-md);
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.im-bubble {
  max-width: 78%;
  padding: var(--space-sm) var(--space-md);
  border-radius: var(--radius-card);
  font-size: var(--text-sm);
  line-height: 1.5;
}

.im-bubble--in {
  align-self: flex-start;
  background: var(--color-paper-2);
  color: var(--color-ink);
  border-bottom-left-radius: var(--radius-2xs);
}

.im-bubble--out {
  align-self: flex-end;
  background: var(--color-accent);
  color: var(--color-on-accent);
  border-bottom-right-radius: var(--radius-2xs);
}

.im-foot {
  margin-top: var(--space-md);
  display: flex;
  gap: var(--space-sm);
}

.im-foot .input {
  flex: 1;
}

.im-foot .btn {
  flex: none;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：关联订单 / 类型 / 描述 / 附件 / 进度 / 会话各区块加载即错峰轻升（仅一次）。
 * 点按反馈：类型行、上传区、按钮、关联订单箭头按下微缩，过渡走令牌。 */
@keyframes cp-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > .section--panel,
.app > .progress-card,
.app > .im-card {
  animation: cp-rise var(--dur-long) var(--ease-out) both;
}

.app > .section--panel:nth-of-type(1) {
  animation-delay: 0ms;
}
.app > .section--panel:nth-of-type(2) {
  animation-delay: 60ms;
}
.app > .section--panel:nth-of-type(3) {
  animation-delay: 120ms;
}
.app > .section--panel:nth-of-type(4) {
  animation-delay: 180ms;
}
.app > .progress-card {
  animation-delay: 240ms;
}
.app > .im-card {
  animation-delay: 300ms;
}

.type-row {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    background-color: var(--color-paper-2);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    background-color: var(--color-paper-2);
    transform: scale(0.99);
  }
}

.upload-tile--add,
.upload-tile__del {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    background-color: var(--color-accent-soft);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.9);
  }
}

.icon-btn,
.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    transform: translateY(-1px);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.94);
  }
}

.btn--primary:hover {
  box-shadow: var(--shadow-btn);
}

.btn--primary:active {
  box-shadow: var(--shadow-btn-press);
}
</style>
