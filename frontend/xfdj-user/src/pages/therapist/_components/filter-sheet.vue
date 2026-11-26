<script lang="ts" setup>
/**
 * 筛选面板（原型 c-therapist-list.html:188「弹出筛选面板」）。
 * 面板内维护草稿态（draft），点「确定」把草稿交给页面；「重置」只清草稿不动已生效条件。
 * props：open 是否展开、modelValue 已生效条件（用于每次打开时回填草稿）
 * emits：close、apply(draft)
 * 说明：距离/评分/标签三项目前无后端入参（08 §2.3 仅 level），页面侧据 draft 决定是否提示「暂不支持」。
 */
import { ref, watch } from 'vue'
import type { IFilterDraft } from './list-types'

const props = defineProps<{ open: boolean, modelValue: IFilterDraft }>()
const emit = defineEmits<{ close: [], apply: [draft: IFilterDraft] }>()

const DISTANCES = ['3km 内', '5km 内', '10km 内', '不限']
const RATINGS = ['4.5 分以上', '4.8 分以上', '不限']
const LEVELS = ['新人', '资深', '专家', '金牌']
const TAGS = ['红牌技师', '好评王', '新人', '超人气']

const EMPTY_FILTER: IFilterDraft = { distance: '5km 内', rating: '4.8 分以上', level: '', tag: '' }

const draft = ref<IFilterDraft>({ ...EMPTY_FILTER })

// 每次展开都从已生效条件回填，避免上次未确定的草稿残留
watch(() => props.open, (val) => {
  if (val)
    draft.value = { ...props.modelValue }
})

function resetDraft() {
  draft.value = { ...EMPTY_FILTER }
}
</script>

<template>
  <template v-if="open">
    <view class="sheet-scrim" @tap="emit('close')" />
    <view class="sheet" role="dialog" aria-label="筛选">
      <view class="sheet__grab" />
      <view class="sheet__head">
        <text class="sheet__title">筛选</text>
        <view class="sheet__close" @tap="emit('close')" hover-class="press-hover" :hover-stay-time="80">
          <image src="/static/proto/icons/i-close-thin.svg" mode="aspectFit" />
        </view>
      </view>
      <view class="sheet__body">
        <view class="sheet__field">
          <text class="sheet__label">距离</text>
          <view class="sheet__opts">
            <view
              v-for="d in DISTANCES"
              :key="d"
              class="sheet__opt"
              :class="{ 'is-on': draft.distance === d }"
              @tap="draft.distance = d"
              hover-class="press-hover"
              :hover-stay-time="80"
            >
              <text>{{ d }}</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <text class="sheet__label">评分</text>
          <view class="sheet__opts">
            <view
              v-for="r in RATINGS"
              :key="r"
              class="sheet__opt"
              :class="{ 'is-on': draft.rating === r }"
              @tap="draft.rating = r"
              hover-class="press-hover"
              :hover-stay-time="80"
            >
              <text>{{ r }}</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <text class="sheet__label">等级</text>
          <view class="sheet__opts">
            <view
              v-for="l in LEVELS"
              :key="l"
              class="sheet__opt"
              :class="{ 'is-on': draft.level === l }"
              @tap="draft.level = draft.level === l ? '' : l"
              hover-class="press-hover"
              :hover-stay-time="80"
            >
              <text>{{ l }}</text>
            </view>
          </view>
        </view>
        <view class="sheet__field">
          <text class="sheet__label">标签</text>
          <view class="sheet__opts">
            <view
              v-for="t in TAGS"
              :key="t"
              class="sheet__opt"
              :class="{ 'is-on': draft.tag === t }"
              @tap="draft.tag = draft.tag === t ? '' : t"
              hover-class="press-hover"
              :hover-stay-time="80"
            >
              <text>{{ t }}</text>
            </view>
          </view>
        </view>
      </view>
      <view class="sheet__foot">
        <view class="sheet__btn sheet__btn--ghost" @tap="resetDraft" hover-class="press-hover" :hover-stay-time="80">
          <text>重置</text>
        </view>
        <view class="sheet__btn sheet__btn--primary" @tap="emit('apply', { ...draft })" hover-class="press-hover" :hover-stay-time="80">
          <text>确定</text>
        </view>
      </view>
    </view>
  </template>
</template>

<style lang="scss" scoped>
/* 面板几何按原型 1:1（36/32/14 等值不在刻度表内，逐条注明） */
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

.sheet__title {
  flex: 1;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink);
}

.sheet__close {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  background: var(--color-paper-3);
  border-radius: 50%;

  image {
    width: 14px;
    height: 14px;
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

.sheet__foot {
  flex: none;
  display: flex;
  align-items: center;
  gap: var(--space-snug);
  padding: var(--space-sm) var(--page-gutter) calc(var(--space-sm) + env(safe-area-inset-bottom));
  border-top: 1px solid var(--color-rule);
}

.sheet__btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  height: var(--control-h);
  font-size: var(--text-md);
  font-weight: 700;
  border-radius: var(--radius-pill);
}

.sheet__btn--ghost {
  color: var(--color-ink-2);
  background: var(--color-paper-3);
}

.sheet__btn--primary {
  color: var(--color-on-accent);
  background: var(--color-accent);
}
</style>
