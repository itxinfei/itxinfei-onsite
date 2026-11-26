<script lang="ts" setup>
/**
 * 夜间规则页 · 背景「预约下单」缩略示意（原型 c-night-rule.html `.bg-*`，被遮罩压暗、非交互区）。
 *
 * emits: back —— 点返回
 * 依赖：共享 `.page-head--bare` / `.head-row` / `.head-back` / `.head-title` / `.avatar` /
 *      `.section--panel`（技师行卡片复用面板口径，不再手写第二套卡片样式）。
 */
defineOptions({ name: 'BookingBackdrop' })

const emit = defineEmits<{ back: [] }>()

/** 时段缩略：8 格，仅 22:30 为夜间选中态（原型示例数据） */
const SLOTS = [
  { label: '21:00', night: false },
  { label: '21:30', night: false },
  { label: '22:00', night: false },
  { label: '22:30', night: true },
  { label: '23:00', night: false },
  { label: '23:30', night: false },
  { label: '00:00', night: false },
  { label: '00:30', night: false },
]
</script>

<template>
  <view class="bg-book" aria-hidden="true">
    <header class="page-head page-head--bare">
      <view class="head-row">
        <text class="head-back" hover-class="press-hover" :hover-stay-time="80" @tap="emit('back')">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="m14 5-7 7 7 7" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </text>
        <text class="head-title">预约下单</text>
      </view>
    </header>

    <view class="section--panel bg-tech">
      <view class="avatar">
        <image class="avatar__img" src="/static/proto/avatars/tech-senior.jpg" mode="aspectFill" />
      </view>
      <view>
        <text class="bg-tech__name">张小芳 · 肩颈疏通</text>
        <text class="bg-tech__meta">4.9 分 · 8 年经验 · 距您 800 m</text>
      </view>
    </view>

    <view class="bg-slots">
      <text class="bg-slots__label">上门时间 · 今天 11 月 15 日</text>
      <view class="bg-slots__grid">
        <text
          v-for="slot in SLOTS"
          :key="slot.label"
          class="bg-slot"
          :class="{ 'is-night-on': slot.night }"
        >
          {{ slot.label }}
        </text>
      </view>
    </view>

    <view class="bg-fee">
      <text>项目费</text>
      <text class="bg-fee__price">¥218</text>
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-night-rule.html <style>（组件私有；技师头像 44、时段格 40 按原型） */
.bg-book {
  padding-bottom: var(--space-xl);
}

/* 技师行：卡片外观复用共享 `.section--panel`（本组件只补布局与原型独有的上边距 16） */
.bg-tech {
  display: flex;
  gap: var(--space-sm);
  align-items: center;
  margin-top: var(--space-md);
}

.bg-tech .avatar {
  flex: none;
  width: 44px;
  height: 44px;
  overflow: hidden;
}

.bg-tech__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.bg-tech__meta {
  /* 原型为行内 span：行盒高度取父级 strut（body 1.6×16=25.6），非 xs 行高 */
  font-size: var(--text-xs);
  color: var(--color-muted);
}

/* 时段网格缩略（22:30 为选中夜间格） */
.bg-slots {
  margin: var(--space-sm) var(--page-gutter) 0;
}

.bg-slots__label {
  display: block;
  margin-bottom: var(--space-xs);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-2);
}

.bg-slots__grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-xs);
}

.bg-slot {
  display: grid;
  place-items: center;
  height: 40px;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-2);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-xs);
}

.bg-slot.is-night-on {
  color: var(--color-alert-text);
  background: var(--color-alert-soft);
  border-color: var(--color-alert);
}

/* 费用行缩略 */
.bg-fee {
  display: flex;
  gap: var(--space-xs);
  align-items: center;
  margin: var(--space-sm) var(--page-gutter) 0;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.bg-fee__price {
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-alert);
}
</style>
