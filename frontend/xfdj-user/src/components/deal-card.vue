<!--
  DealCard —— 服务项目横卡（首页推荐 / 商户详情 / 项目列表复用，13 §19.1）
  用途：封面 + 名称/标签/已售 + 卖点 + 价格/时长 + 操作按钮；整卡点击统一 emit('select')。
  props：deal { name, tag?, tagline?, price, orig?, durText?, cover?, count? }；lazy 封面是否懒加载。
  emits：select(deal)；actions 插槽仅替换默认「去预约」视觉，点击仍由整卡统一触发。
  样式：结构色板全部来自共享层 app-shell.scss / controls.scss；下列仅为 uni-app 编译适配
        （共享层 img/image 元素选择器不匹配 uni-image，b/s/span 不匹配 text.b/.s/.dur）。
-->
<script lang="ts" setup>
defineOptions({ name: 'DealCard' })

const props = defineProps<{
  deal: Deal
  lazy?: boolean
}>()

const emit = defineEmits<{ (e: 'select', deal: Deal): void }>()

function onDealKeydown(event: KeyboardEvent) {
  if (event.key === 'Enter') {
    event.preventDefault()
    emit('select', props.deal)
  }
  else if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
  }
}

function onDealKeyup(event: KeyboardEvent) {
  if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
    emit('select', props.deal)
  }
}

interface Deal {
  name: string
  tag?: string
  tagline?: string
  price: string
  orig?: string
  durText?: string
  cover?: string
  count?: string | number
}
</script>

<template>
  <view
    class="proj-row"
    role="button"
    tabindex="0"
    :aria-label="`查看${deal.name}详情`"
    @tap="emit('select', deal)"
    @keydown="onDealKeydown"
    @keyup="onDealKeyup"
    hover-class="press-hover"
    :hover-stay-time="80"
  >
    <view class="proj-row__cover">
      <image v-if="deal.cover" :src="deal.cover" :lazy-load="lazy" mode="aspectFill" />
    </view>
    <view class="proj-row__body">
      <view class="proj-row__top">
        <text class="proj-row__name">{{ deal.name }}</text>
        <text v-if="deal.tag" class="tag tag--brand">{{ deal.tag }}</text>
      </view>
      <text v-if="deal.count" class="proj-row__count">{{ deal.count }}</text>
      <text v-if="deal.tagline" class="proj-row__tagline">{{ deal.tagline }}</text>
      <view class="proj-row__foot">
        <view class="proj-row__price">
          <text class="b">¥{{ deal.price }}</text>
          <text v-if="deal.orig" class="s">¥{{ deal.orig }}</text>
          <text v-if="deal.durText" class="dur">{{ deal.durText }}</text>
        </view>
        <slot name="actions">
          <view class="btn btn--primary btn--sm" aria-hidden="true">
            去预约
          </view>
        </slot>
      </view>
    </view>
  </view>
</template>

<style scoped lang="scss">
.proj-row {
  cursor: pointer;
}

.proj-row:focus-visible {
  outline: 2px solid var(--color-focus);
  outline-offset: 2px;
}

/* 原型 .proj-row__cover img（共享层写 img/image，不匹配 uni-image） */
.proj-row__cover :deep(uni-image) {
  display: block;
  width: 100%;
  height: 100%;
}

/* 原型 .proj-row__name 是 <p>（块级），vue 用 text 需补 display:block */
.proj-row__name {
  display: block;
}

/* 原型 .proj-row__price b / s / span（元素选择器），vue 用 .b/.s/.dur 承载 */
.proj-row__price .b {
  font-family: var(--font-num);
  font-size: var(--text-xl);
  font-weight: 800;
  color: var(--color-alert-cta);
}

.proj-row__price .s {
  font-size: var(--text-sm);
  color: var(--color-muted);
}

.proj-row__price .dur {
  padding-left: var(--space-xs);
  font-size: var(--text-sm);
  color: var(--color-muted);
  border-left: 1px solid var(--color-rule);
}

/* uni-app <text> 内层 <span> 会被共享层 `.proj-row__price span` 误命中（字号/内边距/左边框），
 * 组件内还原为继承，保持与原型一致。 */
.proj-row__price :deep(span) {
  font-size: inherit;
  padding-left: 0;
  border-left: 0;
}
</style>
