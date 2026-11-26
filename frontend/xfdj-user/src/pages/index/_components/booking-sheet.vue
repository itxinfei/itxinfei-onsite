<script lang="ts" setup>
/* 首页预约弹层（自 pages/index/index.vue 拆出，2026-11-26 第 200 批）
 * props: visible —— 弹层开合；deal —— 当前选中的项目（时长默认取 deal.dur）
 * emits: close —— 关闭（遮罩点击 / 关闭按钮 / 完成按钮都走这一个出口）
 * 内部自管：时长与时间选择、合计金额、提交成功态
 */
import { computed, ref, watch } from 'vue'
import type { IDeal } from './types'

const props = defineProps<{ visible: boolean, deal: IDeal }>()
const emit = defineEmits<{ close: [] }>()

const done = ref(false)
const durOptions = [60, 90, 120]
const timeSlots = ['19:40', '20:10', '21:30', '22:00', '22:40', '明天 09:00']
const disabledSlots = new Set(['22:40'])
const address = '家里 · 黄冈 西湖桥路 12 号'

const selectedDur = ref(props.deal.dur)
const selectedTime = ref('19:40')

/* 每次重新打开都回到干净态：金额按当前项目重算、选中项复位 */
watch(() => props.visible, (v) => {
  if (v) {
    done.value = false
    selectedDur.value = props.deal.dur
    selectedTime.value = '19:40'
  }
})

const sum = computed(() => {
  const base = Number(props.deal.price)
  const extra = selectedDur.value === 60 ? 0 : (selectedDur.value === 90 ? 60 : 118)
  return Math.round(base + extra)
})

function pickTime(t: string) {
  if (disabledSlots.has(t))
    return
  selectedTime.value = t
}

function confirm() {
  done.value = true
}
</script>

<template>
    <view v-if="visible" class="sheet-scrim" @tap="emit('close')" />
    <view v-if="visible" class="sheet" :class="{ 'is-done': done }">
      <view class="sheet__grab" />
      <view class="sheet__head">
        <view class="avatar">
          <image :src="deal.avatar" mode="aspectFill" />
        </view>
        <view class="sheet__who">
          <text class="p">张小芳 · {{ deal.name }}</text>
          <text class="span">4.9 分 · 8 年经验 · 800 m · 可上门</text>
        </view>
        <view class="sheet__close" aria-label="关闭" hover-class="press-hover" :hover-stay-time="80" @tap="emit('close')">
          <image src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" />
        </view>
      </view>
      <view class="sheet__body">
        <view class="sheet__field">
          <view class="sheet__label">
            <text>服务时长</text>
          </view>
          <view class="sheet__opts">
            <view
              v-for="d in durOptions"
              :key="d"
              class="sheet__opt"
              :class="{ 'is-on': selectedDur === d }"
              hover-class="press-hover"
              :hover-stay-time="80"
              @tap="selectedDur = d"
            >
              <text>{{ d }} 分钟</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <view class="sheet__label">
            <text>上门时间 </text>
            <text class="span">今天 11 月 14 日</text>
          </view>
          <view class="sheet__grid">
            <view
              v-for="t in timeSlots"
              :key="t"
              class="sheet__slot"
              :class="{ 'is-on': selectedTime === t, 'is-disabled': disabledSlots.has(t) }"
              hover-class="press-hover"
              :hover-stay-time="80"
              @tap="pickTime(t)"
            >
              <text>{{ t }}</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <view class="sheet__label">
            <text>服务地址 </text>
            <text class="span">下单后可修改</text>
          </view>
          <view class="sheet__opts">
            <view class="sheet__opt is-on">
              <text>{{ address }}</text>
            </view>
          </view>
        </view>
      </view>
      <view class="sheet__foot">
        <view class="sheet__sum">
          <text class="span">合计</text>
          <text class="b">¥{{ sum }}</text>
        </view>
        <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="confirm">
          确认预约
        </view>
      </view>
      <view class="sheet__done">
        <view class="sheet__tick">
          <image src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" class="tick-icon" />
        </view>
        <text class="h3">预约已提交</text>
        <view class="p">
          <text>技师 </text>
          <text class="b">张小芳</text>
          <text> 已接单，{{ selectedTime }} 上门提供 </text>
          <text class="b">{{ deal.name }} {{ selectedDur }} 分钟</text>
          <text> 合计 ¥{{ sum }}，下单预付</text>
        </view>
        <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="emit('close')">
          完成
        </view>
      </view>
    </view>
</template>

<style lang="scss" scoped>
.sheet-scrim {
  position: fixed;
  inset: 0;
  z-index: var(--z-modal);
  background: color-mix(in oklab, var(--color-ink) 42%, transparent);
}

