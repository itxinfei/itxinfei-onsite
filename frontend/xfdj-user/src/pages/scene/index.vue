<script lang="ts" setup>
import { computed, ref } from 'vue'

defineOptions({ name: 'ScenePage' })

definePage({
  style: {
    navigationStyle: 'custom',
    navigationBarTitleText: '选择服务场景',
  },
})

/* ============================================================
 * 心飞到家 · 选择服务场景
 * 1:1 复刻 docs/prototypes/c-scene.html（结构 / 文案 / 素材）
 * 交互：场景单选 + 切换补充表单 + 描述字数（≤30）+ 确认提示
 * ============================================================ */

interface IScene {
  key: string
  name: string
  tag?: string
  wide?: boolean
}

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

function handleBack() {
  // 原型 data-tip="返回预约下单"（无 data-page）
  say('返回预约下单')
}

const scenes: IScene[] = [
  { key: '1', name: '家庭上门', tag: '默认' },
  { key: '2', name: '酒店上门' },
  { key: '3', name: '写字楼' },
  { key: '4', name: '医院·康复' },
  { key: '5', name: '其他', wide: true },
]

const current = ref('1')
const desc = ref('')

const sceneLabels = computed<Record<string, string>>(() =>
  scenes.reduce((acc, item) => {
    acc[item.key] = item.name
    return acc
  }, {} as Record<string, string>),
)

function selectScene(key: string) {
  current.value = key
}

function onDescInput(e: any) {
  const value: string = e.detail?.value ?? ''
  desc.value = value.length > 30 ? value.slice(0, 30) : value
}

function handleConfirm() {
  if (current.value === '5' && desc.value.length === 0) {
    say('请填写场景描述（≤30 字）')
    return
  }
  say(`已确认场景：${sceneLabels.value[current.value]}（scene_type=${current.value}）`)
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">选择服务场景</text>

    <app-page-head title="选择服务场景" @back="handleBack" />

    <!-- 场景单选 -->
    <section class="section section--panel" aria-label="服务场景">
      <view class="sec-label">
        <text>服务场景</text>
        <text class="req">*</text>
        <text class="sec-hint">scene_type</text>
      </view>
      <view class="scene-grid" data-scenes>
        <view
          v-for="scene in scenes"
          :key="scene.key"
          class="scene-chip"
          :class="{ 'scene-chip--wide': scene.wide }"
          :aria-pressed="current === scene.key"
          @tap="selectScene(scene.key)"
          hover-class="press-hover"
          hover-stay-time="80"
        >
          <view class="scene-chip__icon">
            <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path v-if="scene.key === '1'" d="M4 11 12 4l8 7M6 10v9h12v-9" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
              <path v-else-if="scene.key === '2'" d="M4 21V6l8-3 8 3v15M9 21v-6h6v6" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
              <path v-else-if="scene.key === '3'" d="M5 21V8l7-5 7 5v13M9 21v-5h6v5" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
              <template v-else-if="scene.key === '4'">
                <path d="M5 21V9l7-5 7 5v12M9 21v-4h6v4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
                <path d="M12 8v3" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" />
              </template>
              <path v-else d="M5 4h14v16H5zM9 8h6M9 12h6M9 16h3" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </view>
          <text class="scene-chip__name">{{ scene.name }}</text>
          <text v-if="scene.tag" class="scene-chip__tag">{{ scene.tag }}</text>
        </view>
      </view>
    </section>

    <!-- 场景补充信息 -->
    <section class="section section--panel" aria-label="场景补充信息">
      <view class="sec-label">
        <text>场景补充信息</text>
      </view>

      <!-- 家庭上门（1）：无需补充 -->
      <view v-show="current === '1'" class="scene-form" data-form="1">
        <view class="scene-note">
          <image class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
          <text class="scene-note__text">常规住宅场景，按默认地址上门，无需补充额外信息。</text>
        </view>
      </view>

      <!-- 酒店上门（2） -->
      <view v-show="current === '2'" class="scene-form" data-form="2">
        <view class="form-block">
          <view class="field-label">
            <text>酒店名称</text>
            <text class="req">*</text>
          </view>
          <input class="input" type="text" placeholder="请输入酒店名称" aria-label="酒店名称">
        </view>
        <view class="form-block">
          <view class="field-label">
            <text>房间号</text>
            <text class="req">*</text>
          </view>
          <input class="input" type="text" placeholder="请输入房间号" aria-label="房间号">
        </view>
        <view class="form-block">
          <view class="field-label">
            <text>入住时间</text>
            <text class="opt">选填</text>
          </view>
          <input class="input" type="text" placeholder="如：18:00 后入住" aria-label="入住时间">
        </view>
      </view>

      <!-- 写字楼（3） -->
      <view v-show="current === '3'" class="scene-form" data-form="3">
        <view class="form-block">
          <view class="field-label">
            <text>公司名称</text>
            <text class="req">*</text>
          </view>
          <input class="input" type="text" placeholder="请输入公司名称" aria-label="公司名称">
        </view>
        <view class="form-block">
          <view class="field-label">
            <text>楼层 / 工号</text>
            <text class="req">*</text>
          </view>
          <input class="input" type="text" placeholder="如：18 楼 · 工号 1024" aria-label="楼层工号">
        </view>
      </view>

      <!-- 医院·康复（4） -->
      <view v-show="current === '4'" class="scene-form" data-form="4">
        <view class="form-block">
          <view class="field-label">
            <text>科室 / 病区</text>
            <text class="req">*</text>
          </view>
          <input class="input" type="text" placeholder="请输入科室或病区" aria-label="科室病区">
        </view>
        <view class="form-block">
          <view class="field-label">
            <text>床号</text>
            <text class="opt">选填</text>
          </view>
          <input class="input" type="text" placeholder="如有请填写床号" aria-label="床号">
        </view>
      </view>

      <!-- 其他（5） -->
      <view v-show="current === '5'" class="scene-form" data-form="5">
        <view class="form-block">
          <view class="field-label">
            <text>场景描述</text>
            <text class="req">*</text>
            <text class="opt">≤30 字</text>
          </view>
          <textarea class="input" placeholder="请简要描述服务场景" aria-label="场景描述" :value="desc" @input="onDescInput" />
          <view class="scene-count">
            {{ desc.length || 0 }} / 30 字
          </view>
        </view>
      </view>
    </section>

    <!-- 费用明细 -->
    <section class="section section--panel" aria-label="费用明细">
      <view class="sec-label">
        <text>费用明细</text>
      </view>
      <view class="fee-block">
        <view class="fee-line">
          <text>肩颈疏通 60 分钟</text>
          <text class="b">¥158</text>
        </view>
        <view class="fee-line">
          <text>出行费（含场景加价）</text>
          <text class="b">¥68</text>
        </view>
        <view class="fee-line is-total">
          <text>实付</text>
          <text class="b">¥226</text>
        </view>
        <view class="fee-tip">
          <image class="icon" src="/static/proto/icons/i-52.svg" mode="aspectFit" />
          <text>场景加价影响出行费，确认后重算</text>
        </view>
      </view>
    </section>

    <!-- 确认区 -->
    <view class="submit-bar">
      <view class="btn btn--primary" @tap="handleConfirm" hover-class="press-hover" hover-stay-time="80">
        <text>确认</text>
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 心飞到家 · 选择服务场景 · 口径来源 docs/prototypes/c-scene.html <style> 21-54 行
 * 共享类（.section--panel / .sec-label / .req / .sec-hint / .input / textarea.input /
 * .fee-line / .fee-line .b / .submit-bar / .btn--primary）见全局样式。 */

/* 共享层顺序缺陷：.section（style/app-shell.scss:1090）在 .section--panel（:210）之后，
 * 同优先级下 .section 的 padding-inline: --page-gutter(12) 覆盖 .section--panel 简写的 16；
 * 原型 app.css 中 .section--panel 定义在后（379/380 行），内容为 16。此处按原型口径补回。 */
.section--panel {
  padding-inline: var(--space-md);
}

.scene-grid {
  margin-top: var(--space-sm);
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-sm);
}

