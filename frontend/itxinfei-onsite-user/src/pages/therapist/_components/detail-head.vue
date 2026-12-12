<script lang="ts" setup>
import { computed } from 'vue'
import { levelLabel, onlineStatusText } from '@/api/therapist'
import type { IBadge, IHeadDetail } from './types'

/**
 * 基本信息卡：头像、姓名、等级、评分、从业/接单/评价三连、运行态、认证徽章、收藏钮。
 * props：detail 技师详情（接口/演示数据同结构）、followed 是否已收藏
 * emits：follow 点收藏（登录态调接口，演示态由页面拦）
 */
const props = defineProps<{
  detail: IHeadDetail
  followed: boolean
}>()

const emit = defineEmits<{ follow: [] }>()

/** 千分位（原型口径 2,341 单；toLocaleString 在小程序端 locale 不稳，手写分组） */
const fmt = (n: number) => String(n ?? 0).replace(/\B(?=(\d{3})+(?!\d))/g, ',')

const stats = computed(() => {
  const d = props.detail
  if (!d)
    return []
  return [
    { label: '从业', value: `${d.workYears} 年` },
    { label: '已接', value: `${fmt(d.totalOrders)} 单` },
    // 原型第三项是「好评 98%」（08 §2.3 无好评率字段，不发明），改显本月接单量（同契约字段，保三连排布）
    { label: '本月', value: `${fmt(d.monthOrders)} 单` },
  ]
})

/** 认证徽章：仅 M1 有的 3 项（人脸/健康证/技能证），未认证不展示 */
const badges = computed<IBadge[]>(() => {
  const d = props.detail
  if (!d)
    return []
  const list: IBadge[] = []
  if (d.authFace)
    list.push({ label: '人脸识别', type: 'ok' })
  if (d.authHealth)
    list.push({ label: '健康证', type: 'ok' })
  if (d.authSkill)
    list.push({ label: '技能证', type: 'ok' })
  return list
})

const statusText = computed(() => onlineStatusText(props.detail?.onlineStatus))
</script>

<template>
  <section class="detail-head rise">
    <view class="detail-head__avatar">
      <image class="detail-head__img" :src="detail?.avatar || '/static/proto/avatars/tech-senior.jpg'" mode="aspectFill" />
    </view>
    <view class="detail-head__body">
      <view class="detail-head__top">
        <text class="detail-head__name">{{ detail?.name || '技师' }}</text>
        <text v-if="levelLabel(detail?.level)" class="detail-head__level">{{ levelLabel(detail?.level) }}</text>
        <view class="detail-head__rating">
          <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
          {{ detail ? Number(detail.rating).toFixed(1) : '--' }}
        </view>
      </view>
      <view class="detail-head__stats">
        <template v-for="(s, i) in stats" :key="s.label">
          <text v-if="i > 0" class="dot-sep">·</text>
          <text class="detail-head__stat">{{ s.label }} <text class="b">{{ s.value }}</text></text>
        </template>
      </view>
      <!-- 原型是 <span inline-flex> 包 svg + 文本节点；用 view+text 避免 uni-text 的
           pre-line 渲染使行盒高多 1px（实测 39.4 vs 原型 38.4）。原型此处为距离，
           M1 详情无距离字段，改显运行态（08 §2.3 onlineStatus）。 -->
      <view v-if="statusText" class="detail-head__distance">
        <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
        <text>{{ statusText }}</text>
      </view>
      <view v-if="badges.length" class="detail-head__badges">
        <text v-for="b in badges" :key="b.label" class="tag" :class="`tag--${b.type}`">{{ b.label }}</text>
      </view>
    </view>
    <view class="detail-head__follow card-cta card-cta--soft" :class="{ 'is-on': followed }" @tap="emit('follow')" hover-class="press-hover" :hover-stay-time="80">
      <image class="icon" :src="followed ? '/static/proto/icons/i-plus-ink2.svg' : '/static/proto/icons/i-plus-accent.svg'" mode="aspectFit" />
      {{ followed ? '已收藏' : '收藏' }}
    </view>
  </section>
</template>

<style lang="scss" scoped>
/* 口径：docs/prototypes/c-therapist-detail.html 内联 <style>（页面私有组件） */
.detail-head {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-lg) var(--space-md);
  background: var(--color-paper);
  border-bottom: 1px solid var(--color-rule);
}

.detail-head__avatar {
  position: relative;
  flex: none;
  width: var(--geo-avatar-lg);
  height: var(--geo-avatar-lg);
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.detail-head__img {
  display: block;
  width: 100%;
  height: 100%;
}

.detail-head__body {
  flex: 1;
  min-width: 0;
}

.detail-head__top {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}

.detail-head__name {
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink-deep);
}

.detail-head__level {
  padding: 1px var(--space-tight);
  font-size: var(--text-2xs);
  font-weight: 600;
  color: var(--color-gold-ink);
  background: var(--color-gold);
  border-radius: var(--radius-2xs);
}

.detail-head__rating {
  display: inline-flex;
  align-items: center;
  gap: var(--space-3xs);
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-alert-strong);
}

.detail-head__rating .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
  color: var(--color-star);
}

.detail-head__stats {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  margin-top: var(--space-tight);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.detail-head__stats .b {
  font-weight: 600;
  color: var(--color-ink-2);
}

.detail-head__stats .dot-sep {
  opacity: 0.5;
}

.detail-head__distance {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-tight);
  font-size: var(--text-xs);
  color: var(--color-accent-deep);
}

.detail-head__distance .icon {
  flex: none;
  width: var(--icon-sm);
  height: var(--icon-sm);
}

/* 文本作 flex 子项需 flex:1 + min-width:0 才能收缩折行（对齐原型匿名 flex item 行为） */
.detail-head__distance text {
  flex: 1;
  min-width: 0;
}

.detail-head__badges {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
}

/* 关注钮内加号 16×16（原型内联 width/height=16） */
.detail-head__follow .icon {
  width: var(--icon-sm);
  height: var(--icon-sm);
}

/* 点按反馈：按下微缩；hover 只动背景，不覆盖 .card-cta--soft 的主色 */
.detail-head__follow {
  transition:
    transform var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.96);
  }
}
</style>
