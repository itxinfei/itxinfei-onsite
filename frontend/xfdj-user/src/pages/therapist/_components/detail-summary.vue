<script lang="ts" setup>
import { computed } from 'vue'

/**
 * 评价概览卡：总分 + 评价条数。
 * M1 契约（TherapistDetailResp）无评分分布字段，原型里的 5 星分布条与标签云属 M2（G11），
 * 故只渲染能对上的两项；原页面里对应的 .rating-bar* / .summary-tags 选择器已一并清掉（无元素匹配的死样式）。
 * props：rating 平均分、count 评价条数
 * emits：无（纯展示）
 */
const props = defineProps<{ rating: number, count: number }>()

const score = computed(() => (props.rating ? Number(props.rating).toFixed(1) : '--'))
/** 千分位（原型口径 ×× 条评价） */
const countText = computed(() => String(props.count ?? 0).replace(/\B(?=(\d{3})+(?!\d))/g, ','))
</script>

<template>
  <section class="summary-card rise rise--d1">
    <view class="summary-card__head">
      <text class="summary-card__score">{{ score }}</text>
      <text class="summary-card__count">{{ countText }} 条评价</text>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.summary-card {
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.summary-card__head {
  display: flex;
  align-items: baseline;
  gap: var(--space-sm);
}

.summary-card__score {
  font-family: var(--font-num);
  font-size: var(--text-2xl);
  font-weight: 800;
  line-height: 1;
  color: var(--color-ink-deep);
}

.summary-card__count {
  font-size: var(--text-xs);
  color: var(--color-muted);
}
</style>
