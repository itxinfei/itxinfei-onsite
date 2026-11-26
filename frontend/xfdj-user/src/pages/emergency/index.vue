<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import {
  deleteEmergencyContact,
  getCurrentTrip,
  getEmergencyContacts,
  RELATIONSHIP_MAP,
  setDefaultEmergencyContact,
  shareTrip,
} from '@/api/safety'
import type { IEmergencyContact } from '@/api/safety'
import { errorMessage, getGps } from '@/utils/safety'

defineOptions({ name: 'EmergencyPage' })

definePage({
  style: {
    navigationBarTitleText: '紧急联系人',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · G2 紧急联系人管理（C 端）
 * 1:1 复刻 docs/prototypes/c-emergency-contact.html（结构 / 文案 / 素材）
 * 样式来源：c-emergency-contact.html <style>（逐字）+ app.css 共享类
 * 图标：#i-54（圆圈感叹）无同名文件 → i-complaint-ink2.svg；
 *       #i-55（盾牌）无同名文件 → i-guarantee-insurance-muted.svg；
 *       #i-45（加号）无同名文件 → i-plus-accent.svg
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

interface Contact {
  id: string
  name: string
  rel: string
  phone: string
  isDefault: boolean
  avatar: string
}

/* 示例联系人（接口无数据时回退，保持原型观感） */
const fallback = ref<Contact[]>([
  { id: '1', name: '王芳', rel: '母亲', phone: '138****1234', isDefault: true, avatar: '/static/proto/avatars/avatar-w1.jpg' },
  { id: '2', name: '李雷', rel: '朋友', phone: '139****5678', isDefault: false, avatar: '/static/proto/avatars/avatar-w2.jpg' },
])

/** 真实联系人（08 §5.28） */
const remote = ref<Contact[]>([])
const usingRemote = ref(false)

const AVATARS = ['/static/proto/avatars/avatar-w1.jpg', '/static/proto/avatars/avatar-w2.jpg']

function toContact(c: IEmergencyContact, i: number): Contact {
  return {
    id: c.id,
    name: c.contactName,
    rel: RELATIONSHIP_MAP[c.relationship] || '其他',
    phone: c.mobileMasked,
    isDefault: c.isDefault === 1,
    // 后端不下发头像，延用原型头像位（UI 占位，不新增字段）
    avatar: AVATARS[i % AVATARS.length],
  }
}

const source = computed(() => (usingRemote.value ? remote.value : fallback.value))
const isFull = computed(() => source.value.length >= 3)

/** 进行中行程（08 §5.28 current-trip）：状态域 status∈[2,5] 内才允许一键报警/行程分享 */
const hasTrip = ref(false)

async function loadContacts() {
  try {
    const list = await getEmergencyContacts()
    if (list?.length) {
      remote.value = list.map(toContact)
      usingRemote.value = true
    }
  }
  catch (e) {
    console.error('加载紧急联系人失败:', e)
  }
  try {
    hasTrip.value = !!(await getCurrentTrip())
  }
  catch (e) {
    // 未登录/无进行中订单均按不可用处理，后端仍会二次校验状态域
    hasTrip.value = false
    console.error('加载当前行程失败:', e)
  }
}

onLoad(loadContacts)

/* 设为默认（1 条默认，互斥；接口失败回退本地态） */
async function setDefault(id: string) {
  if (!usingRemote.value) {
    fallback.value.forEach((c) => {
      c.isDefault = c.id === id
    })
    say('已设为默认联系人')
    return
  }
  try {
    await setDefaultEmergencyContact(id)
    await loadContacts()
    say('已设为默认联系人')
  }
  catch (e) {
    console.error('设为默认联系人失败:', e)
  }
}

/** 删除（默认联系人需二次确认：删除后报警短信无默认接收人） */
async function handleDelete(c: Contact) {
  if (!usingRemote.value) {
    say('删除默认联系人需二次确认：删除后报警短信无默认接收人')
    return
  }
  try {
    await uni.showModal({
      title: '删除联系人',
      content: c.isDefault
        ? '该联系人为默认接收人，删除后报警短信将无默认接收人，确认删除？'
        : `确认删除「${c.name}」？`,
    })
  }
  catch {
    return
  }
  try {
    await deleteEmergencyContact(c.id)
    await loadContacts()
    say('已删除')
  }
  catch (e) {
    console.error('删除联系人失败:', e)
  }
}

function handleAdd() {
  if (source.value.length >= 3) {
    say('最多 3 位，请先删除')
    return
  }
  say('联系人表单暂未开放')
}

/** 行程分享（08 §5.28 share-trip）：推送当前行程给默认联系人，间隔 300s */
async function handleShareTrip() {
  if (!hasTrip.value) {
    say('当前无进行中的订单，无可分享的行程')
    return
  }
  try {
    const resp = await shareTrip(await getGps())
    say(resp.message)
  }
  catch (e) {
    console.error('行程分享失败:', e)
    say(errorMessage(e, '行程分享失败，请稍后重试'))
  }
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">紧急联系人</text>
    <app-page-head title="紧急联系人" />

    <view class="limit-note">
      <image class="icon" src="/static/proto/icons/i-complaint-ink2.svg" mode="aspectFit" />
      最多可添加 3 位紧急联系人，其中须有 1 位默认联系人
    </view>

    <!-- 联系人列表 -->
    <view class="contact-list">
      <view
        v-for="c in source"
        :key="c.id"
        class="contact-card"
        :class="{ 'is-default': c.isDefault }"
      >
        <view class="contact-card__top">
          <view class="contact-card__avatar">
            <image :src="c.avatar" mode="aspectFill" />
          </view>
          <view>
            <view class="contact-card__name">
              {{ c.name }} · {{ c.rel }}
              <view v-if="c.isDefault" class="contact-card__default">
                <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
                <text>默认</text>
              </view>
            </view>
            <view class="contact-card__rel">
              {{ c.isDefault ? '默认联系人' : '紧急联系人' }}
            </view>
          </view>
        </view>
        <view class="contact-card__phone">
          {{ c.phone }}
        </view>
        <view class="contact-card__actions">
          <view class="btn btn--sm" @tap="say('联系人表单暂未开放')">
            <text>编辑</text>
          </view>
          <view class="btn btn--sm" :class="{ 'btn--quiet': c.isDefault }" @tap="setDefault(c.id)">
            <text>{{ c.isDefault ? '已是默认' : '设为默认' }}</text>
          </view>
          <view class="btn btn--sm btn--danger" @tap="handleDelete(c)">
            <text>删除</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 新增联系人 -->
    <view class="add-btn" :class="{ 'is-disabled': isFull }" @tap="handleAdd">
      <image class="icon" src="/static/proto/icons/i-plus-accent.svg" mode="aspectFit" />
      添加联系人
    </view>

    <!-- 空态 -->
    <view v-if="source.length === 0" class="empty-state">
      <image src="/static/proto/icons/i-16.svg" mode="aspectFit" />
      <view>添加紧急联系人，关键时刻自动通知</view>
      <view class="btn btn--primary" @tap="say('新增第 4 位联系人将被后端拒绝：最多 3 位')">
        <text>添加联系人</text>
      </view>
    </view>

    <!-- 说明 -->
    <view class="info-note">
      <image class="icon" src="/static/proto/icons/i-complaint-ink2.svg" mode="aspectFit" />
      <text>默认联系人用于一键报警短信与行程分享；手机号加密存储，仅展示姓名与尾号</text>
    </view>

    <!-- 安全操作（一键报警走共享组件：长按 3s + 后端冷却双防，08 §5.28） -->
    <view class="safe-stack">
      <SosButton class="sos-btn" :disabled="!hasTrip" :toast="say">
        <image class="icon" src="/static/proto/icons/i-guarantee-insurance-muted.svg" mode="aspectFit" />
        一键报警
      </SosButton>
      <view class="share-btn" :class="{ 'is-disabled': !hasTrip }" @tap="handleShareTrip">
        <image class="icon" src="/static/proto/icons/i-share.svg" mode="aspectFit" />
        行程分享
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 口径：docs/prototypes/c-emergency-contact.html <style> 逐字（svg → uni image）。 */

/* 顶栏 */
.head-count {
  display: inline-flex;
  align-items: center;
  height: 28px;
  padding: 0 var(--space-sm);
  flex: none;
  border-radius: var(--radius-pill);
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
  font-family: var(--font-num);
  font-size: var(--text-sm);
  font-weight: 700;
}

/* 上限提示条 */
.limit-note {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-xs) var(--space-sm);
  border-radius: var(--radius-xs);
  background: var(--color-warn-soft);
  color: var(--color-warn-text);
  font-size: var(--text-xs);
}

.limit-note image {
  width: 14px;
  height: 14px;
  flex: none;
}

/* 联系人列表 */
.contact-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--page-gutter) 0;
}

.contact-card {
  position: relative;
  overflow: hidden;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.contact-card.is-default {
  padding-left: calc(var(--space-md) + 6px);
}

.contact-card.is-default::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: var(--color-accent);
}

.contact-card__top {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.contact-card__avatar {
  flex: none;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  overflow: hidden;
  background: var(--color-accent-mid);

  image {
    display: block;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.contact-card__name {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.contact-card__rel {
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.contact-card__default {
  display: inline-flex;
  flex: none;
  align-items: center;
  gap: var(--space-2xs);
  height: 24px;
  padding: 0 var(--space-xs);
  border-radius: var(--radius-pill);
  background: var(--color-accent);
  color: var(--color-on-accent);
  font-size: var(--text-2xs);
  font-weight: 700;

  image {
    width: 12px;
    height: 12px;
  }
}

.contact-card__phone {
  margin-top: var(--space-sm);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
  font-family: var(--font-num);
  letter-spacing: 0.02em;
}

.contact-card__actions {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.contact-card__actions .btn {
  flex: 1;
  min-width: 0;
  min-height: 34px;
  font-size: var(--text-sm);
}

/* 新增按钮 */
.add-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-xs);
  /* 原型是 <button>，UA 的 shrink-to-fit 让 width:auto 收到内容宽（122px）；
   * vue 用 view（块级）会撑满 366px，此处显式 fit-content 还原 1:1。 */
  width: fit-content;
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-sm);
  border: 1px dashed var(--color-rule-strong);
  border-radius: var(--radius-card);
  background: transparent;
  color: var(--color-accent-ink);
  font-size: var(--text-md);
  font-weight: 600;

  image {
    width: 18px;
    height: 18px;
  }
}

.add-btn.is-disabled {
  color: var(--color-muted);
  border-color: var(--color-rule);
  background: var(--color-paper-2);
}

/* 说明条 */
.info-note {
  display: flex;
  align-items: flex-start;
  gap: var(--space-2xs);
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-xs) var(--space-sm);
  border-radius: var(--radius-xs);
  background: var(--color-paper-2);
  color: var(--color-ink-2);
  font-size: var(--text-xs);
  line-height: 1.5;

  image {
    flex: none;
    margin-top: var(--space-3xs);
    width: 14px;
    height: 14px;
    color: var(--color-accent-deep);
  }
}

/* 安全操作区 */
.safe-stack {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--page-gutter) var(--space-lg);
}

.sos-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-xs);
  width: 100%;
  min-height: 52px;
  border: 0;
  border-radius: var(--radius-card);
  background: var(--color-alert);
  color: var(--color-ink-inverse);
  font-size: var(--text-md);
  font-weight: 700;
  box-shadow: 0 6px 18px -8px oklch(60% 0.18 33 / 0.55);

  image {
    width: 20px;
    height: 20px;
  }
}

