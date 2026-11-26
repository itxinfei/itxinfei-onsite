<script lang="ts" setup>
import { ref } from 'vue'

defineOptions({ name: 'NightRulePage' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '预约下单',
  },
})

/* ============================================================
 * 心飞到家 · 夜间服务规则校验（强制二选一模态）
 * 1:1 复刻 docs/prototypes/c-night-rule.html（结构 / 文案 / 素材）
 * 交互：加载即显示弹层；关闭 / 改约白天 隐藏弹层；继续预约 提示
 * 注：原型按钮为 <button>，uni-app 用 <view> 不可聚焦，焦点圈定未复刻（见交付说明）
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

/* 弹层默认隐藏（对齐原型：本页为弹窗触发页，点击入口才弹出）；关闭/改约白天隐藏 */
const modalVisible = ref(false)

function openModal() {
  modalVisible.value = true
}

function closeModal() {
  modalVisible.value = false
}

function handleClose() {
  closeModal()
  say('已返回时段选择')
}

function handleDaytime() {
  closeModal()
  say('已返回时段选择，请改约白天时段')
}

function handleContinue() {
  say('夜间服务已确认，按平台夜间规则加收并继续下单')
}

function handleBack() {
  uni.navigateBack({
    fail: () => uni.switchTab({ url: '/pages/index/index' }),
  })
}

const slots = [
  { label: '21:00', night: false },
  { label: '21:30', night: false },
  { label: '22:00', night: false },
  { label: '22:30', night: true },
  { label: '23:00', night: false },
  { label: '23:30', night: false },
  { label: '00:00', night: false },
  { label: '00:30', night: false },
]
</script>

