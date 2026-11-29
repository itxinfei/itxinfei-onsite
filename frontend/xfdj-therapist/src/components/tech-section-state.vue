<script lang="ts" setup>
/**
 * 通用分区异步状态（加载 / 失败 / 重试），供列表、资料卡和设置卡复用。
 * props：status 分区状态；error 请求层返回的真实错误；loadingText / errorTitle / retryLabel 分区文案；
 *        tone 控制深色资料卡上的反白显示。
 * emits：retry 当前分区重新请求。
 * 依赖令牌：style/tokens.scss；原生 button 保留 Enter / Space 键盘操作与 focus-visible。
 */
defineOptions({ name: 'TechSectionState' })

withDefaults(
  defineProps<{
    status: 'idle' | 'loading' | 'success' | 'error'
    error?: string
    loadingText?: string
    errorTitle?: string
    retryLabel?: string
    retryText?: string
    tone?: 'default' | 'inverse'
  }>(),
  {
    error: '',
    loadingText: '加载中…',
    errorTitle: '加载失败',
    retryLabel: '重试加载',
    retryText: '重试',
    tone: 'default',
  },
)

const emit = defineEmits<{
  retry: []
}>()
</script>

<template>
  <view
    v-if="status === 'loading'"
    class="section-state"
    :class="{ 'section-state--inverse': tone === 'inverse' }"
    role="status"
    aria-live="polite"
  >
    <text>{{ loadingText }}</text>
  </view>
  <view
    v-else-if="status === 'error'"
    class="section-state section-state--error"
    :class="{ 'section-state--inverse': tone === 'inverse' }"
    role="alert"
  >
    <text class="section-state__title">{{ errorTitle }}</text>
    <text class="section-state__message">{{ error || '未获取到错误详情，请稍后重试' }}</text>
    <button
      class="section-state__retry"
      :class="{ 'section-state__retry--inverse': tone === 'inverse' }"
      :aria-label="retryLabel"
      hover-class="press-hover"
      :hover-stay-time="80"
      @click="emit('retry')"
    >
      {{ retryText }}
    </button>
  </view>
</template>

<style lang="scss" scoped>
.section-state {
  width: 100%;
  max-width: 100%;
  min-width: 0;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: var(--space-xs);
  padding: var(--space-tight) 0;
  color: var(--color-muted);
  font-size: var(--text-xs);
  line-height: var(--leading-body);
  text-align: left;
}
.section-state--inverse {
  color: var(--color-accent-mid);
}
.section-state--error {
  color: var(--color-alert-text);
}
.section-state--error.section-state--inverse {
  color: var(--color-ink-inverse);
}
.section-state__title {
  color: var(--color-alert-text);
  font-size: var(--text-sm);
  font-weight: 600;
}
.section-state--inverse .section-state__title {
  color: var(--color-ink-inverse);
}
.section-state__message {
  min-width: 0;
  max-width: 100%;
  color: inherit;
  overflow-wrap: anywhere;
}
.section-state__retry {
  min-height: var(--control-h-touch);
  max-width: 100%;
  margin: 0;
  padding: 0 var(--space-sm);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: var(--rule-hair) solid var(--color-rule-strong);
  border-radius: var(--radius-pill);
  background: var(--color-paper);
  color: var(--color-accent-ink);
  font-size: var(--text-xs);
  font-weight: 600;
  line-height: var(--leading-body);
}
.section-state__retry::after {
  border: 0;
}
.section-state__retry--inverse {
  border-color: var(--color-ink-inverse);
  background: var(--color-ink-inverse);
  color: var(--color-accent-ink);
}
.section-state__retry:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}
</style>
