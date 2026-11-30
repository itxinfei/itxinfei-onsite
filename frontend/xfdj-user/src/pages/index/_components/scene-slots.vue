<script lang="ts" setup>
import type { ISceneSlot } from '@/api/types/home'
import RetryAction from '@/components/retry-action.vue'

defineOptions({ name: 'HomeSceneSlots' })

defineProps<{
  slots: ISceneSlot[]
  loading: boolean
  error: boolean
}>()
const emit = defineEmits<{ pick: [ISceneSlot], retry: [] }>()

function pick(slot: ISceneSlot) {
  emit('pick', slot)
}

function onPickKeydown(event: KeyboardEvent, slot: ISceneSlot) {
  if (event.key === 'Enter') {
    event.preventDefault()
    pick(slot)
  }
  else if (event.key === ' ') {
    event.preventDefault()
  }
}

function onPickKeyup(event: KeyboardEvent, slot: ISceneSlot) {
  if (event.key === ' ') {
    event.preventDefault()
    pick(slot)
  }
}

function retry() {
  emit('retry')
}
</script>

<template>
  <view v-if="slots.length || loading || error" class="scene-section" aria-live="polite">
    <view v-if="loading" class="scene-status" role="status">
      正在加载场景推荐…
    </view>
    <view v-else-if="error" class="scene-status scene-status--stack" role="alert">
      <text>场景推荐加载失败</text>
      <RetryAction bordered @retry="retry" />
    </view>
    <button
      v-for="slot in slots"
      v-else
      :key="slot.id"
      class="scene-card"
      role="button"
      tabindex="0"
      hover-class="press-hover"
      :hover-stay-time="80"
      :aria-label="`${slot.label}，${slot.title}，${slot.cta}`"
      @tap="pick(slot)"
      @keydown="onPickKeydown($event, slot)"
      @keyup="onPickKeyup($event, slot)"
    >
      <image class="scene-card__icon" src="/static/proto/icons/i-sparkle-accent.svg" mode="aspectFit" aria-hidden="true" />
      <text class="scene-card__copy">
        <text class="scene-card__label">{{ slot.label }}</text>
        <text class="scene-card__title">{{ slot.title }}</text>
      </text>
      <text class="scene-card__cta">{{ slot.cta }}</text>
    </button>
  </view>
</template>

<style lang="scss" scoped>
.scene-section {
  display: grid;
  grid-template-columns: repeat(1, minmax(0, 1fr));
  gap: var(--space-xs);
  width: 100%;
  min-width: 0;
  margin-top: var(--geo-section-gap);
  padding: 0 var(--page-gutter);
}

.scene-card {
  display: flex;
  gap: var(--space-sm);
  align-items: center;
  width: 100%;
  min-width: 0;
  min-height: var(--control-h-lg);
  padding: var(--space-sm);
  font: inherit;
  text-align: left;
  color: var(--color-ink);
  background: var(--color-accent-mid);
  border: var(--rule-hair) solid var(--card-border);
  border-radius: var(--radius-card);

  &:focus-visible {
    outline: var(--space-3xs) solid var(--color-focus);
    outline-offset: var(--space-3xs);
  }
}

.scene-card__icon {
  flex: none;
  width: var(--icon-lg);
  height: var(--icon-lg);
}

.scene-card__copy {
  display: flex;
  flex: 1 1 0;
  flex-direction: column;
  gap: var(--space-3xs);
  min-width: 0;
}

.scene-card__label,
.scene-card__title {
  overflow-wrap: anywhere;
}

.scene-card__label {
  font-size: var(--text-xs);
  color: var(--color-accent-ink);
}

.scene-card__title {
  font-size: var(--text-md);
  font-weight: 700;
  line-height: var(--leading-snug);
}

.scene-card__cta {
  flex: none;
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-accent-ink);
}

.scene-status {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: var(--control-h-touch);
  font-size: var(--text-xs);
  color: var(--color-muted);

  &--stack {
    flex-direction: column;
    gap: var(--space-2xs);
  }
}
</style>