<template>
  <view class="app">
    <text class="visually-hidden">预约下单</text>

    <!-- 背景：预约下单页缩略示意（被遮罩压暗，非交互区） -->
    <view class="bg-book" aria-hidden="true">
      <header class="page-head page-head--bare">
        <view class="head-row">
          <text class="head-back" @tap="handleBack" hover-class="press-hover" :hover-stay-time="80">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path d="m14 5-7 7 7 7" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </text>
          <text class="head-title">预约下单</text>
        </view>
      </header>

      <view class="bg-tech">
        <view class="avatar">
          <image src="/static/proto/avatars/tech-senior.jpg" mode="aspectFill" />
        </view>
        <view>
          <text class="bg-tech__name">张小芳 · 肩颈疏通</text>
          <text class="bg-tech__meta">4.9 分 · 8 年经验 · 距您 800 m</text>
        </view>
      </view>

      <view class="bg-slots">
        <text class="bg-slots__label">上门时间 · 今天 11 月 15 日</text>
        <view class="bg-slots__grid">
          <text
            v-for="(slot, index) in slots"
            :key="index"
            class="bg-slot"
            :class="{ 'is-night-on': slot.night }"
          >
            {{ slot.label }}
          </text>
        </view>
      </view>

      <view class="bg-fee">
        <text>项目费</text>
        <text class="bg-fee__price">¥218</text>
      </view>
    </view>

    <!-- 弹窗触发入口（对齐原型：本页为触发页，点击后弹出夜间服务提示） -->
    <view class="night-trigger">
      <text class="night-trigger__hint">本页为弹窗触发页 · 预约时段落入 22:00-09:00 时弹出夜间服务提示</text>
      <view class="btn btn--primary night-trigger__btn" @tap="openModal" hover-class="press-hover" :hover-stay-time="80">
        <text>查看夜间服务提示</text>
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>

  <!-- 模态：夜间服务提示 -->
  <view v-if="modalVisible" class="modal-scrim" aria-hidden="true" />
  <view
    v-if="modalVisible"
    class="modal"
    role="dialog"
    aria-modal="true"
    aria-labelledby="nightRuleTitle"
  >
    <view class="modal__head">
      <text class="modal__moon" aria-hidden="true">
        <svg viewBox="0 0 24 24" fill="none">
          <path d="M20.5 14.3A8.5 8.5 0 0 1 9.7 3.5a8.5 8.5 0 1 0 10.8 10.8Z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" />
        </svg>
      </text>
      <text id="nightRuleTitle" class="modal__title">夜间服务提示</text>
      <view class="modal__close head-icon head-icon--chip" aria-label="关闭弹窗" @tap="handleClose" hover-class="press-hover" :hover-stay-time="80">
        <image class="icon" src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" />
      </view>
    </view>

    <view class="modal__body">
      <view class="modal__row">
        <text class="modal__ic" aria-hidden="true">
          <svg viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="1.6" />
            <path d="M12 7.5V12l3 2" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" />
          </svg>
        </text>
        <view>
          <text class="modal__text">订单时间 <text class="modal__em">22:30-00:30</text>，处于<text class="modal__em">夜间服务时段</text>（22:00-09:00）。</text>
        </view>
      </view>

      <text class="modal__text">夜间服务需额外加收<text class="modal__em">夜间服务费</text>，按平台夜间规则收取，用于夜间安全运营与报警响应。</text>

      <text class="modal__fee">夜间加收：<text class="modal__fee-em">按平台夜间规则加收</text>，金额以下单试算为准</text>

      <view class="modal__div" aria-hidden="true" />

      <view class="modal__note" @tap="say('夜间服务期间一键报警全程可用，平台夜间安全值班已就位')" hover-class="press-hover" :hover-stay-time="80">
        <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d="M12 3 4 6v6c0 4.2 3.1 7.3 8 9 4.9-1.7 8-4.8 8-9V6l-8-3Z" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" />
          <path d="m9.2 11.8 2 2 3.6-4" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
        <text class="modal__note-text">夜间一键报警服务期间全程可用 · 平台夜间值班就位</text>
      </view>
    </view>

    <view class="modal__foot">
      <view class="btn" @tap="handleDaytime" hover-class="press-hover" :hover-stay-time="80">
        <text>改约白天</text>
      </view>
      <view class="btn btn--primary" @tap="handleContinue" hover-class="press-hover" :hover-stay-time="80">
        <text>继续预约</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · 夜间服务规则校验 · 口径来源 docs/prototypes/c-night-rule.html <style> 16-65 行
 * 共享类（.app / .page-head--bare / .head-row / .head-back / .head-title / .head-icon /
 * .avatar / .btn / .btn--primary）见全局样式。 */

/* ============ 背景：下单页缩略示意（被遮罩压暗，非交互区） ============ */
.bg-book {
  padding-bottom: var(--space-xl);
}

/* 技师行 */
.bg-tech {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin: var(--space-md) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.bg-tech .avatar {
  width: 44px;
  height: 44px;
  overflow: hidden;
}

.bg-tech .avatar :deep(uni-image) {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.bg-tech__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.bg-tech__meta {
  /* 原型为行内 span：行盒高度取父级 strut（body 1.6×16=25.6），非 xs 行高 */
  font-size: var(--text-xs);
  color: var(--color-muted);
}

/* 时段网格缩略（22:30 为选中夜间格） */
.bg-slots {
  margin: var(--space-sm) var(--page-gutter) 0;
}

.bg-slots__label {
  display: block;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-2);
  margin-bottom: var(--space-xs);
}

.bg-slots__grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-xs);
}

.bg-slot {
  height: 40px;
  display: grid;
  place-items: center;
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-xs);
  background: var(--color-paper);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-2);
}

.bg-slot.is-night-on {
  border-color: var(--color-alert);
  background: var(--color-alert-soft);
  color: var(--color-alert-text);
}

/* 费用行缩略 */
.bg-fee {
  margin: var(--space-sm) var(--page-gutter) 0;
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.bg-fee__price {
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-alert);
}

/* ============ 弹窗触发入口（原型 .night-trigger） ============ */
.night-trigger {
  padding: var(--space-md) var(--page-gutter) var(--space-xl);
}

