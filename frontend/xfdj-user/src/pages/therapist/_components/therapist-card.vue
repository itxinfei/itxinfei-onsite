<script lang="ts" setup>
/**
 * 技师卡：头像 + 姓名/等级/评分 + 距离 + 标签 + 服务摘要 + 起步价与预约。
 * props：item（TherapistListItemResp 结构）
 * emits：open（点整卡）、book（点「立即预约」）
 */
import { fenToYuan } from '@/api/service'
import { formatDistance, levelLabel } from '@/api/therapist'
import type { ITherapistListItem } from '@/api/therapist'

defineProps<{ item: ITherapistListItem }>()
const emit = defineEmits<{ open: [], book: [] }>()

/** 头像缺省占位（后端 avatar 为空时） */
const FALLBACK_AVATAR = '/static/proto/avatars/tech-senior.jpg'
</script>

<template>
  <view class="therapist-card" @tap="emit('open')" hover-class="press-hover" :hover-stay-time="80">
    <view class="therapist-card__avatar">
      <image class="therapist-card__img" :src="item.avatar || FALLBACK_AVATAR" lazy-load mode="aspectFill" />
    </view>

    <view class="therapist-card__body">
      <view class="tc-top">
        <text class="tc-name">{{ item.name }}</text>
        <text v-if="levelLabel(item.level)" class="tc-level" :class="{ 'tc-level--expert': item.level === 3 || item.level === 4 }">
          {{ levelLabel(item.level) }}
        </text>
        <view class="tc-rating">
          <image class="icon" src="/static/proto/icons/i-star.svg" mode="aspectFit" />
          {{ Number(item.rating).toFixed(1) }}
        </view>
      </view>

      <view class="tc-distance">
        <image class="icon" src="/static/proto/icons/i-map-pin-accent.svg" mode="aspectFit" />
        距您 {{ formatDistance(item.distance) }}
      </view>

      <view v-if="item.tags.length" class="tc-tags">
        <text v-for="t in item.tags" :key="t" class="tag">{{ t }}</text>
      </view>

      <!-- 已绑定服务摘要（TherapistListItemResp.services，前 3 条） -->
      <view v-if="item.services.length" class="tc-services">
        <text v-for="s in item.services" :key="s.serviceId" class="tc-service">
          {{ s.name }} {{ s.duration }}min · ¥{{ fenToYuan(s.price) }}
        </text>
      </view>

      <view class="tc-foot">
        <view class="tc-price">
          <template v-if="item.services.length">
            <text class="b">¥{{ fenToYuan(item.services[0].price) }}</text>
            <text class="s">起</text>
          </template>
          <text v-else class="s">暂无可约服务</text>
        </view>
        <view class="btn" @tap.stop="emit('book')">
          立即预约
        </view>
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.therapist-card {
  display: flex;
  gap: var(--space-md);
  align-items: flex-start;
  /* 头像顶对齐（2026-11-17 修正：center 会让 64px 头像悬在卡中部） */
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.985);
    box-shadow: var(--shadow-lift);
  }
}

.therapist-card__avatar {
  position: relative;
  flex: none;
  width: 64px; /* 原型 .therapist-card__avatar 64×64，头像刻度 --geo-avatar-lg 只有 80，按原型 1:1 保留 */
  height: 64px;
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.therapist-card__img {
  display: block;
  width: 100%;
  height: 100%;
}

.therapist-card__body {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
}

.tc-top {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}

.tc-name {
  font-size: var(--text-md);
  font-weight: 800;
  color: var(--color-ink-deep);
}

.tc-level {
  padding: 1px var(--space-tight);
  font-size: var(--text-2xs);
  font-weight: 600;
  color: var(--color-gold-ink);
  background: var(--color-gold);
  border-radius: var(--radius-2xs);
}

.tc-level--expert {
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
}

.tc-rating {
  display: inline-flex;
  align-items: center;
  gap: var(--space-3xs);
  margin-left: auto;
  font-family: var(--font-num);
  font-size: var(--text-sm);
  font-weight: 700;
  color: var(--color-alert-strong);
}

.tc-rating .icon {
  width: 13px; /* 原型星标 13×13（图标刻度 16/20/24 无此项），1:1 保留 */
  height: 13px;
}

.tc-distance {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-accent-deep);
}

.tc-distance .icon {
  width: 12px; /* 原型定位点 12×12，1:1 保留 */
  height: 12px;
}

.tc-tags {
  display: flex;
  flex-wrap: nowrap;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-xs);
  /* 原型标签行只有 21 高（单行）：改成横向滚动而不是换行，
     否则 5 个标签会折成两行，同一列表里技师卡高低不一（实测 202 vs 177）。 */
  overflow-x: auto;
  scrollbar-width: none;
}

.tc-tags::-webkit-scrollbar {
  display: none;
}

.tc-tags .tag {
  flex: none;
}

/* 服务摘要（真实数据 TherapistListItemResp.services） */
.tc-services {
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
  margin-top: var(--space-xs);
}

.tc-service {
  font-size: var(--text-xs);
  color: var(--color-ink-2);
}

.tc-foot {
  display: flex;
  align-items: center;
  margin-top: auto;
  padding-top: var(--space-xs);
}

.tc-price {
  display: flex;
  align-items: baseline;
  gap: var(--space-3xs);
}

.tc-price .b {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-alert-cta);
}

.tc-price .s {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

/* 卡内 CTA（原型 .tc-foot .btn 内联修饰） */
.tc-foot .btn {
  min-height: var(--control-h-sm);
  margin-left: auto;
  padding: 0 var(--space-md);
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-on-accent);
  background: var(--color-cta-grad);
  border: 0;
  border-radius: var(--radius-sm);
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:active {
    transform: scale(0.96);
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
