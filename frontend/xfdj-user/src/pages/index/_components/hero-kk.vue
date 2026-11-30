<script lang="ts" setup>
import type { IKingkongSlot } from '@/api/types/home'
import RetryAction from '@/components/retry-action.vue'

defineOptions({ name: 'HeroKk' })

defineProps<{
  slots: IKingkongSlot[]
  loading: boolean
  error: boolean
}>()
const emit = defineEmits<{ pick: [IKingkongSlot], retry: [] }>()

function pick(slot: IKingkongSlot) {
  emit('pick', slot)
}

function onPickKeydown(event: KeyboardEvent, slot: IKingkongSlot) {
  if (event.key === 'Enter') {
    event.preventDefault()
    pick(slot)
  }
  else if (event.key === ' ') {
    event.preventDefault()
  }
}

function onPickKeyup(event: KeyboardEvent, slot: IKingkongSlot) {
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
  <view class="hero__kk" aria-live="polite">
    <button
      v-for="slot in slots"
      :key="slot.id"
      class="hkk"
      role="button"
      tabindex="0"
      hover-class="press-hover"
      :hover-stay-time="80"
      :aria-label="slot.badge ? `${slot.title}，${slot.badge}` : slot.title"
      @tap="pick(slot)"
      @keydown="onPickKeydown($event, slot)"
      @keyup="onPickKeyup($event, slot)"
    >
      <text class="hkk__icon" aria-hidden="true">{{ slot.icon }}</text>
      <text v-if="slot.badge" class="hkk__badge">{{ slot.badge }}</text>
      <text class="hkk__name">{{ slot.title }}</text>
      <text v-if="slot.subtitle" class="hkk__subtitle">{{ slot.subtitle }}</text>
    </button>
    <view v-if="loading" class="hkk-status" role="status">
      正在加载服务入口…
    </view>
    <view v-else-if="error" class="hkk-status hkk-status--stack" role="alert">
      <text>服务入口加载失败</text>
      <RetryAction @retry="retry" />
    </view>
    <view v-else-if="slots.length === 0" class="hkk-status" role="status">
      服务入口暂未开放
    </view>
  </view>
</template>

<style lang="scss" scoped>
.hero__kk {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: var(--space-2xs);
  align-items: stretch;
  padding: var(--space-xs) var(--space-xs) var(--space-sm);
  margin: var(--space-tight) 0 0;
  background: var(--color-hero-glass);
  border-radius: var(--radius-sm) var(--radius-sm) 0 0;
  box-shadow: 0 var(--space-xs) var(--space-lg) var(--color-hero-shadow);
  backdrop-filter: blur(var(--glass-blur));

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    z-index: 3;
    padding: var(--rule-hair) var(--rule-hair) 0;
    background: var(--color-hero-edge);
    border-radius: var(--radius-sm) var(--radius-sm) 0 0;
    -webkit-mask:
      linear-gradient(var(--color-shade) 0 0) content-box,
      linear-gradient(var(--color-shade) 0 0);
    -webkit-mask-composite: xor;
    mask:
      linear-gradient(var(--color-shade) 0 0) content-box,
      linear-gradient(var(--color-shade) 0 0);
    mask-composite: exclude;
    pointer-events: none;
  }
}

.hkk {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
  align-items: center;
  justify-content: center;
  min-width: 0;
  min-height: var(--control-h-touch);
  padding: var(--space-2xs);
  font: inherit;
  text-align: center;
  color: var(--color-on-accent);
  background: transparent;
  border: 0;
  border-radius: var(--radius-2xs);

  &:focus-visible {
    outline: var(--space-3xs) solid var(--color-on-accent);
    outline-offset: calc(-1 * var(--space-3xs));
  }
}

.hkk__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: auto;
  min-width: var(--icon-lg);
  min-height: var(--icon-lg);
  max-width: 100%;
  padding: var(--space-2xs) var(--space-xs);
  overflow-wrap: anywhere;
  font-size: var(--text-2xs);
  font-weight: 700;
  line-height: var(--leading-tight);
  color: var(--color-accent-ink);
  background: var(--color-paper);
  border-radius: var(--radius-pill);
}

.hkk__badge {
  position: absolute;
  top: 0;
  left: 50%;
  padding: 0 var(--space-2xs);
  transform: translateX(var(--space-sm));
  font-size: var(--text-2xs);
  line-height: var(--leading-tight);
  color: var(--color-paper);
  background: var(--color-alert);
  border-radius: var(--radius-pill);
}

.hkk__name {
  max-width: 100%;
  overflow-wrap: anywhere;
  font-size: var(--text-xs);
  line-height: var(--leading-snug);
}

.hkk__subtitle {
  max-width: 100%;
  overflow-wrap: anywhere;
  font-size: var(--text-2xs);
  line-height: var(--leading-snug);
}

.hkk-status {
  grid-column: 1 / -1;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: var(--control-h-touch);
  padding: var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-on-accent);

  &--stack {
    flex-direction: column;
    gap: var(--space-2xs);
  }
}
</style>
