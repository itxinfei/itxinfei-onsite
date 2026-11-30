<script lang="ts" setup>
defineOptions({ name: 'RetryAction' })

withDefaults(defineProps<{
  label?: string
  bordered?: boolean
}>(), {
  label: '重新加载',
  bordered: false,
})

const emit = defineEmits<{ retry: [] }>()

function trigger() {
  emit('retry')
}

function onKeydown(event: KeyboardEvent) {
  if (event.key === 'Enter') {
    event.preventDefault()
    trigger()
  }
  else if (event.key === ' ') {
    event.preventDefault()
  }
}

function onKeyup(event: KeyboardEvent) {
  if (event.key === ' ') {
    event.preventDefault()
    trigger()
  }
}
</script>

<template>
  <button
    class="retry-action"
    :class="{ 'retry-action--bordered': bordered }"
    role="button"
    tabindex="0"
    @tap="trigger"
    @keydown="onKeydown"
    @keyup="onKeyup"
  >
    {{ label }}
  </button>
</template>

<style lang="scss" scoped>
.retry-action {
  min-height: var(--control-h-touch);
  padding: 0 var(--space-sm);
  font: inherit;
  font-size: var(--text-xs);
  color: var(--color-accent-ink);
  background: var(--color-paper);
  border: 0;
  border-radius: var(--radius-pill);
}

.retry-action--bordered {
  border: var(--rule-hair) solid var(--card-border);
}
</style>
