<script lang="ts" setup>
/**
 * 五星评分条（总体 / 分项共用一套，避免两处各写一遍星条）。
 *
 * props: modelValue（1..5）、label（无障碍名）、compact（分项行用 20px 图标，总体用 28px）
 * emits: update:modelValue —— 点了第几颗星
 * 依赖：共享类 `.stars` / `.star-btn` / `.star-btn.is-on`（style/app-shell.scss），
 *      按压反馈走全局 `.press-hover`。
 */
defineOptions({ name: 'ReviewStars' })

const props = withDefaults(defineProps<{
  modelValue: number
  label?: string
  compact?: boolean
}>(), { label: '评分', compact: false })

const emit = defineEmits<{ 'update:modelValue': [value: number] }>()

function pick(star: number) {
  if (star === props.modelValue)
    return
  emit('update:modelValue', star)
}
</script>

<template>
  <view class="stars" :class="{ 'stars--compact': compact }" role="radiogroup" :aria-label="label">
    <view
      v-for="star in 5"
      :key="star"
      class="star-btn"
      :class="{ 'is-on': star <= modelValue }"
      role="radio"
      :aria-checked="star === modelValue"
      :aria-label="`${label} ${star} 星`"
      @tap="pick(star)"
      hover-class="press-hover"
      :hover-stay-time="80"
    >
      <image
        class="icon"
        :src="star <= modelValue ? '/static/proto/icons/i-star.svg' : '/static/proto/icons/i-star-muted.svg'"
        mode="aspectFit"
      />
    </view>
  </view>
</template>

<style scoped lang="scss">
/* 分项行星星比总体小一档（原型 .score-row .star-btn .icon = 20px，总体沿用 28px） */
.stars--compact .star-btn .icon {
  width: var(--icon-md);
  height: var(--icon-md);
}
</style>
