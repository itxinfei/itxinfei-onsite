<script lang="ts" setup>
/**
 * 投诉 · 类型单选（5 类工单，选中态为左侧竖条 + 实心圆点 + 文字变绿）。
 * props：modelValue 选中的 key（'1'…'5'，空串未选）
 * emits：update:modelValue
 */
defineProps<{ modelValue: string }>()
const emit = defineEmits<{ 'update:modelValue': [key: string] }>()

const TYPES = [
  { key: '1', name: '投诉工单' },
  { key: '2', name: '退款工单' },
  { key: '3', name: '紧急工单（安全/报警关联）' },
  { key: '4', name: '咨询工单' },
  { key: '5', name: '建议工单' },
]

/** 每类工单右侧的示意图标（原型内联 svg，1:1 搬过来） */
const ICONS: Record<string, string> = {
  '1': 'M12 3l7 3v5c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6l7-3Z',
  '4': 'M9.5 10a2.5 2.5 0 0 1 5 0c0 1.5-2.5 2-2.5 3.5M12 17h.01',
  '5': 'M4 7h16M4 7l1.5 13h13L20 7M9 11h6M9 14h4',
}
</script>

<template>
  <section class="section section--panel rise rise--d1" aria-label="投诉类型">
    <view class="sec-label">
      <text>投诉类型</text>
      <text class="req">*</text>
    </view>
    <view class="type-list" data-types>
      <view
        v-for="t in TYPES"
        :key="t.key"
        class="type-row"
        :aria-pressed="modelValue === t.key"
        @tap="emit('update:modelValue', t.key)"
        hover-class="press-hover"
        :hover-stay-time="80"
      >
        <view class="type-radio" aria-hidden="true" />
        <text class="type-row__name">{{ t.name }}</text>
        <view class="type-row__icon">
          <!-- 1 盾牌 / 2 退款 / 3 警示 / 4 咨询 / 5 建议 -->
          <svg v-if="t.key === '1'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="M12 3l7 3v5c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6l7-3Z" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round" />
          </svg>
          <svg v-else-if="t.key === '2'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="1.6" />
            <path d="M12 7v10M9.5 9.5h4a1.5 1.5 0 0 1 0 3h-3a1.5 1.5 0 0 0 0 3h4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <svg v-else-if="t.key === '3'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="M12 8v5m0 3h.01M10.3 4.3 2.6 18a2 2 0 0 0 1.7 3h15.4a2 2 0 0 0 1.7-3L13.7 4.3a2 2 0 0 0-3.4 0Z" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <svg v-else-if="t.key === '4'" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <circle cx="12" cy="12" r="9" stroke="currentColor" stroke-width="1.6" />
            <path :d="ICONS['4']" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <svg v-else viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path :d="ICONS['5']" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </view>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.section--panel {
  padding-inline: var(--space-md);
}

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
  padding: var(--space-sm);
  background: transparent;
  border: 0;
  cursor: pointer;
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  & + & {
    border-top: 1px solid var(--color-rule);
  }

  &::before {
    content: '';
    position: absolute;
    left: 0;
    top: var(--space-xs);
    bottom: var(--space-xs);
    width: 3px;
    background: transparent;
    border-radius: var(--radius-pill);
    transition: background-color var(--dur-micro) var(--ease-out);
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

@media (hover: hover) {
  .type-row:hover {
    background-color: var(--color-paper-2);
  }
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
  background: var(--color-paper);
  border: 1.6px solid var(--color-rule-strong);
  border-radius: 50%;
  transition: border-color var(--dur-micro) var(--ease-out);
}

.type-row[aria-pressed='true'] .type-radio {
  border-color: var(--color-accent);
}

.type-row[aria-pressed='true'] .type-radio::after {
  content: '';
  width: 9px;
  height: 9px;
  background: var(--color-accent);
  border-radius: 50%;
}

.type-row__name {
  flex: 1;
  min-width: 0;
  font-size: var(--text-md);
  color: var(--color-ink);
}

.type-row[aria-pressed='true'] .type-row__name {
  font-weight: 600;
  color: var(--color-accent-deep);
}

.type-row__icon {
  color: var(--color-muted);
}

.type-row__icon svg {
  /* 原型 base.css 全局 svg{display:block}；项目未引入该条，内联 svg 会占行盒高度 */
  display: block;
  width: 18px; /* 原型类型图标 18×18，1:1 保留 */
  height: 18px;
}
</style>
