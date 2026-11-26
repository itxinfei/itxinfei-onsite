<script lang="ts" setup>
import { fenToYuan } from '@/api/service'
import type { ITherapistService } from '@/api/types/therapist'

/**
 * 服务项目面板：技师可约服务卡列表（封面用项目名首字占位，契约无封面字段）。
 * props：services 可约服务
 * emits：book 去预约（带 serviceId 进 order/create）
 */
defineProps<{ services: ITherapistService[] }>()

const emit = defineEmits<{ book: [svc: ITherapistService] }>()
</script>

<template>
  <view class="service-list">
    <view v-for="svc in services" :key="svc.serviceId" class="service-card" @tap="emit('book', svc)" hover-class="press-hover" :hover-stay-time="80">
      <view class="service-card__cover">
        <text class="service-card__cover-text">{{ svc.name.slice(0, 1) }}</text>
      </view>
      <view class="service-card__body">
        <view class="service-card__top">
          <text class="service-card__name">{{ svc.name }}</text>
        </view>
        <text class="service-card__meta">{{ svc.durationMin }} 分钟</text>
        <view class="service-card__foot">
          <text class="service-card__price"><text class="b">¥{{ fenToYuan(svc.effectivePrice) }}</text><text class="s">/ {{ svc.durationMin }}min</text></text>
          <view class="service-card__book card-cta card-cta--inline" @tap.stop="emit('book', svc)">
            去预约
          </view>
        </view>
      </view>
    </view>
    <text v-if="!services.length" class="load-more">暂无可约服务</text>
  </view>
</template>

<style lang="scss" scoped>
.service-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.service-card {
  display: flex;
  gap: var(--space-sm);
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    box-shadow: var(--shadow-lift);
    transform: scale(0.985);
  }
}

@media (hover: hover) {
  .service-card:hover {
    box-shadow: var(--shadow-lift);
    transform: translateY(-2px);
  }
}

.service-card__cover {
  position: relative;
  flex: none;
  width: 72px;
  height: 72px;
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

/* 服务卡封面：TherapistServiceResp 无封面图字段，用项目名首字占位（不发明图片） */
.service-card__cover-text {
  display: grid;
  place-items: center;
  width: 100%;
  height: 100%;
  font-size: var(--text-2xl);
  font-weight: 700;
  color: var(--color-accent-ink);
}

.service-card__body {
  flex: 1;
  min-width: 0;
}

.service-card__top {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}

.service-card__name {
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.service-card__meta {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

.service-card__foot {
  display: flex;
  align-items: center;
  margin-top: var(--space-xs);
}

.service-card__price .b {
  font-family: var(--font-num);
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-alert-cta);
}

.service-card__price .s {
  margin-left: var(--space-3xs);
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

/* 「去预约」小胶囊：按下微缩，不再叠卡片层的位移 */
.service-card__book {
  transition:
    transform var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.96);
  }
}

.load-more {
  display: block;
  padding: var(--space-sm) 0;
  font-size: var(--text-xs);
  color: var(--color-muted);
  text-align: center;
}
</style>
