<script lang="ts" setup>
/**
 * 评价页 · 分项评分卡（技能 / 服务 / 准时，原型 c-review.html `.score-list` / `.score-row`）。
 *
 * props: values（{ skill, service, punctual }，各 1..5）
 * emits: change({ key, value })
 * 依赖：共享 `.section--panel` / `.sec-label`，星条走 ReviewStars（compact 档）。
 */
defineOptions({ name: 'ReviewSubScores' })

import ReviewStars from './review-stars.vue'
import type { ScoreKey } from './types'

const props = defineProps<{ values: Record<ScoreKey, number> }>()
const emit = defineEmits<{ change: [payload: { key: ScoreKey, value: number }] }>()

const ROWS: { key: ScoreKey, label: string }[] = [
  { key: 'skill', label: '技能' },
  { key: 'service', label: '服务' },
  { key: 'punctual', label: '准时' },
]

function onStar(key: ScoreKey, value: number) {
  emit('change', { key, value })
}

function scoreText(v: number) {
  return (v || 0).toFixed(1)
}
</script>

<template>
  <view class="section--panel" aria-label="分项评分">
    <view class="sec-label">
      <text>分项评分</text>
    </view>
    <view class="score-list">
      <view v-for="row in ROWS" :key="row.key" class="score-row">
        <text class="score-row__label">{{ row.label }}</text>
        <view class="score-row__stars">
          <ReviewStars
            :model-value="props.values[row.key]"
            :label="`${row.label}评分`"
            compact
            @update:model-value="onStar(row.key, $event)"
          />
        </view>
        <text class="score-row__val">{{ scoreText(props.values[row.key]) }}</text>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 分项评分（原型 .score-list / .score-row 系列） */
.score-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
  margin-top: var(--space-md);
}

.score-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.score-row__label {
  flex: none;
  width: 56px;
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}

/* 星条占满中段（原型 .score-row .stars { flex: 1 }）；
 * 星条是子组件、会多一层 uni-view 包裹，line-height: 0 压掉行盒 descender（24 → 31）。 */
.score-row__stars {
  display: flex;
  flex: 1;
  align-items: center;
  min-width: 0;
  line-height: 0;
}

.score-row__val {
  flex: none;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  color: var(--color-muted);
}
</style>