.share-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-xs);
  width: 100%;
  min-height: 46px;
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-card);
  background: var(--color-paper);
  color: var(--color-ink);
  font-size: var(--text-md);
  font-weight: 600;

  image {
    width: 18px;
    height: 18px;
  }
}

/* 无进行中行程（状态域外）置灰，口径同 SosButton */
.share-btn.is-disabled {
  opacity: 0.5;
}

/* 空态（原型内联 svg → uni image，尺寸沿用 app.css .empty-state svg） */
.empty-state image {
  width: 72px;
  height: 72px;
  color: var(--color-rule);
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：提示条 / 联系人列表 / 新增 / 说明 / 安全操作加载即错峰轻升（仅一次）。
 * 点按反馈：联系人卡、按钮、新增、报警与分享按下微缩，过渡走令牌。 */
@keyframes em-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > .limit-note,
.app > .contact-list,
.app > .add-btn,
.app > .info-note,
.app > .safe-stack {
  animation: em-rise var(--dur-long) var(--ease-out) both;
}

.app > .limit-note {
  animation-delay: 0ms;
}
.app > .contact-list {
  animation-delay: 50ms;
}
.app > .add-btn {
  animation-delay: 110ms;
}
.app > .info-note {
  animation-delay: 170ms;
}
.app > .safe-stack {
  animation-delay: 230ms;
}

.contact-card {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.985);
    box-shadow: var(--shadow-lift);
  }
}

.btn,
.add-btn,
.sos-btn,
.share-btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
  }
}

.sos-btn:active {
  box-shadow: 0 3px 10px -6px oklch(60% 0.18 33 / 0.55);
}
</style>