.scene-chip {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-xs);
  padding: var(--space-md) var(--space-sm);
  border: 1.5px solid var(--color-rule-strong);
  border-radius: var(--radius-sm);
  background: var(--color-paper);
  cursor: pointer;
  transition:
    border-color var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);
}

.scene-chip__icon {
  display: grid;
  place-items: center;
  width: 44px;
  height: 44px;
  border-radius: var(--radius-sm);
  background: var(--color-paper-2);
  color: var(--color-ink-2);
}

.scene-chip__icon svg {
  width: 24px;
  height: 24px;
}

.scene-chip__name {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}

.scene-chip__tag {
  position: absolute;
  top: 6px;
  right: 6px;
  padding: var(--space-3xs) var(--space-2xs);
  border-radius: var(--radius-2xs);
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
  font-size: var(--text-xs);
  font-weight: 600;
}

.scene-chip[aria-pressed='true'] {
  border-color: var(--color-accent-deep);
  background: var(--color-accent-soft);
}

.scene-chip[aria-pressed='true'] .scene-chip__icon {
  background: var(--color-accent);
  color: var(--color-on-accent);
}

.scene-chip[aria-pressed='true'] .scene-chip__name {
  color: var(--color-accent-ink);
  font-weight: 700;
}

.scene-form {
  margin-top: var(--space-sm);
}

.scene-form[hidden] {
  display: none;
}

.form-block {
  margin-bottom: var(--space-md);
}

.field:last-child {
  margin-bottom: 0;
}

.field-label {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-bottom: var(--space-2xs);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
}

.field-label .req {
  color: var(--color-alert);
}

.field-label .opt {
  margin-left: auto;
  font-size: var(--text-xs);
  font-weight: 500;
  color: var(--color-muted);
}

.form-block .input {
  min-height: var(--control-h);
}

.scene-note {
  display: flex;
  align-items: flex-start;
  gap: var(--space-sm);
  padding: var(--space-md);
  border-radius: var(--radius-sm);
  background: var(--color-accent-soft-2);
  color: var(--color-accent-ink);
}

.scene-note .icon {
  width: 20px;
  height: 20px;
  flex: none;
  margin-top: var(--space-3xs);
}

.scene-note__text {
  font-size: var(--text-sm);
  line-height: 1.5;
}

.scene-count {
  margin-top: var(--space-2xs);
  display: flex;
  justify-content: flex-end;
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.fee-tip {
  margin-top: var(--space-2xs);
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  color: var(--color-accent-deep);
  font-size: var(--text-xs);
}

.fee-tip .icon {
  width: 14px;
  height: 14px;
}

.scene-chip--wide {
  grid-column: span 2;
}

.fee-block {
  margin-top: var(--space-sm);
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：场景/补充/费用各区块加载即错峰轻升（仅一次）。
 * 点按反馈：场景单选 chip、确认按钮按下微缩，过渡走令牌。 */
@keyframes sc-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > .section--panel {
  animation: sc-rise var(--dur-long) var(--ease-out) both;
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

.scene-chip {
  transition:
    border-color var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    transform var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
  }
}

.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
  }

  &--primary:active {
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