.night-trigger__hint {
  margin-bottom: var(--space-xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.night-trigger__btn {
  width: 100%;
}

/* ============ 模态遮罩 + 弹窗 ============ */
.modal-scrim {
  position: fixed;
  inset: 0;
  z-index: var(--z-modal);
  background: oklch(22% 0.02 260 / 0.58);
  backdrop-filter: blur(1px);
}

.modal {
  position: fixed;
  left: 50%;
  top: 50%;
  z-index: calc(var(--z-modal) + 1);
  transform: translate(-50%, -50%);
  width: min(340px, calc(100vw - 40px));
  padding: 0;
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-lift);
  animation: modalIn var(--dur-long) var(--ease-out) both;
}

@keyframes modalIn {
  from {
    opacity: 0;
    transform: translate(-50%, -46%) scale(0.96);
  }
  to {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1);
  }
}

@media (prefers-reduced-motion: reduce) {
  .modal {
    animation: none;
  }
}

.modal__head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md) var(--space-md) var(--space-xs);
}

.modal__moon {
  display: grid;
  place-items: center;
  flex: none;
  width: 34px;
  height: 34px;
  border-radius: var(--radius-sm);
  background: var(--color-accent-soft-2);
  color: var(--color-accent-ink);
}

.modal__moon svg {
  width: 20px;
  height: 20px;
}

.modal__title {
  /* 原型为 h2，走 base.css 标题行高/字距；text 不继承，显式补齐 */
  line-height: var(--leading-tight);
  letter-spacing: var(--tracking-display);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink-deep);
}

/* 原型 .modal__close 为 .head-icon 的 chip 变体（page-head 之外，局部声明） */
.head-icon--chip {
  margin-left: auto;
  background: var(--color-paper-3);
}

.modal__close .icon {
  width: 14px;
  height: 14px;
}

.modal__body {
  padding: var(--space-xs) var(--space-md) var(--space-md);
}

.modal__text {
  display: block;
  font-size: var(--text-md);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

.modal__em {
  font-weight: 700;
  color: var(--color-ink-deep);
}

.modal__row {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-top: var(--space-sm);
}

.modal__row .modal__ic {
  flex: none;
  margin-top: 3px;
  color: var(--color-warn);
}

.modal__row .modal__ic svg {
  width: 16px;
  height: 16px;
}

.modal__fee {
  display: block;
  margin-top: var(--space-sm);
  padding: var(--space-sm) var(--space-md);
  border-radius: var(--radius-sm);
  background: var(--color-accent-soft-2);
  /* 原型 .modal__body p（0,1,1）覆盖 .modal__fee（0,1,0）：字号/行高/颜色取 14·1.6·ink-2 */
  color: var(--color-ink-2);
  font-size: var(--text-md);
  line-height: var(--leading-body);
  font-weight: 600;
}

.modal__fee-em {
  color: var(--color-alert);
}

.modal__div {
  margin: var(--space-sm) 0;
  border: 0;
  height: 1px;
  background: var(--color-rule);
}

.modal__note {
  display: flex;
  align-items: flex-start;
  gap: var(--space-2xs);
  padding: var(--space-xs) var(--space-sm);
  border-radius: var(--radius-xs);
  background: var(--color-paper-2);
  color: var(--color-ink-2);
  font-size: var(--text-xs);
  line-height: 1.5;
}

.modal__note svg {
  flex: none;
  margin-top: var(--space-3xs);
  width: 14px;
  height: 14px;
  color: var(--color-accent-deep);
}

.modal__foot {
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
  padding: 0 var(--space-md) var(--space-md);
}

.modal__foot .btn {
  width: 100%;
  min-height: 44px;
  font-size: var(--text-md);
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 模态入场已由 .modal 的 modalIn 承担（含 reduced-motion 兜底）；
 * 点按反馈：关闭钮、提示行、弹窗按钮按下微缩，过渡走令牌。 */
.modal__close,
.modal__note,
.modal__foot .btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
  }
}

.modal__foot .btn--primary:active {
  box-shadow: var(--shadow-btn-press);
}
</style>
