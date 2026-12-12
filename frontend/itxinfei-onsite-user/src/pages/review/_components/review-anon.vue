<script lang="ts" setup>
/**
 * 评价页 · 匿名评价卡（原型 c-review.html `.anon-row`）。
 *
 * props: on（是否开启）
 * emits: toggle
 * 依赖：共享 `.section--panel` / `.switch`（按压与焦点口径在 style/app-shell.scss）。
 */
defineOptions({ name: 'ReviewAnon' })

defineProps<{ on: boolean }>()
const emit = defineEmits<{ toggle: [] }>()
</script>

<template>
  <view class="section--panel" aria-label="匿名评价">
    <view class="anon-row">
      <view class="anon-text">
        <text class="anon-text__title">匿名评价</text>
        <text class="anon-text__desc">开启后评价不展示您的用户昵称</text>
      </view>
      <view
        class="switch"
        :aria-pressed="on"
        aria-label="匿名评价开关"
        @tap="emit('toggle')"
        hover-class="press-hover"
        :hover-stay-time="80"
      />
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 匿名评价（原型 .anon-row / .anon-text） */
.anon-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.anon-text {
  flex: 1;
  min-width: 0;
}

.anon-text__title {
  display: block;
  font-size: var(--text-md);
  font-weight: 600;
  line-height: var(--leading-body);
  color: var(--color-ink);
}

/* 描述保持 inline：原型 span 与块级 p 之间由匿名行盒（strut 25.6）撑开，
 * 总高 = 标题 22.4 + 行盒 25.6 = 48，与原型一致。 */
.anon-text__desc {
  font-size: var(--text-xs);
  line-height: var(--leading-body);
  color: var(--color-muted);
}
</style>
