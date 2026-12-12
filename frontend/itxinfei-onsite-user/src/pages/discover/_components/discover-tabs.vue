<script lang="ts" setup>
/**
 * 发现页 · 顶部浅绿分类横滑 Tab（原型 c-discover.html `.cat-tabs` / `.cat-tab`）。
 *
 * props: modelValue —— 当前分类 key（默认 recommend）
 * emits: update:modelValue、pick({key,tip}) —— 选中项与其提示文案（页面按 tip 出提示）
 * 依赖：共享 `.page-head--soft`（外层由页面提供）、`.tab-item`；按压走 `press-hover`。
 */
defineOptions({ name: 'DiscoverTabs' })

const emit = defineEmits<{ pick: [cat: { key: string, tip: string }] }>()

interface ICat {
  key: string
  label: string
  tip: string
}

/** 原型 5 项：仅「推荐」可用，其余按原型 data-tip 提示「后续版本开放」 */
const CATS: ICat[] = [
  { key: 'recommend', label: '推荐', tip: '当前选中：推荐' },
  { key: 'city', label: '同城商户', tip: '同城商户在后续版本开放' },
  { key: 'class', label: '健康课堂', tip: '健康课堂在后续版本开放' },
  { key: 'tech', label: '出彩手艺人', tip: '出彩手艺人在后续版本开放' },
  { key: 'public', label: '公益', tip: '公益在后续版本开放' },
]

const activeCat = defineModel<string>({ default: 'recommend' })

function pickCat(cat: ICat) {
  if (cat.key === 'recommend')
    activeCat.value = cat.key
  emit('pick', { key: cat.key, tip: cat.tip })
}

function handleKeydown(event: KeyboardEvent, cat: ICat) {
  if (event.key === 'Enter' && !event.repeat) {
    event.preventDefault()
    pickCat(cat)
  }
  else if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
  }
}

function handleKeyup(event: KeyboardEvent, cat: ICat) {
  if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
    if (!event.repeat)
      pickCat(cat)
  }
}
</script>

<template>
  <view class="page-head page-head--soft">
    <view class="cat-tabs" role="group" aria-label="发现分类">
      <view
        v-for="c in CATS"
        :key="c.key"
        class="tab-item cat-tab"
        :class="{ 'is-on': activeCat === c.key }"
        role="button"
        tabindex="0"
        :aria-pressed="activeCat === c.key"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="pickCat(c)"
        @keydown="handleKeydown($event, c)"
        @keyup="handleKeyup($event, c)"
      >
        <text>{{ c.label }}</text>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-discover.html <style>（组件私有） */
.cat-tabs {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  overflow-x: auto;
  isolation: isolate;
  scrollbar-width: none;
}

.cat-tabs::-webkit-scrollbar {
  display: none;
}

.cat-tab {
  position: relative;
  padding: var(--space-xs) 0;
  font-size: var(--text-md);
  font-weight: 500;
  color: var(--color-ink-2);
  text-align: center;
  white-space: nowrap;
  transition:
    color var(--dur-micro) var(--ease-out),
    transform var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    color: var(--color-accent-deep);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }
}

.cat-tab.is-on {
  font-weight: 800;
  color: var(--color-ink);
}

/* 选中态下划线色块（原型 ::after，z-index:-1 压在文字后） */
.cat-tab.is-on::after {
  content: '';
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: -1;
  height: var(--space-xs);
  background: var(--color-accent-mid);
  border-radius: var(--radius-pill);
}
</style>