.sheet {
  position: fixed;
  bottom: 0;
  left: 50%;
  z-index: calc(var(--z-modal) + 1);
  display: flex;
  flex-direction: column;
  width: 100%;
  max-height: 86vh;
  background: var(--color-paper);
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
  box-shadow: 0 -12px 40px -18px color-mix(in oklab, var(--color-ink) 50%, transparent);
  transform: translateX(-50%);
}

.sheet__grab {
  flex: none;
  width: 36px;
  height: var(--space-2xs);
  margin: var(--space-xs) auto 0;
  background: var(--color-rule-strong);
  border-radius: var(--radius-pill);
}

.sheet__head {
  flex: none;
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  padding: var(--space-sm) var(--page-gutter) var(--space-snug);
}

.sheet__head .avatar {
  flex: none;
  width: 44px;
  height: 44px;
  overflow: hidden;
  border-radius: 50%;

  image {
    width: 100%;
    height: 100%;
  }
}

.sheet__who {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: var(--space-3xs);
  min-width: 0;
}

.sheet__who .p {
  font-size: var(--text-base);
  font-weight: 800;
  line-height: 1.2;
}

.sheet__who .span {
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.sheet__close {
  position: relative;
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  margin-left: auto;
  background: var(--color-paper-3);
  border-radius: 50%;

  image {
    width: 14px;
    height: 14px;
  }

  /* 热区：32×32 → 44×44（09 §1.4.18 透明 ::after 外扩，视觉零变化） */
  &::after {
    content: '';
    position: absolute;
    inset: -6px;
    border-radius: inherit;
  }
}

.sheet__body {
  flex: 1;
  padding: 0 var(--page-gutter) var(--space-xs);
  overflow-y: auto;
}

.sheet__field {
  margin-top: 14px;
}

.sheet__label {
  display: flex;
  align-items: baseline;
  gap: var(--space-tight);
  margin-bottom: var(--space-xs);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink);

  .span {
    font-size: var(--text-xs);
    font-weight: 500;
    color: var(--color-muted);
  }
}

.sheet__opts {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-xs);
}

.sheet__opt {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  height: var(--control-h-sm);
  padding: 0 14px;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-pill);

  &.is-on {
    font-weight: 700;
    color: var(--color-accent-ink);
    background: var(--color-accent-soft);
    border-color: var(--color-accent);
  }
}

.sheet__grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: var(--space-xs);
}

.sheet__slot {
  display: grid;
  place-items: center;
  height: var(--control-h);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-xs);

  &.is-on {
    color: var(--color-accent-ink);
    background: var(--color-accent-soft);
    border-color: var(--color-accent);
  }

  &.is-disabled {
    color: var(--color-muted);
    background: var(--color-paper-2);
    text-decoration: line-through;
  }
}

.sheet__foot {
  flex: none;
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  padding: var(--space-sm) var(--page-gutter) calc(var(--space-sm) + env(safe-area-inset-bottom));
  border-top: 1px solid var(--color-rule);
}

.sheet__sum {
  display: flex;
  flex-direction: column;
  gap: 1px;

  .span {
    font-size: var(--text-xs);
    color: var(--color-muted);
  }

  .b {
    font-family: var(--font-num);
    font-size: var(--text-xl);
    line-height: 1;
    color: var(--color-alert);
  }
}

.sheet__foot .btn {
  min-height: 42px;
  padding: 0 var(--space-lg);
  margin-left: auto;
  font-size: var(--text-control);
  font-weight: 700;
}

.sheet__done {
  display: none;
  flex-direction: column;
  align-items: center;
  gap: var(--space-snug);
  padding: 18px var(--space-lg) 26px;
  text-align: center;
}

.sheet.is-done .sheet__body,
.sheet.is-done .sheet__foot {
  display: none;
}

.sheet.is-done .sheet__done {
  display: flex;
}

.sheet__tick {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: 50%;

  .tick-icon {
    width: 26px;
    height: 26px;
  }
}

.sheet__done .h3 {
  font-family: var(--font-display);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink);
}

.sheet__done .p {
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
}

.sheet__done .btn {
  min-height: 42px;
  padding: 0 28px;
  margin-top: 6px;
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：首页各区块加载即错峰轻升（仅一次），keyframes 见全局 app-shell.scss。
 * 点按反馈：金刚区、搜索入口、分类卡、按钮按下微缩，过渡走令牌。 */
/* 首屏两块（hero 0ms / cat-grid 50ms）已在各自子组件内按同一 keyframes 入场，
 * 这里只管下方两块：100ms / 150ms 错峰。keyframes idx-rise 定义在全局 app-shell.scss。 */
</style>
