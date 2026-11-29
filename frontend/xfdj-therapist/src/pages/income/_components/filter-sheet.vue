<script lang="ts" setup>
/**
 * 收入 · 筛选面板（原型 t-earnings.html:186「筛选收入流水（按时间/类型）」）。
 *
 * 用途：底部弹层，时间范围四档单选 + 类型说明（M1 仅「服务报酬」）+ 重置 / 确定。
 * props：visible 是否展开（v-model:visible）；appliedRange 当前生效档位（打开时回填草稿）。
 * emits：update:visible 开合；apply(range) 点「确定」时回传档位（页面据此更新已应用条件）。
 * 说明：M1 无筛选契约，只在已加载数据上本地过滤，不发请求、不发明接口。
 * 依赖令牌：style/tokens.scss（--z-modal / --page-gutter / --control-h-sm / --control-h）。
 */
import { ref, watch } from 'vue'
import { handleControlKeydown, handleControlKeyup } from '@/composables/use-control-keyboard'

const props = defineProps<{
  visible: boolean
  appliedRange: string
}>()

const emit = defineEmits<{
  'update:visible': [value: boolean]
  'apply': [range: string]
}>()

const RANGES = ['全部', '近 7 天', '近 30 天', '本月']
const draftRange = ref('全部')

watch(() => props.visible, (open) => {
  if (open)
    draftRange.value = props.appliedRange
})

function close() {
  emit('update:visible', false)
}

function reset() {
  draftRange.value = '全部'
}

function apply() {
  emit('apply', draftRange.value)
  close()
}

function activate(event: KeyboardEvent, action: () => void) {
  handleControlKeydown(event, action)
}

function activateOnKeyup(event: KeyboardEvent, action: () => void) {
  handleControlKeyup(event, action)
}

function choose(range: string) {
  draftRange.value = range
}
</script>

<template>
  <view v-if="visible" class="sheet-scrim" @click="close" />
  <view v-if="visible" class="sheet" role="dialog" aria-label="筛选收入流水">
    <view class="sheet__grab" />
    <view class="sheet__head">
      <text class="sheet__title">筛选</text>
      <view
        class="sheet__close"
        role="button"
        tabindex="0"
        aria-label="关闭筛选"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="close"
        @keydown="activate($event, close)"
        @keyup="activateOnKeyup($event, close)"
      >
        <wd-icon name="close" class="sheet__close-x" size="16" />
      </view>
    </view>
    <view class="sheet__body">
      <view class="sheet__field">
        <text class="sheet__label">时间范围</text>
        <view class="sheet__opts">
          <view
            v-for="r in RANGES"
            :key="r"
            class="sheet__opt"
            :class="{ 'is-on': draftRange === r }"
            role="button"
            tabindex="0"
            :aria-pressed="draftRange === r"
            hover-class="press-hover"
            :hover-stay-time="80"
            @click="choose(r)"
            @keydown="activate($event, () => choose(r))"
            @keyup="activateOnKeyup($event, () => choose(r))"
          >
            <text>{{ r }}</text>
          </view>
        </view>
      </view>
      <view class="sheet__field">
        <text class="sheet__label">类型</text>
        <view class="sheet__opts">
          <view class="sheet__opt is-on">
            <text>服务报酬</text>
          </view>
        </view>
        <text class="sheet__hint">当前收入类型仅「服务报酬」，其余类型将在结算功能上线后开放</text>
      </view>
    </view>
    <view class="sheet__foot">
      <view
        class="sheet__btn sheet__btn--ghost"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="reset"
        @keydown="activate($event, reset)"
        @keyup="activateOnKeyup($event, reset)"
      >
        <text>重置</text>
      </view>
      <view
        class="sheet__btn sheet__btn--primary"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @click="apply"
        @keydown="activate($event, apply)"
        @keyup="activateOnKeyup($event, apply)"
      >
        <text>确定</text>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.sheet-scrim {
  position: fixed;
  inset: 0;
  z-index: var(--z-modal);
  background: oklch(18% 0.02 160 / 0.42);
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
  box-shadow: 0 -12px 40px -18px oklch(30% 0.04 160 / 0.5);
  transform: translateX(-50%);
}
.sheet__grab {
  flex: none;
  width: var(--space-xl);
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
.sheet__title {
  flex: 1;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}
.sheet__close {
  display: grid;
  place-items: center;
  width: var(--control-h-sm);
  height: var(--control-h-sm);
  background: var(--color-paper-3);
  border-radius: 50%;
}
.sheet__close-x {
  display: grid;
  place-items: center;
  color: var(--color-ink-2);
}
.sheet__body {
  flex: 1;
  padding: 0 var(--page-gutter) var(--space-xs);
  overflow-y: auto;
}
.sheet__field {
  margin-top: var(--space-snug);
}
.sheet__label {
  display: block;
  margin-bottom: var(--space-xs);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-ink);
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
  padding: 0 var(--space-sm);
  font-size: var(--text-sm);
  color: var(--color-ink-2);
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--color-rule-strong);
  border-radius: var(--radius-pill);

  &.is-on {
    font-weight: 700;
    color: var(--color-accent-ink);
    background: var(--color-accent-soft);
    border-color: var(--color-accent);
  }
}
.sheet__hint {
  display: block;
  margin-top: var(--space-xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}
.sheet__foot {
  flex: none;
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  padding: var(--space-sm) var(--page-gutter) calc(var(--space-sm) + env(safe-area-inset-bottom));
  border-top: var(--rule-hair) solid var(--color-rule);
}
.sheet__btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  height: var(--control-h);
  border-radius: var(--radius-pill);
  font-size: var(--text-md);
  font-weight: 700;
}
.sheet__btn--ghost {
  color: var(--color-ink-2);
  background: var(--color-paper-3);
}
.sheet__btn--primary {
  color: var(--color-on-accent);
  background: var(--color-accent);
}

.sheet__close:focus-visible,
.sheet__opt:focus-visible,
.sheet__btn:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}
</style>
